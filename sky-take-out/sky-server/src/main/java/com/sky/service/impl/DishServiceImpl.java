package com.sky.service.impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.Setmeal;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    @Autowired
    private SetmealDishMapper setmealDishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    // Transactional 注解，用于开启事务 ，默认开启只读事务
    @Transactional
    public void saveWithFlavoring(DishDTO dishDTO) {
        Dish dish = new Dish();
        dish.setName(dishDTO.getName());
        //将服务项目DTO 转换为服务项目实体 把dishDTO的属性值复制到dish的属性中
        //BeanUtils.copyProperties() 方法，用于将一个对象的属性值复制到另一个对象的属性中
        //为什么要复制？因为要将服务项目DTO的属性值复制到服务项目实体的属性中
        BeanUtils.copyProperties(dishDTO, dish);
        //像服务项目表中插入服务项目
        dishMapper.insert(dish);
        //像服务项目口味表中插入服务项目口味
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && flavors.size() > 0) {
            //将服务项目id赋值给服务项目口味的服务项目id
            flavors.forEach(item -> item.setDishId(dish.getId()));
            //插入n条数据
            dishFlavorMapper.insertBatch(flavors);
        }

    }
    /*
    * 服务项目分页查询
    * */
    @Transactional
    @Override
    public PageResult page(DishPageQueryDTO dishPageQueryDTO) {
        //分页查询
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        //查询结果
        Page<DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);
        //封装结果
        long total = page.getTotal();
        List<DishVO> dishes = page.getResult();
        return new PageResult(total, dishes);
    }

    @Override
    public void delete(List<Long> ids) {
        //如果ids为空，直接返回，不删除任何数据
        if (ids.isEmpty()) {
            return;
        }
        //起售卖的菜不能删除
        for (Long id : ids) {
            Dish dish = dishMapper.getById(id);
            if (dish.getStatus() == StatusConstant.ENABLE) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }
        //判断当前服务项目是否被套餐关联被关联不能删除
        List<Long> setmealIds = setmealDishMapper.getSetmealDishIdsBySetmealId(ids);
        if (!setmealIds.isEmpty()) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }

        //删除服务项目
        for (Long id : ids) {
            dishMapper.deleteById(id);
            dishFlavorMapper.deleteByDishId(id);
        }
    }

    @Override
    public DishVO getByIdWithFlavor(Long id) {
        //根据id查询服务项目和服务项目口味
        Dish dish = dishMapper.getById(id);
        //根据服务项目id查询服务项目口味
        List<DishFlavor> flavors = dishFlavorMapper.selectByDishId(id);
        //将服务项目口味赋值给服务项目VO
        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish, dishVO);
        dishVO.setFlavors(flavors);
        return dishVO;
    }
    /**
     * 修改服务项目和服务项目口味
     * @param dishDTO
     * @return
     * */
    @Override
    public void updateWithFlavoring(DishDTO dishDTO) {
        Dish dish = new Dish();
        dish.setId(dishDTO.getId());
        //将服务项目DTO 转换为服务项目实体 把dishDTO的属性值复制到dish的属性中
        BeanUtils.copyProperties(dishDTO, dish);
        //更新服务项目
        dishMapper.updateById(dish);
        //根据服务项目id删除服务项目口味
        dishFlavorMapper.deleteByDishId(dishDTO.getId());
        //将服务项目口味赋值给服务项目VO
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && flavors.size() > 0) {
            //将服务项目id赋值给服务项目口味的服务项目id
            flavors.forEach(item -> item.setDishId(dishDTO.getId()));
            //插入n条数据
            dishFlavorMapper.insertBatch(flavors);
        }
    }

    /**
     * 根据分类id查询服务项目
     * @param dish
     * @return
     */
    @Override
    public List<DishVO> listWithFlavor(Dish dish) {
        //动态条件查询服务项目
        List<Dish> dishes = dishMapper.list(dish);
        List<DishVO> dishVOList = new ArrayList<>();
        for (Dish d : dishes) {
            //根据服务项目id查询服务项目口味
            List<DishFlavor> flavors = dishFlavorMapper.selectByDishId(d.getId());
            //将服务项目口味赋值给服务项目VO
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d, dishVO);
            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }
        return dishVOList;
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "setmealCache", allEntries = true)
    public void startOrStop(Integer status, Long id) {
        Dish dish = Dish.builder()
                .id(id)
                .status(status)
                .build();
        dishMapper.updateById(dish);

        // 服务项目停售后，包含该服务项目的在售套餐也必须停售，避免套餐中还包含未启售服务项目。
        if (StatusConstant.DISABLE.equals(status)) {
            List<Long> setmealIds = setmealDishMapper.getSetmealDishIdsBySetmealId(Collections.singletonList(id));
            if (setmealIds != null && !setmealIds.isEmpty()) {
                for (Long setmealId : setmealIds) {
                    Setmeal setmeal = Setmeal.builder()
                            .id(setmealId)
                            .status(StatusConstant.DISABLE)
                            .build();
                    setmealMapper.updateById(setmeal);
                }
                log.info("服务项目{}停售，关联套餐{}已自动停售", id, setmealIds);
            }
        }
    }
}
