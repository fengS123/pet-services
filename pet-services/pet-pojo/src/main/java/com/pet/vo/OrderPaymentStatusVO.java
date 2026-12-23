package com.pet.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单支付状态，供小程序支付后轮询使用（以后端数据为准）。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPaymentStatusVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;
    private String orderNumber;
    private Integer status;
    private Integer payStatus;
    private Boolean paid;
    private BigDecimal amount;
}
