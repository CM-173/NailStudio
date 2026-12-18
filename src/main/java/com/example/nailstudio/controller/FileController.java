package com.example.nailstudio.controller;

import com.example.nailstudio.common.Result;
import com.example.nailstudio.storage.FileStorage;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传接口
 */
@RestController
@RequestMapping("/files")
public class FileController {

    private final FileStorage fileStorage;

    public FileController(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    /**
     * 上传图片，返回可访问的 URL
     * 请求形式：POST /files/upload（multipart/form-data，字段名 file）
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传的文件不能为空");
        }
        String url = fileStorage.save(file);
        return Result.success("上传成功", url);
    }
}
