package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {
    /**
    * 批量插入服务项目口味
    * */
    void insertBatch(List<DishFlavor> flavors);

    /**
    * 根据服务项目id查询服务项目口味数量
    * @param id
    * @return
    */
    @Select("select count(id) from dish_flavor where dish_id = #{id}")
    int countByDishId(Long id);

    /**
    * 根据服务项目id删除服务项目口味
    * @param id
    */
    @Delete("delete from dish_flavor where dish_id = #{id}")
    void deleteByDishId(Long id);

    /**
    * 根据服务项目id查询服务项目口味
    * @param id
    * @return
    */
    @Select("select * from dish_flavor where dish_id = #{id}")
    List<DishFlavor> selectByDishId(Long id);
}
