package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.dto.UserProfileDTO;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.exception.UserNotLoginException;
import com.sky.exception.UserProfileException;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    private static final String WX_LOGIN = "https://api.weixin.qq.com/sns/jscode2session";
    @Autowired
    private WeChatProperties weChatProperties;

    @Autowired
    private UserMapper userMapper;
    /**
     * 微信登录
     *
     * @param userLoginDTO
     * @return
     */
    @Override
    public User wxLogin(UserLoginDTO userLoginDTO) {
        Map<String, String> map=new HashMap<>();
        map.put("appid", weChatProperties.getAppid());
        map.put("secret", weChatProperties.getSecret());
        map.put("js_code", userLoginDTO.getCode());
        map.put("grant_type", "authorization_code");

        log.info("调用微信登录接口, appid={}, code={}", weChatProperties.getAppid(), userLoginDTO.getCode());
        String json = HttpClientUtil.doGet(WX_LOGIN, map);
        log.info("微信登录接口返回: {}", json);

        JSONObject jsonObject = JSON.parseObject(json);
        String openid = jsonObject.getString("openid");
        if(openid==null){
            String errCode = jsonObject.getString("errcode");
            String errMsg = jsonObject.getString("errmsg");
            log.error("微信登录失败, errcode={}, errmsg={}", errCode, errMsg);
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }
//        判断当前用户是否是新用户
        User user = userMapper.getUserByOpenid(openid);
//        如果是新用户，调用注册方法注册用户
        if(user==null){
            user= User.builder()
                    .openid(openid)
                    .createTime(LocalDateTime.now())
                    .build();
            userMapper.insert(user);
        }
//         返回这个用户对象
        return user;
    }

    /**
     * 更新用户头像昵称。name 存昵称，avatar 存头像地址。
     */
    @Override
    public User updateProfile(Long userId, UserProfileDTO userProfileDTO) {
        if (userId == null) {
            throw new UserNotLoginException(MessageConstant.USER_NOT_LOGIN);
        }
        if (userProfileDTO == null) {
            throw new UserProfileException("用户资料不能为空");
        }
        String nickName = userProfileDTO.getNickName() == null ? "" : userProfileDTO.getNickName().trim();
        if (nickName.isEmpty()) {
            throw new UserProfileException("昵称不能为空");
        }
        if (nickName.codePointCount(0, nickName.length()) > 20) {
            throw new UserProfileException("昵称不能超过20个字符");
        }
        User user = userMapper.getById(userId);
        if (user == null) {
            throw new UserProfileException("用户不存在");
        }
//        头像地址校验
        String avatarUrl = userProfileDTO.getAvatarUrl();
        if (avatarUrl != null) {
            avatarUrl = avatarUrl.trim();
            if (avatarUrl.isEmpty()) {
                avatarUrl = null;
            }
        }
//        头像地址校验
        if (avatarUrl != null) {
            if (avatarUrl.length() > 500) {
                throw new UserProfileException("头像地址过长");
            }
            String lower = avatarUrl.toLowerCase(Locale.ROOT);
            if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
                throw new UserProfileException("头像地址格式不正确");
            }
        }
//        更新用户头像昵称
        User update = User.builder()
                .id(userId)
                .name(nickName)
                .avatar(avatarUrl)
                .build();
        userMapper.updateProfile(update);
        return userMapper.getById(userId);
    }
}
