package com.pet.vo;

import com.pet.entity.OrderDetail;
import com.pet.entity.Orders;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderVO extends Orders implements Serializable {

    //订单服务项目信息
    private String orderDishes;

    //订单详情
    private List<OrderDetail> orderDetailList;

}
