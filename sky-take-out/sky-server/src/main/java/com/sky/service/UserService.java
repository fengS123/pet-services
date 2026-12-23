package com.sky.service;

import com.sky.dto.UserLoginDTO;
import com.sky.dto.UserProfileDTO;
import com.sky.entity.User;

public interface UserService {
    /**
     * 微信登录
     * @param userLoginDTO
     * @return
     */
    User wxLogin(UserLoginDTO userLoginDTO);

    /**
     * 更新用户头像昵称
     *
     * @param userId 当前登录用户id
     * @param userProfileDTO 头像昵称
     * @return 更新后的用户
     */
    User updateProfile(Long userId, UserProfileDTO userProfileDTO);
}
