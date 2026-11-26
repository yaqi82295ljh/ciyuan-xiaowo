package org.example.ljh.ciyuan.utils;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 上传相关的小工具。
 */
public final class UploadUtils {

    /** 上传根目录：优先 -Dapp.upload-dir，其次环境变量 APP_UPLOAD_DIR，最后本地默认值 */
    public static final File DIR = new File(
            System.getProperty("app.upload-dir",
                    System.getenv().getOrDefault("APP_UPLOAD_DIR", "D:/comhabby/uploads")));

    private UploadUtils() {
    }

    /** 确保上传目录存在 */
    public static void ensureDir() throws IOException {
        if (!DIR.exists() && !DIR.mkdirs()) {
            throw new IOException("上传目录创建失败：" + DIR.getAbsolutePath());
        }
    }

    /** 取扩展名，没有后缀返回空串 */
    public static String extOf(String originalFilename) {
        if (originalFilename == null) return "";
        int dot = originalFilename.lastIndexOf('.');
        if (dot < 0) return "";
        return originalFilename.substring(dot);
    }

    /** 随机文件名 + 原扩展名 */
    public static String newName(String originalFilename) {
        return UUID.randomUUID().toString().replace("-", "") + extOf(originalFilename);
    }

    /** 存盘，返回生成的文件名 */
    public static String save(MultipartFile file) throws IOException {
        ensureDir();
        String name = newName(file.getOriginalFilename());
        file.transferTo(new File(DIR.getAbsoluteFile(), name));
        return name;
    }

    /**
     * 文件名 → 可访问网址。
     */
    public static String urlOf(String fileName) {
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/").path(fileName).toUriString();
    }

    /**删除文件  */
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
