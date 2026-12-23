package com.pet.service;

import com.pet.dto.PetCategoryDTO;
import com.pet.dto.PetCategoryPageQueryDTO;
import com.pet.entity.PetCategory;
import com.pet.result.PageResult;
import java.util.List;

public interface PetCategoryService {

    /**
     * 新增分类
     * @param categoryDTO
     */
    void save(PetCategoryDTO categoryDTO);

    /**
     * 分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    PageResult pageQuery(PetCategoryPageQueryDTO categoryPageQueryDTO);

    /**
     * 根据id删除分类
     * @param id
     */
    void deleteById(Long id);

    /**
     * 修改分类
     * @param categoryDTO
     */
    void update(PetCategoryDTO categoryDTO);

    /**
     * 启用、禁用分类
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    List<PetCategory> list(Integer type);
}
