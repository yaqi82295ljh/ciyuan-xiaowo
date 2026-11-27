package org.example.ljh.ciyuan.utils;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class UploadUtils {

    public static final File DIR = new File(
            System.getProperty("app.upload-dir",
                    System.getenv().getOrDefault("APP_UPLOAD_DIR", "D:/comhabby/uploads")));

    private UploadUtils() {
    }

    public static void ensureDir() throws IOException {
        if (!DIR.exists() && !DIR.mkdirs()) {
            throw new IOException("上传目录创建失败：" + DIR.getAbsolutePath());
        }
    }

    public static String extOf(String originalFilename) {
        if (originalFilename == null) return "";
        int dot = originalFilename.lastIndexOf('.');
        if (dot < 0) return "";
        return originalFilename.substring(dot);
    }

    public static String newName(String originalFilename) {
        return UUID.randomUUID().toString().replace("-", "") + extOf(originalFilename);
    }

    public static String save(MultipartFile file) throws IOException {
        ensureDir();
        String name = newName(file.getOriginalFilename());
        file.transferTo(new File(DIR.getAbsoluteFile(), name));
        return name;
    }

    public static String urlOf(String fileName) {
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/").path(fileName).toUriString();
    }

    public static boolean deleteByUrl(String url){
        if (url == null || url.isBlank()){
            return false;
        }
        int i = url.lastIndexOf('/');

        boolean result = false;
        if (i > 0) {
            url = url.trim();
           String name = url.substring(i+1);
            if (name.contains("..") || name.contains("/") || name.contains("\\")) {
                return false;
            }
            if (name.isBlank()) {
                return false;
            }
            File target = new File(DIR.getAbsoluteFile(), name);
           result = target.delete();
        }

        return result;
    }
}
