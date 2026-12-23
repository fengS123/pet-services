package com.pet.mapper;

import com.pet.entity.PetCareOption;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PetCareOptionMapper {
    /**
    * 批量插入服务项目口味
    * */
    void insertBatch(List<PetCareOption> flavors);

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
    List<PetCareOption> selectByDishId(Long id);
}
