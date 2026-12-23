package com.pet.mapper;

import com.github.pagehelper.Page;
import com.pet.annotaion.AoutFill;
import com.pet.dto.PetCarePackagePageQueryDTO;
import com.pet.entity.PetCarePackage;
import com.pet.enumeration.OperationType;
import com.pet.vo.PetServiceItemBriefVO;
import com.pet.vo.PetCarePackageVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface PetCarePackageMapper {

    /**
     * 根据分类id查询套餐的数量
     * @param id
     * @return
     */
    @Select("select count(id) from setmeal where category_id = #{categoryId}")
    Integer countByCategoryId(Long id);

    List<PetCarePackage> list(PetCarePackage setmeal);

    /**
     * 根据套餐id查询服务项目选项
     * @param setmealId
     * @return
     */
    @Select("select sd.name, sd.copies, d.image, d.description " +
            "from setmeal_dish sd left join dish d on sd.dish_id = d.id " +
            "where sd.setmeal_id = #{setmealId}")
    List<PetServiceItemBriefVO> getDishItemBySetmealId(Long setmealId);

    /**
     * 新增套餐
     * @param setmeal
     */
    @AoutFill(value = OperationType.INSERT)
    void insert(PetCarePackage setmeal);

    /**
     * 根据id查询套餐
     * @param id
     * @return
     */
    @Select("select * from setmeal where id = #{id}")
    PetCarePackage getById(Long id);

    /**
     * 根据id删除套餐
     * @param id
     */
    @Delete("delete from setmeal where id = #{id}")
    void deleteById(Long id);

    /**
     * 修改套餐
     * @param setmeal
     */
    @AoutFill(value = OperationType.UPDATE)
    void updateById(PetCarePackage setmeal);

    /**
     * 分页查询套餐
     * @param setmealPageQueryDTO
     * @return
     */
    Page<PetCarePackageVO> pageQuery(PetCarePackagePageQueryDTO setmealPageQueryDTO);

    /**
     * 根据动态条件统计套餐数量（工作台套餐总览）
     */
    Integer countByMap(Map map);
}
