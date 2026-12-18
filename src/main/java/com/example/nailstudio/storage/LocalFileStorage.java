package com.example.nailstudio.storage;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class LocalFileStorage implements FileStorage {

    /** 上传文件保存目录（放到项目外面的固定位置） */
    private static final Path UPLOAD_DIR = Paths.get("D:/java/NailStudio/uploads");

    /** 文件对外访问的基础 URL */
    private static final String BASE_URL = "http://localhost:8082/uploads/";

    @Override
    public String save(MultipartFile file) {
        // 1. 拿到原文件名，提取后缀
        String original = file.getOriginalFilename();
        String suffix = "";
        if (original != null && original.contains(".")) {
            suffix = original.substring(original.lastIndexOf("."));
        }

        // 2. UUID 生成新名字，避免重名覆盖
        String newName = UUID.randomUUID() + suffix;

        try {
            // 3. 目录不存在就创建
            Files.createDirectories(UPLOAD_DIR);

            // 4. 把文件内容写入磁盘
            Path target = UPLOAD_DIR.resolve(newName);
            file.transferTo(target);

            // 5. 返回可访问 URL
            return BASE_URL + newName;
        } catch (IOException e) {
            throw new RuntimeException("文件保存失败", e);
        }
    }
}