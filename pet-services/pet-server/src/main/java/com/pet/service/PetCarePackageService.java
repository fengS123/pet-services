package com.pet.service;

import com.pet.dto.PetCarePackageDTO;
import com.pet.dto.PetCarePackagePageQueryDTO;
import com.pet.entity.PetCarePackage;
import com.pet.result.PageResult;
import com.pet.vo.PetServiceItemBriefVO;
import com.pet.vo.PetCarePackageVO;

import java.util.List;

public interface PetCarePackageService {

    /**
     * 条件查询
     * @param setmeal
     * @return
     */
    List<PetCarePackage> list(PetCarePackage setmeal);

    /**
     * 根据id查询服务项目选项
     * @param id
     * @return
     */
    List<PetServiceItemBriefVO> getDishItemById(Long id);

    /**
     * 新增套餐
     * @param setmealDTO
     */
    void saveWithDish(PetCarePackageDTO setmealDTO);

    /**
     * 分页查询套餐
     * @param setmealPageQueryDTO
     * @return
     */
    PageResult pageQuery(PetCarePackagePageQueryDTO setmealPageQueryDTO);

    /**
     * 批量删除套餐
     * @param ids
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据id查询套餐和关联的服务项目数据
     * @param id
     * @return
     */
    PetCarePackageVO getByIdWithDish(Long id);

    /**
     * 修改套餐
     * @param setmealDTO
     */
    void update(PetCarePackageDTO setmealDTO);

    /**
     * 套餐起售停售
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);
}