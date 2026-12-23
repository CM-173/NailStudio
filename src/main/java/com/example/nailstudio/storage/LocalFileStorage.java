package com.example.nailstudio.storage;

import com.example.nailstudio.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class LocalFileStorage implements FileStorage {

    /** 上传文件保存目录，来自配置 storage.upload-dir，可用环境变量 STORAGE_UPLOAD_DIR 覆盖 */
    private final Path uploadDir;

    /** 文件对外访问的基础 URL，来自配置 storage.base-url，可用环境变量 STORAGE_BASE_URL 覆盖 */
    private final String baseUrl;

    public LocalFileStorage(@Value("${storage.upload-dir}") String uploadDir,
                            @Value("${storage.base-url}") String baseUrl) {
        this.uploadDir = Paths.get(uploadDir);
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    }

    /** 魔数最多需要看 12 个字节（WEBP 的 "WEBP" 在偏移 8 处） */
    private static final int HEADER_LEN = 12;

    @Override
    public String save(MultipartFile file) {
        // 1. 读文件开头 12 个字节（流用 try-with-resources 自动关闭）
        byte[] header = new byte[HEADER_LEN];
        try (InputStream in = file.getInputStream()) {
            in.read(header);
        } catch (IOException e) {
            throw new RuntimeException("读取文件失败", e);
        }

        // 2. 按魔数判断真实图片类型（不信后缀，也不信 Content-Type）
        String type = detectImageType(header);
        if (type == null) {
            throw new BusinessException("只允许上传 PNG / JPG / GIF / WEBP 图片");
        }

        // 3. 后缀用真实类型决定；名字用 UUID，避免重名覆盖和路径穿越
        String newName = UUID.randomUUID() + "." + type;

        try {
            Files.createDirectories(uploadDir);
            Path target = uploadDir.resolve(newName);
            file.transferTo(target);
            return baseUrl + newName;
        } catch (IOException e) {
            throw new RuntimeException("文件保存失败", e);
        }
    }

    /**
     * 按文件头魔数识别图片类型，不认识返回 null
     */
    private String detectImageType(byte[] header) {
        // PNG: 89 50 4E 47
        if (startsWith(header, 0, new int[]{0x89, 0x50, 0x4E, 0x47})) {
            return "png";
        }
        // JPG: FF D8 FF
        if (startsWith(header, 0, new int[]{0xFF, 0xD8, 0xFF})) {
            return "jpg";
        }
        // GIF: 47 49 46 38（"GIF8"）
        if (startsWith(header, 0, new int[]{0x47, 0x49, 0x46, 0x38})) {
            return "gif";
        }
        // WEBP: 0~3 是 "RIFF"，8~11 是 "WEBP"
        if (startsWith(header, 0, new int[]{0x52, 0x49, 0x46, 0x46})
                && startsWith(header, 8, new int[]{0x57, 0x45, 0x42, 0x50})) {
            return "webp";
        }
        return null;
    }

    /**
     * 判断 header 从 offset 开始，是否与 expected 的每个字节相等
     */
    private boolean startsWith(byte[] header, int offset, int[] expected) {
        if (header.length < offset + expected.length) {
            return false;
        }
        for (int i = 0; i < expected.length; i++) {
            // byte 是有符号的，& 0xFF 转成 0~255 的无符号值再比较
            if ((header[offset + i] & 0xFF) != expected[i]) {
                return false;
            }
        }
        return true;
    }
}
