package com.pet.mapper;

import com.github.pagehelper.Page;
import com.pet.dto.GoodsSalesDTO;
import com.pet.dto.OrdersPageQueryDTO;
import com.pet.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
    void insert(Orders orders);
    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);

    @Select("select * from orders where id = #{id}")
    Orders getById(Long orderId);

    /**
     * 查询超时订单
     * @param status 订单状态
     * @param orderTime 订单时间
     * @return
     */
    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByTimeoutOrders(@Param("status") Integer status, @Param("orderTime") LocalDateTime orderTime);

    /**
     * 管理端条件分页查询订单，按下单时间倒序
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据状态统计订单数量
     */
    @Select("select count(id) from orders where status = #{status}")
    Integer countStatus(Integer status);

    /**
     * 根据动态条件（时间范围、状态）统计营业额
     */
    Double sumByMap(Map map);

    /**
     * 根据动态条件（时间范围、状态）统计订单数量
     */
    Integer countByMap(Map map);

    /**
     * 统计指定时间区间内销量排名前10的商品
     */
    List<GoodsSalesDTO> getSalesTop10(@Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end);
}
