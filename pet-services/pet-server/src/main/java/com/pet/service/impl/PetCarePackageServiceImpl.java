package com.pet.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.pet.constant.MessageConstant;
import com.pet.constant.StatusConstant;
import com.pet.dto.PetCarePackageDTO;
import com.pet.dto.PetCarePackagePageQueryDTO;
import com.pet.entity.PetServiceItem;
import com.pet.entity.PetCarePackage;
import com.pet.entity.PetCarePackageItem;
import com.pet.exception.DeletionNotAllowedException;
import com.pet.exception.PetCarePackageEnableFailedException;
import com.pet.mapper.PetServiceItemMapper;
import com.pet.mapper.PetCarePackageItemMapper;
import com.pet.mapper.PetCarePackageMapper;
import com.pet.result.PageResult;
import com.pet.service.PetCarePackageService;
import com.pet.vo.PetServiceItemBriefVO;
import com.pet.vo.PetCarePackageVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 套餐业务实现
 */
@Service
@Slf4j
public class PetCarePackageServiceImpl implements PetCarePackageService {

    @Autowired
    private PetCarePackageMapper setmealMapper;
    @Autowired
    private PetCarePackageItemMapper setmealDishMapper;
    @Autowired
    private PetServiceItemMapper dishMapper;

    @Override
    public List<PetCarePackage> list(PetCarePackage setmeal) {
        List<PetCarePackage> list = setmealMapper.list(setmeal);
        return list;
    }

    @Override
    public List<PetServiceItemBriefVO> getDishItemById(Long id) {
        return setmealMapper.getDishItemBySetmealId(id);
    }

    @Override
    @Transactional
    public void saveWithDish(PetCarePackageDTO setmealDTO) {
        PetCarePackage setmeal = new PetCarePackage();
        BeanUtils.copyProperties(setmealDTO, setmeal);

        setmealMapper.insert(setmeal);

        List<PetCarePackageItem> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes != null && setmealDishes.size() > 0) {
            setmealDishes.forEach(sd -> sd.setSetmealId(setmeal.getId()));
            setmealDishMapper.insertBatch(setmealDishes);
        }
    }

    @Override
    public PageResult pageQuery(PetCarePackagePageQueryDTO setmealPageQueryDTO) {
        PageHelper.startPage(setmealPageQueryDTO.getPage(), setmealPageQueryDTO.getPageSize());
        Page<PetCarePackageVO> page = setmealMapper.pageQuery(setmealPageQueryDTO);
        long total = page.getTotal();
        List<PetCarePackageVO> records = page.getResult();
        return new PageResult(total, records);
    }

    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {
        for (Long id : ids) {
            PetCarePackage setmeal = setmealMapper.getById(id);
            if (setmeal.getStatus() == StatusConstant.ENABLE) {
                throw new DeletionNotAllowedException(MessageConstant.SETMEAL_ON_SALE);
            }
        }

        for (Long id : ids) {
            setmealMapper.deleteById(id);
            setmealDishMapper.deleteBySetmealId(id);
        }
    }

    @Override
    public PetCarePackageVO getByIdWithDish(Long id) {
        PetCarePackage setmeal = setmealMapper.getById(id);
        List<PetCarePackageItem> setmealDishes = setmealDishMapper.getBySetmealId(id);

        PetCarePackageVO setmealVO = new PetCarePackageVO();
        BeanUtils.copyProperties(setmeal, setmealVO);
        setmealVO.setSetmealDishes(setmealDishes);
        return setmealVO;
    }

    @Override
    @Transactional
    public void update(PetCarePackageDTO setmealDTO) {
        PetCarePackage setmeal = new PetCarePackage();
        BeanUtils.copyProperties(setmealDTO, setmeal);

        setmealMapper.updateById(setmeal);

        setmealDishMapper.deleteBySetmealId(setmealDTO.getId());

        List<PetCarePackageItem> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes != null && setmealDishes.size() > 0) {
            setmealDishes.forEach(sd -> sd.setSetmealId(setmealDTO.getId()));
            setmealDishMapper.insertBatch(setmealDishes);
        }
    }

    @Override
    public void startOrStop(Integer status, Long id) {
        if (StatusConstant.ENABLE.equals(status)) {
            // 只校验当前套餐包含的服务项目，不能用全店所有停售服务项目来判断。
            List<PetCarePackageItem> setmealDishes = setmealDishMapper.getBySetmealId(id);
            if (setmealDishes == null || setmealDishes.isEmpty()) {
                throw new PetCarePackageEnableFailedException("套餐内未包含服务项目，无法启售");
            }
            for (PetCarePackageItem setmealDish : setmealDishes) {
                PetServiceItem dish = dishMapper.getById(setmealDish.getDishId());
                if (dish == null || !StatusConstant.ENABLE.equals(dish.getStatus())) {
                    log.info("套餐{}启售失败，服务项目{}未启售", id, setmealDish.getName());
                    throw new PetCarePackageEnableFailedException(MessageConstant.SETMEAL_ENABLE_FAILED);
                }
            }
        }

        PetCarePackage setmeal = PetCarePackage.builder()
                .id(id)
                .status(status)
                .build();
        setmealMapper.updateById(setmeal);
    }
}
