package com.pet.controller.admin;

import com.pet.result.Result;
import com.pet.utils.AliOssUtil;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/admin/common")
@Api(tags = "公共接口")
public class CommonConroller {
    @Autowired
    private AliOssUtil aliOssUtil;
    //文件上传
    @PostMapping("/upload")
    public Result<String> update(MultipartFile file) {
        log.info("文件上传");
        try {
            // 原始文件名
            String originalFilename = file.getOriginalFilename();
            //截取文件扩展名
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            // 生成随机文件名
            String objectName = UUID.randomUUID().toString() + suffix;
            //文件请求路径
            String filePah= aliOssUtil.upload(file.getBytes(), objectName);

            return Result.success(filePah);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
