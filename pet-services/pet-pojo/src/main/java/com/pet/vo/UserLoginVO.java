package com.pet.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginVO implements Serializable {

    private Long id;
    private String openid;
    private String token;
    /** 用户昵称（user.name），未设置时为 null */
    private String nickName;
    /** 用户头像（user.avatar），未设置时为 null */
    private String avatarUrl;

}
