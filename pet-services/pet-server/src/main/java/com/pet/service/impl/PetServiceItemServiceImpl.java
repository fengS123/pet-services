package com.pet.service.impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.pet.constant.MessageConstant;
import com.pet.constant.StatusConstant;
import com.pet.dto.PetServiceItemDTO;
import com.pet.dto.PetServiceItemPageQueryDTO;
import com.pet.entity.PetServiceItem;
import com.pet.entity.PetCareOption;
import com.pet.entity.PetCarePackage;
import com.pet.exception.DeletionNotAllowedException;
import com.pet.mapper.PetCareOptionMapper;
import com.pet.mapper.PetServiceItemMapper;
import com.pet.mapper.PetCarePackageItemMapper;
import com.pet.mapper.PetCarePackageMapper;
import com.pet.result.PageResult;
import com.pet.service.PetServiceItemService;
import com.pet.vo.PetServiceItemVO;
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
public class PetServiceItemServiceImpl implements PetServiceItemService {
    @Autowired
    private PetServiceItemMapper dishMapper;

    @Autowired
    private PetCareOptionMapper dishFlavorMapper;

    @Autowired
    private PetCarePackageItemMapper setmealDishMapper;

    @Autowired
    private PetCarePackageMapper setmealMapper;

    // Transactional 注解，用于开启事务 ，默认开启只读事务
    @Transactional
    public void saveWithFlavoring(PetServiceItemDTO dishDTO) {
        PetServiceItem dish = new PetServiceItem();
        dish.setName(dishDTO.getName());
        //将服务项目DTO 转换为服务项目实体 把dishDTO的属性值复制到dish的属性中
        //BeanUtils.copyProperties() 方法，用于将一个对象的属性值复制到另一个对象的属性中
        //为什么要复制？因为要将服务项目DTO的属性值复制到服务项目实体的属性中
        BeanUtils.copyProperties(dishDTO, dish);
        //像服务项目表中插入服务项目
        dishMapper.insert(dish);
        //像服务项目口味表中插入服务项目口味
        List<PetCareOption> flavors = dishDTO.getFlavors();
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
    public PageResult page(PetServiceItemPageQueryDTO dishPageQueryDTO) {
        //分页查询
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        //查询结果
        Page<PetServiceItemVO> page = dishMapper.pageQuery(dishPageQueryDTO);
        //封装结果
        long total = page.getTotal();
        List<PetServiceItemVO> dishes = page.getResult();
        return new PageResult(total, dishes);
    }

    @Override
    @Transactional
    public void delete(List<Long> ids) {
        //如果ids为空，直接返回，不删除任何数据
        if (ids.isEmpty()) {
            return;
        }
        //起售卖的菜不能删除
        for (Long id : ids) {
            PetServiceItem dish = dishMapper.getById(id);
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
    public PetServiceItemVO getByIdWithFlavor(Long id) {
        //根据id查询服务项目和服务项目口味
        PetServiceItem dish = dishMapper.getById(id);
        //根据服务项目id查询服务项目口味
        List<PetCareOption> flavors = dishFlavorMapper.selectByDishId(id);
        //将服务项目口味赋值给服务项目VO
        PetServiceItemVO dishVO = new PetServiceItemVO();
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
    @Transactional
    public void updateWithFlavoring(PetServiceItemDTO dishDTO) {
        PetServiceItem dish = new PetServiceItem();
        dish.setId(dishDTO.getId());
        //将服务项目DTO 转换为服务项目实体 把dishDTO的属性值复制到dish的属性中
        BeanUtils.copyProperties(dishDTO, dish);
        //更新服务项目
        dishMapper.updateById(dish);
        //根据服务项目id删除服务项目口味
        dishFlavorMapper.deleteByDishId(dishDTO.getId());
        //将服务项目口味赋值给服务项目VO
        List<PetCareOption> flavors = dishDTO.getFlavors();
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
    public List<PetServiceItemVO> listWithFlavor(PetServiceItem dish) {
        //动态条件查询服务项目
        List<PetServiceItem> dishes = dishMapper.list(dish);
        List<PetServiceItemVO> dishVOList = new ArrayList<>();
        for (PetServiceItem d : dishes) {
            //根据服务项目id查询服务项目口味
            List<PetCareOption> flavors = dishFlavorMapper.selectByDishId(d.getId());
            //将服务项目口味赋值给服务项目VO
            PetServiceItemVO dishVO = new PetServiceItemVO();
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
        PetServiceItem dish = PetServiceItem.builder()
                .id(id)
                .status(status)
                .build();
        dishMapper.updateById(dish);

        // 服务项目停售后，包含该服务项目的在售套餐也必须停售，避免套餐中还包含未启售服务项目。
        if (StatusConstant.DISABLE.equals(status)) {
            List<Long> setmealIds = setmealDishMapper.getSetmealDishIdsBySetmealId(Collections.singletonList(id));
            if (setmealIds != null && !setmealIds.isEmpty()) {
                for (Long setmealId : setmealIds) {
                    PetCarePackage setmeal = PetCarePackage.builder()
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
