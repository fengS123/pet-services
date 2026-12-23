package com.pet.service;

import com.pet.dto.PetServiceItemDTO;
import com.pet.dto.PetServiceItemPageQueryDTO;
import com.pet.entity.PetServiceItem;
import com.pet.result.PageResult;
import com.pet.vo.PetServiceItemVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

public interface PetServiceItemService {

    /**
     * 新增服务项目和对应的口味
     * @param dishDTO
     */
    void saveWithFlavoring(PetServiceItemDTO dishDTO);

    /**
     * 服务项目分页查询
     * @param queryDTO
     * @return
     */
    PageResult page(PetServiceItemPageQueryDTO queryDTO);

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
    PetServiceItemVO getByIdWithFlavor(Long id);

    /**
     * 修改服务项目和服务项目口味
     * @param dishDTO
    **/
    void updateWithFlavoring(PetServiceItemDTO dishDTO);
    /**
     * 根据分类id查询服务项目
     * @param dish
     * @return
     */
    List<PetServiceItemVO> listWithFlavor(PetServiceItem dish);

    /**
     * 服务项目起售停售
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);
}