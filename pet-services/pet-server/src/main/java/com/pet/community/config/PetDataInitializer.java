package com.pet.community.config;

import com.pet.community.entity.SeckillVoucher;
import com.pet.community.entity.Follow;
import com.pet.community.service.IFollowService;
import com.pet.community.service.ISeckillVoucherService;
import com.pet.community.service.IShopService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

import static com.pet.community.utils.RedisConstants.SECKILL_STOCK_KEY;
import static com.pet.community.utils.RedisConstants.SHOP_GEO_KEY;

/**
 * 萌宠之家新增功能启动初始化：
 * 1. 保证 SQL 直接写入的秒杀券库存也同步到 Redis；
 * 2. 首次启动时把宠物门店坐标导入 Redis GEO，之后可直接按距离查询。
 */
@Component
@Slf4j
public class PetDataInitializer implements ApplicationRunner {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ISeckillVoucherService seckillVoucherService;
    @Resource
    private IShopService shopService;
    @Resource
    private IFollowService followService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            List<SeckillVoucher> vouchers = seckillVoucherService.list();
            for (SeckillVoucher voucher : vouchers) {
                String stockKey = SECKILL_STOCK_KEY + voucher.getVoucherId();
                if (!Boolean.TRUE.equals(stringRedisTemplate.hasKey(stockKey))) {
                    stringRedisTemplate.opsForValue().set(stockKey, String.valueOf(voucher.getStock()));
                }
            }
            if (!Boolean.TRUE.equals(stringRedisTemplate.hasKey(SHOP_GEO_KEY + "1"))) {
                shopService.importShopGeo();
                log.info("萌宠之家门店 GEO 数据初始化完成");
            }
            // 将数据库里已有的关注关系同步到 Redis Set，保证共同关注功能在重启后可用
            for (Follow follow : followService.list()) {
                stringRedisTemplate.opsForSet().add(
                        "follows:" + follow.getUserId(), follow.getFollowUserId().toString());
            }
        } catch (Exception e) {
            log.warn("萌宠之家 Redis 初始化失败（数据库或 Redis 未准备好时下次启动重试）：{}", e.getMessage());
        }
    }
}
