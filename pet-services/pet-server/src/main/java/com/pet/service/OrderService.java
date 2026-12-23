package com.pet.service;

import com.pet.dto.OrdersCancelDTO;
import com.pet.dto.OrdersConfirmDTO;
import com.pet.dto.OrdersPageQueryDTO;
import com.pet.dto.OrdersPaymentDTO;
import com.pet.dto.OrdersRejectionDTO;
import com.pet.dto.OrdersSubmitDTO;
import com.pet.result.PageResult;
import com.pet.vo.OrderPaymentVO;
import com.pet.vo.OrderPaymentStatusVO;
import com.pet.vo.OrderStatisticsVO;
import com.pet.vo.OrderSubmitVO;
import com.pet.vo.OrderVO;

public interface OrderService {

    /**
     * 用户下单
     * @param ordersSubmitDTO
     * @return
     */
    OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO);

    /**
     * 订单支付
     * @param ordersPaymentDTO
     * @return
     */
    OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception;
    OrderPaymentStatusVO paymentStatus(Long id);

    /**
     * 支付成功，修改订单状态
     * @param outTradeNo
     */
    void paySuccess(String outTradeNo);

    /**
     * 管理端条件搜索订单（订单号、手机号、下单时间范围、状态）。
     */
    PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 管理端统计待接单、待派送、派送中的订单数量。
     */
    OrderStatisticsVO statistics();

    /**
     * 管理端查询订单详情（含订单明细）。
     */
    OrderVO details(Long id);

    /**
     * 接单：待接单(2) -> 已接单/待派送(3)。
     */
    void confirm(OrdersConfirmDTO ordersConfirmDTO);

    /**
     * 拒单：待接单(2) -> 已取消(6)。
     */
    void rejection(OrdersRejectionDTO ordersRejectionDTO) throws Exception;

    /**
     * 商家取消订单。
     */
    void cancel(OrdersCancelDTO ordersCancelDTO) throws Exception;

    /**
     * 派送：已接单/待派送(3) -> 派送中(4)。
     */
    void delivery(Long id);

    /**
     * 完成：派送中(4) -> 已完成(5)。
     */
    void complete(Long id);

    void reminder(Long id);

    /**
     * 用户端历史订单/最近订单分页查询
     */
    PageResult pageQuery4User(int page, int pageSize, Integer status);

    /**
     * 用户端查询自己的订单详情
     */
    OrderVO userDetails(Long id);

    /**
     * 用户取消自己的订单
     */
    void userCancelById(Long id) throws Exception;

    /**
     * 再来一单：将原订单中的商品重新加入当前用户的购物车
     */
    void repetition(Long id);
}
