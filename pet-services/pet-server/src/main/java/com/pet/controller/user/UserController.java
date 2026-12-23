package com.pet.controller.user;

import com.pet.constant.JwtClaimsConstant;
import com.pet.context.BaseContext;
import com.pet.dto.UserLoginDTO;
import com.pet.dto.UserProfileDTO;
import com.pet.entity.User;
import com.pet.properties.JwtProperties;
import com.pet.result.Result;
import com.pet.service.UserService;
import com.pet.utils.AvatarStorage;
import com.pet.utils.JwtUtil;
import com.pet.vo.UserLoginVO;
import com.pet.vo.UserProfileVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user/user")
@Api(tags = "用户管理")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private AvatarStorage avatarStorage;

    @PostMapping("/login")
    @ApiOperation(value = "微信登录")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO userLoginDTO) {
        User user = userService.wxLogin(userLoginDTO);
//        生成令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims);

        UserLoginVO userLoginVO = UserLoginVO.builder()
                .id(user.getId())
                .openid(user.getOpenid())
                .token(token)
                .nickName(user.getName())
                .avatarUrl(user.getAvatar())
                .build();

        return Result.success(userLoginVO);
    }

    @PostMapping("/profile")
    @ApiOperation(value = "更新用户头像昵称")
    public Result<UserProfileVO> updateProfile(@RequestBody UserProfileDTO userProfileDTO) {
        User user = userService.updateProfile(BaseContext.getCurrentId(), userProfileDTO);
        UserProfileVO userProfileVO = UserProfileVO.builder()
                .id(user.getId())
                .nickName(user.getName())
                .avatarUrl(user.getAvatar())
                .build();
        return Result.success(userProfileVO);
    }

    @PostMapping("/avatar")
    @ApiOperation(value = "上传用户头像")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String filename = avatarStorage.store(file);
        String avatarUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/avatar/")
                .path(filename)
                .toUriString();
        return Result.success(avatarUrl);
    }
}
