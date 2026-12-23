package com.pet.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * C端用户头像、昵称
 */
@Data
public class UserProfileDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 昵称，保存到 user.name */
    private String nickName;

    /** 头像地址，保存到 user.avatar（可选，不传则不修改头像） */
    private String avatarUrl;
}
