package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

public interface DishService {

    /**
     * 新增服务项目和对应的口味
     * @param dishDTO
     */
    void saveWithFlavoring(DishDTO dishDTO);

    /**
     * 服务项目分页查询
     * @param queryDTO
     * @return
     */
    PageResult page(DishPageQueryDTO queryDTO);

    /**
     * 根据id删除服务项目
     * @param ids
     */
    void delete(List<Long> ids);

    /**
     * 根据id查询服务项目和服务项目口味
     * @param id
     * @return
     */
    DishVO getByIdWithFlavor(Long id);

    /**
     * 修改服务项目和服务项目口味
     * @param dishDTO
    **/
    void updateWithFlavoring(DishDTO dishDTO);
    /**
     * 根据分类id查询服务项目
     * @param dish
     * @return
     */
    List<DishVO> listWithFlavor(Dish dish);

    /**
     * 服务项目起售停售
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);
}