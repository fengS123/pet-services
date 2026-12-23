package com.pet.mapper;

import com.pet.entity.PetCarePackageItem;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PetCarePackageItemMapper {

    /**
     * 根据服务项目id查询对应的套餐id
     */
    List<Long> getSetmealDishIdsBySetmealId(List<Long> ids);

    /**
     * 批量新增套餐服务项目关系
     * @param setmealDishes
     */
    void insertBatch(List<PetCarePackageItem> setmealDishes);

    /**
     * 根据套餐id删除套餐服务项目关系
     * @param setmealId
     */
    @Delete("delete from setmeal_dish where setmeal_id = #{setmealId}")
    void deleteBySetmealId(Long setmealId);

    /**
     * 根据套餐id查询套餐服务项目关系
     * @param setmealId
     * @return
     */
    @Select("select * from setmeal_dish where setmeal_id = #{setmealId}")
    List<PetCarePackageItem> getBySetmealId(Long setmealId);
}