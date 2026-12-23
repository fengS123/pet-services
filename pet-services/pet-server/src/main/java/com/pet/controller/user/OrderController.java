package com.pet.controller.user;

import com.pet.dto.OrdersPaymentDTO;
import com.pet.dto.OrdersPageQueryDTO;
import com.pet.dto.OrdersSubmitDTO;
import com.pet.result.PageResult;
import com.pet.result.Result;
import com.pet.service.OrderService;
import com.pet.vo.OrderPaymentStatusVO;
import com.pet.vo.OrderPaymentVO;
import com.pet.vo.OrderSubmitVO;
import com.pet.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.RequestBody;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController("userOrderController")
@RequestMapping("/user/order")
@Slf4j
@Api(tags = "订单接口")
public class OrderController {

    @Autowired
    private OrderService orderService;


    @ApiOperation(value = "用户下单")
    @PostMapping("/submit")
    public Result<OrderSubmitVO>  submit(@RequestBody OrdersSubmitDTO ordersSubmitDTO){
        OrderSubmitVO orderStatisticsVO = orderService.submit(ordersSubmitDTO);
        return Result.success(orderStatisticsVO);
    }


    /**
     * 订单支付
     *
     * @param ordersPaymentDTO
     * @return
     */
    @PutMapping("/payment")
    @ApiOperation("订单支付")
    public Result<OrderPaymentVO> payment(@RequestBody OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        log.info("订单支付：{}", ordersPaymentDTO);
        OrderPaymentVO orderPaymentVO = orderService.payment(ordersPaymentDTO);
        log.info("生成预支付交易单：{}", orderPaymentVO);
        return Result.success(orderPaymentVO);
    }

    /**
     * 支付完成后，小程序只信任这个接口返回的后端支付状态，不直接信任 wx.requestPayment 的 success 回调。
     */
    @GetMapping("/payment/status/{id}")
    @ApiOperation("查询订单支付状态")
    public Result<OrderPaymentStatusVO> paymentStatus(@PathVariable("id") Long id) {
        return Result.success(orderService.paymentStatus(id));
    }
    /*
    * 客户促单
    * */
    @GetMapping("/reminder/{id}")
    public Result reminder(@PathVariable Long id){
        log.info("<UNK>{}", id);
        orderService.reminder(id);
        return Result.success();
    }

    /**
     * 历史订单查询（“我的”页面最近订单也调用该接口）
     *
     * @param page     页码
     * @param pageSize 每页条数
     * @param status   订单状态 1待付款 2待接单 3已接单 4派送中 5已完成 6已取消，不传查询全部
     */
    @GetMapping("/historyOrders")
    @ApiOperation("历史订单查询")
    public Result<PageResult> page(@RequestParam(value = "page", defaultValue = "1") int page,
                                   @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
                                   @RequestParam(value = "status", required = false) Integer status) {
        PageResult pageResult = orderService.pageQuery4User(page, pageSize, status);
        return Result.success(pageResult);
    }

    /**
     * 查询订单详情
     */
    @GetMapping("/orderDetail/{id}")
    @ApiOperation("查询订单详情")
    public Result<OrderVO> details(@PathVariable("id") Long id) {
        OrderVO orderVO = orderService.userDetails(id);
        return Result.success(orderVO);
    }

    /**
     * 用户取消订单
     */
    @PutMapping("/cancel/{id}")
    @ApiOperation("取消订单")
    public Result cancel(@PathVariable("id") Long id) throws Exception {
        orderService.userCancelById(id);
        return Result.success();
    }

    /**
     * 再来一单
     */
    @PostMapping("/repetition/{id}")
    @ApiOperation("再来一单")
    public Result repetition(@PathVariable("id") Long id) {
        orderService.repetition(id);
        return Result.success();
    }
}
