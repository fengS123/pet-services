package com.sky.utils;

import com.sky.exception.UserProfileException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 头像本地存储：保存到 ${user.dir}/uploads/avatar，并通过 /uploads/avatar/** 提供访问。
 * 不依赖第三方 OSS，也不修改数据库结构。
 */
@Slf4j
@Component
public class AvatarStorage {

    private static final Set<String> ALLOWED_EXTENSIONS =
            new HashSet<>(Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".webp"));
    private static final long MAX_AVATAR_SIZE = 5L * 1024 * 1024;

    private final Path avatarDir;

    public AvatarStorage() {
        this.avatarDir = Paths.get(System.getProperty("user.dir"), "uploads", "avatar")
                .toAbsolutePath().normalize();
        try {
            Files.createDirectories(avatarDir);
        } catch (IOException e) {
            log.warn("创建头像存储目录失败: {}", avatarDir, e);
        }
    }

    public Path getAvatarDir() {
        return avatarDir;
    }

    /**
     * 供 Spring MVC 静态资源映射使用的 file: 目录地址。
     */
    public String getResourceLocation() {
        String uri = avatarDir.toUri().toString();
        return uri.endsWith("/") ? uri : uri + "/";
    }

    /**
     * 校验并保存头像文件，返回随机生成的、不可猜测的文件名。
     */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new UserProfileException("请选择要上传的头像");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new UserProfileException("头像文件不能超过5MB");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null) {
            int dot = originalFilename.lastIndexOf('.');
            if (dot >= 0) {
                extension = originalFilename.substring(dot).toLowerCase(Locale.ROOT);
            }
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new UserProfileException("仅支持 jpg、jpeg、png、gif、webp 格式的头像");
        }

        String filename = UUID.randomUUID().toString().replace("-", "") + extension;
        Path target = avatarDir.resolve(filename).normalize();
        if (!target.startsWith(avatarDir)) {
            throw new UserProfileException("头像文件名不合法");
        }

        try {
            Files.createDirectories(avatarDir);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            log.info("头像已保存: {}", target);
            return filename;
        } catch (IOException e) {
            log.error("保存头像失败: {}", target, e);
            throw new UserProfileException("头像上传失败，请重试");
        }
    }
}
