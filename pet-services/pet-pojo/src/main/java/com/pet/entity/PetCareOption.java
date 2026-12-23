package com.pet.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 服务项目口味
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PetCareOption implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    //服务项目id
    private Long dishId;

    //口味名称
    private String name;

    //口味数据list
    private String value;

}
