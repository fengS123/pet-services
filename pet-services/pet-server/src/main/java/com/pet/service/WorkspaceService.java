package com.pet.service;

import com.pet.vo.BusinessDataVO;
import com.pet.vo.PetServiceItemOverviewVO;
import com.pet.vo.OrderOverViewVO;
import com.pet.vo.PetCarePackageOverviewVO;
import java.time.LocalDateTime;

public interface WorkspaceService {

    /**
     * 根据时间段统计营业数据
     * @param begin
     * @param end
     * @return
     */
    BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end);

    /**
     * 查询订单管理数据
     * @return
     */
    OrderOverViewVO getOrderOverView();

    /**
     * 查询服务项目总览
     * @return
     */
    PetServiceItemOverviewVO getDishOverView();

    /**
     * 查询套餐总览
     * @return
     */
    PetCarePackageOverviewVO getSetmealOverView();

}
