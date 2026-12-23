package com.pet.mapper;

import com.github.pagehelper.Page;
import com.pet.annotaion.AoutFill;
import com.pet.enumeration.OperationType;
import com.pet.dto.PetCategoryPageQueryDTO;
import com.pet.entity.PetCategory;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface PetCategoryMapper {

    /**
     * 插入数据
     * @param category
     */
    @Insert("insert into category(type, name, sort, status, create_time, update_time, create_user, update_user)" +
            " VALUES" +
            " (#{type}, #{name}, #{sort}, #{status}, #{createTime}, #{updateTime}, #{createUser}, #{updateUser})")
    @AoutFill(value = OperationType.INSERT)
    void insert(PetCategory category);

    /**
     * 分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    Page<PetCategory> pageQuery(PetCategoryPageQueryDTO categoryPageQueryDTO);

    /**
     * 根据id删除分类
     * @param id
     */
    @Delete("delete from category where id = #{id}")
    void deleteById(Long id);

    /**
     * 根据id修改分类
     * @param category
     */
    void update(PetCategory category);

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    List<PetCategory> list(Integer type);
}
