package com.fresh.delivery.controller;

import com.fresh.delivery.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    @Value("${upload.path:uploads/}")
    private String uploadPath;

    private static final long MAX_SIZE = 10 * 1024 * 1024L; // 10MB
    private static final String[] ALLOWED_MIME = {"image/jpeg", "image/png", "image/gif", "image/webp", "image/jpg"};
    private static final String[] ALLOWED_EXT  = {".jpg", ".jpeg", ".png", ".gif", ".webp"};

    /**
     * 上传单张图片
     * POST /api/upload/image
     */
    @PostMapping("/image")
    public R<?> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return R.fail("请选择文件");
        }
        if (file.getSize() > MAX_SIZE) {
            return R.fail("文件大小不能超过10MB");
        }
        // 优先用 Content-Type 判断，为空或 octet-stream 时回退用扩展名判断
        String contentType = file.getContentType();
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        boolean isImage = false;
        if (contentType != null && !contentType.equals("application/octet-stream")) {
            for (String t : ALLOWED_MIME) {
                if (t.equalsIgnoreCase(contentType)) { isImage = true; break; }
            }
        }
        if (!isImage) {
            for (String ext : ALLOWED_EXT) {
                if (original.endsWith(ext)) { isImage = true; break; }
            }
        }
        if (!isImage) {
            return R.fail("只允许上传图片（JPG/PNG/GIF/WEBP）");
        }
        try {
            // 按日期分目录存储，使用绝对路径（相对路径在内嵌 Tomcat 中会解析到临时目录）
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String baseAbsPath = new File(uploadPath).getAbsolutePath();
            File folder = new File(baseAbsPath, dateDir);
            if (!folder.exists()) folder.mkdirs();

            // 生成唯一文件名
            String ext = (original.contains("."))
                    ? original.substring(original.lastIndexOf("."))
                    : ".jpg";
            String filename = UUID.randomUUID().toString().replace("-", "") + ext;
            String relativePath = dateDir + "/" + filename;

            // 必须用绝对 File 对象，否则 transferTo 解析到 Tomcat 临时目录
            file.transferTo(new File(folder.getAbsolutePath(), filename));

            // 返回可访问的URL
            String url = "/uploads/" + relativePath;
            Map<String, String> data = new HashMap<>();
            data.put("url", url);
            data.put("filename", filename);
            return R.ok(data);
        } catch (IOException e) {
            return R.fail("文件上传失败：" + e.getMessage());
        }
    }
}
