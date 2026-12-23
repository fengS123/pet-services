package com.pet.community.controller;

import com.pet.community.dto.Result;
import com.pet.community.utils.RedisIdWorker;
import com.pet.community.utils.SimpleRedisLock;
import com.pet.community.utils.UserHolder;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Redis 能力演示接口：全局唯一 ID、Redisson 可重入锁/WatchDog、MultiLock、Lua 安全释放锁。
 * 需要先通过 /pet/user/code + /pet/user/login 获得 Redis 登录 token。
 */
@RestController
@RequestMapping("/pet/redis-demo")
public class PetRedisDemoController {

    @Resource
    private RedisIdWorker redisIdWorker;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * Redis 时间戳 + 当日自增序列生成全局唯一 ID。
     */
    @GetMapping("/id")
    public Result nextId(@RequestParam(value = "prefix", defaultValue = "order") String prefix) {
        long id = redisIdWorker.nextId(prefix);
        return Result.ok(id);
    }

    /**
     * Redisson 可重入锁：同一线程连续 tryLock 两次，holdCount 应为 2。
     * tryLock() 不指定 leaseTime，使用 Redisson 的 WatchDog 自动续期（默认锁超时 30 秒）。
     * holdMillis 可传 32000 验证等待超过 30 秒后锁仍被当前线程持有。
     */
    @GetMapping("/lock/reentrant")
    public Result reentrantLock(@RequestParam(value = "holdMillis", defaultValue = "0") long holdMillis)
            throws InterruptedException {
        Long userId = UserHolder.getUser().getId();
        RLock lock = redissonClient.getLock("lock:pet:demo:reentrant:" + userId);
        boolean first = lock.tryLock();
        boolean second = false;
        try {
            if (!first) {
                return Result.fail("获取锁失败");
            }
            second = lock.tryLock();
            int holdCount = lock.getHoldCount();
            if (holdMillis > 0) {
                Thread.sleep(holdMillis);
            }
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("firstTry", first);
            result.put("secondTry", second);
            result.put("holdCount", holdCount);
            result.put("heldAfterWait", lock.isHeldByCurrentThread());
            result.put("remainTimeToLiveMillis", lock.remainTimeToLive());
            return Result.ok(result);
        } finally {
            if (second) {
                lock.unlock();
            }
            if (first) {
                lock.unlock();
            }
        }
    }

    /**
     * Redisson MultiLock：同时锁定用户和优惠券两个资源，任一失败则全部失败，释放时一起释放。
     */
    @GetMapping("/lock/multi")
    public Result multiLock() {
        Long userId = UserHolder.getUser().getId();
        RLock userLock = redissonClient.getLock("lock:pet:demo:user:" + userId);
        RLock voucherLock = redissonClient.getLock("lock:pet:demo:voucher:1");
        RLock multiLock = redissonClient.getMultiLock(userLock, voucherLock);
        boolean locked = multiLock.tryLock();
        try {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("locked", locked);
            result.put("userLockHeld", userLock.isHeldByCurrentThread());
            result.put("voucherLockHeld", voucherLock.isHeldByCurrentThread());
            return Result.ok(result);
        } finally {
            if (locked) {
                multiLock.unlock();
            }
        }
    }

    /**
     * SimpleRedisLock：唯一线程标识 + unlock.lua 比较后删除，演示“不误删其他线程锁”。
     */
    @GetMapping("/lock/lua")
    public Result luaUnlock() throws InterruptedException {
        Long userId = UserHolder.getUser().getId();
        String name = "pet:demo:" + userId + ":" + System.nanoTime();
        SimpleRedisLock ownerLock = new SimpleRedisLock(name, stringRedisTemplate);
        boolean ownerLocked = ownerLock.tryLock(10);
        final boolean[] otherThreadTryLock = {false};
        boolean stillHeldAfterOtherThread = false;
        boolean deletedByOwner = false;
        try {
            if (!ownerLocked) {
                return Result.fail("获取锁失败");
            }
            Thread other = new Thread(() -> {
                SimpleRedisLock otherLock = new SimpleRedisLock(name, stringRedisTemplate);
                otherThreadTryLock[0] = otherLock.tryLock(10);
                // 其他线程没有拿到锁，仍然尝试释放：Lua 会因 value 不一致而拒绝删除
                otherLock.unlock();
            });
            other.start();
            other.join();
            stillHeldAfterOtherThread = Boolean.TRUE.equals(stringRedisTemplate.hasKey("lock:" + name));
        } finally {
            if (ownerLocked) {
                ownerLock.unlock();
                deletedByOwner = !Boolean.TRUE.equals(stringRedisTemplate.hasKey("lock:" + name));
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("ownerLocked", ownerLocked);
        result.put("otherThreadTryLock", otherThreadTryLock[0]);
        result.put("stillHeldAfterOtherThreadUnlock", stillHeldAfterOtherThread);
        result.put("deletedByOwner", deletedByOwner);
        return Result.ok(result);
    }
}
