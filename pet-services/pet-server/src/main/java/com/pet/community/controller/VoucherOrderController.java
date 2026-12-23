package com.pet.community.controller;


import com.pet.community.dto.Result;
import com.pet.community.service.IVoucherOrderService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 虎哥
 */
@RestController
@RequestMapping("/pet/voucher-order")
public class VoucherOrderController {

    @Resource
    private IVoucherOrderService voucherOrderService;

    @PostMapping("seckill/{id}")
    public Result seckillVoucher(@PathVariable("id") Long voucherId) {
        return voucherOrderService.seckillVoucher(voucherId);
    }

    /**
     * 同步秒杀备用接口：Redis 分布式锁 + Lua 安全释放 + 数据库条件扣库存
     */
    @PostMapping("seckill-sync/{id}")
    public Result seckillVoucherSync(@PathVariable("id") Long voucherId) {
        return voucherOrderService.seckillVoucherSync(voucherId);
    }
}
