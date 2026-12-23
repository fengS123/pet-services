package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotaion.AoutFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询服务项目数量
     * @param categoryId
     * @return
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    /**
    * 新增服务项目
    * @param dish
    */
    @AoutFill(value = OperationType.INSERT)
    void insert(Dish dish);

    /**
    * 分页查询服务项目列表
    * @param dishPageQueryDTO
    * */
    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
    * 根据id删除服务项目
    * @param id
    */
    @Delete("delete from dish where id = #{id}")
    void deleteById(Long id);

    /**
    * 根据id查询服务项目
    * @param id
    * @return
    */
    @Select("select * from dish where id = #{id}")
    Dish getById(Long id);

    /**
     * 更新服务项目
     * @param dish
     */
    @AoutFill(value = OperationType.UPDATE)
    void updateById(Dish dish);

    /**
     * 动态条件查询服务项目
     * @param dish
     * @return
     */
    List<Dish> list(Dish dish);

    /**
     * 根据动态条件统计服务项目数量（工作台服务项目总览）
     */
    Integer countByMap(Map map);
}
