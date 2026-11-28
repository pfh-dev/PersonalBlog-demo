package com.springboot.springboot3.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 本地磁盘存储实现：未配置阿里云 OSS 时默认生效，保证 Demo 开箱即用。
 */
@Component
@ConditionalOnProperty(prefix = "aliyun.oss", name = "enabled", havingValue = "false", matchIfMissing = true)
public class LocalFileOperator implements FileStorageOperator {

    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp", "bmp");

    @Value("${file.upload-dir:./upload}")
    private String uploadDir;

    @Override
    public String upload(byte[] content, String originalFilename) throws Exception {
        String ext = extensionOf(originalFilename);
        if (!ALLOWED_EXT.contains(ext)) {
            throw new IllegalArgumentException("仅支持 jpg / jpeg / png / gif / webp / bmp 格式的图片");
        }
        String dir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;

        Path base = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path target = base.resolve(dir).resolve(fileName);
        Files.createDirectories(target.getParent());
        Files.write(target, content);

        // 返回绝对 URL，例如 http://localhost:8080/files/2026/11/xxx.png
        String prefix = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return prefix + "/files/" + dir + "/" + fileName;
    }

    private String extensionOf(String originalFilename) {
        if (originalFilename == null) {
            return "";
        }
        int dot = originalFilename.lastIndexOf('.');
        if (dot < 0 || dot == originalFilename.length() - 1) {
            return "";
        }
        return originalFilename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
