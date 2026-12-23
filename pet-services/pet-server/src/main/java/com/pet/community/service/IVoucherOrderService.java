package com.pet.community.service;

import com.pet.community.dto.Result;
import com.pet.community.entity.VoucherOrder;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
public interface IVoucherOrderService extends IService<VoucherOrder> {

    Result seckillVoucher(Long voucherId);

    /**
     * 同步秒杀：SimpleRedisLock（Lua 释放）+ 数据库乐观扣减，用于演示分布式锁与一人一单
     */
    Result seckillVoucherSync(Long voucherId);
}
