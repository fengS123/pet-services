package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 支付主动查单补偿任务：
 * 1. 待支付订单超过 60 秒后向微信查单，若已支付但回调丢失则补记入账；
 * 2. 待支付超过 15 分钟仍未支付的订单，先关闭微信支付单，再取消本地订单。
 * 默认每 60 秒执行一次，可通过 sky.payment.reconcile-interval-ms 调整。
 */
@Component
@Slf4j
public class OrderPaymentTask {
    @Autowired
    private OrderMapper orderMapper;

    // 每 60 秒执行一次
    @Scheduled(cron = "0 * * * * ?")
//    @Scheduled(cron = "0/5 * * * * ?")
    public void processTimeoutOrders() {
        log.info("定时查单补偿任务执行");
        // 查询超时订单
        List<Orders> orders = orderMapper.getByTimeoutOrders(Orders.PENDING_PAYMENT, LocalDateTime.now().plusMinutes(-15));

        if (orders!=null && orders.size()>0) {
            log.info("有超时订单，订单数量：{}", orders.size());
            for (Orders order : orders) {
                order.setStatus(Orders.CANCELLED);
                order.setCancelReason("订单超时未支付");
                order.setCancelTime(LocalDateTime.now());
                orderMapper.update(order);
            }
        }
    }

    //一直处于运送中
    @Scheduled(cron = "0 0 1 * * ?") // 每天凌晨1点执行一次
//    @Scheduled(cron = "0/5 * * * * ?")
    public void processOrders() {
        log.info("定时处理订单任务执行");
        // 查询超时订单
        List<Orders> orders = orderMapper.getByTimeoutOrders(Orders.DELIVERY_IN_PROGRESS, LocalDateTime.now().plusMinutes(-60));
        if (orders!=null && orders.size()>0) {
            log.info("有超时订单，订单数量：{}", orders.size());
            for (Orders order : orders) {
                order.setStatus(Orders.COMPLETED);
                order.setCancelReason("订单超时未确认");
                order.setCancelTime(LocalDateTime.now());
                orderMapper.update(order);
            }
        }
    }
}
