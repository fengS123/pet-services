package com.pet.community.service;

import com.pet.community.dto.Result;
import com.pet.community.entity.Shop;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
public interface IShopService extends IService<Shop> {

    Result queryById(Long id);

    Result update(Shop shop);

    Result queryShopByType(Integer typeId, Integer current, Double x, Double y);

    /**
     * 将数据库中的店铺坐标按类型导入 Redis GEO
     */
    void importShopGeo();
}
