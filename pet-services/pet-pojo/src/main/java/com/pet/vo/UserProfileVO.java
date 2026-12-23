package com.pet.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * C端用户头像、昵称
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /** 昵称（对应 user.name） */
    private String nickName;

    /** 头像地址（对应 user.avatar） */
    private String avatarUrl;
}
