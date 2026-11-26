package org.example.ljh.ciyuan.utils;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/** 缩略图工具：给上传的原图生成 thumb_xxx.jpg */
public final class ThumbUtils {

    /** 缩略图宽度 */
    public static final int THUMB_WIDTH = 480;

    /**
     * JPEG 压缩质量。
     * <p>1.0 是无损级别，480px 宽的缩略图也能到 100KB 以上，而它在页面上只显示 200~300px。
     * 0.82 在缩略图这个尺寸下肉眼几乎看不出差别，体积能降 40% 左右，首页首屏明显变快。</p>
     */
    public static final float THUMB_QUALITY = 0.82f;

    private ThumbUtils() {
    }

    /**
     * 为上传目录里的原图生成缩略图。
     *
     * @param sourceName 原图文件名
     * @return 缩略图文件名（thumb_xxx.jpg）；读不出图或失败返回 null，调用方按"没有缩略图"处理
     */
    public static String make(String sourceName) {
        try {
            BufferedImage src = ImageIO.read(new File(UploadUtils.DIR.getAbsoluteFile(), sourceName));
            if (src == null) return null;

            int tw = Math.min(THUMB_WIDTH, src.getWidth());
            int th = Math.max(1, src.getHeight() * tw / src.getWidth()); //高度按原比例算

            BufferedImage dst = new BufferedImage(tw, th, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = dst.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, tw, th);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, tw, th, null);
            g.dispose();

            int dot = sourceName.lastIndexOf('.');
            String base = dot > 0 ? sourceName.substring(0, dot) : sourceName;
            String thumbName = "thumb_" + base + ".jpg";
            writeJpeg(dst, new File(UploadUtils.DIR.getAbsoluteFile(), thumbName), THUMB_QUALITY);

            return thumbName;
        } catch (Exception e) {

            e.printStackTrace();
            return null;
        }
    }

    /**
     * 读上传目录里某张图的真实像素尺寸。
     * <p>前端传的 width/height 可能是 0（老版页面、或者某些浏览器读不出来），
     * 存成 0 之后详情页就没法按比例占位，图片一加载完会把下面的内容顶下去。</p>
     *
     * @return {宽, 高}；文件读不出来（损坏、或者根本不是图片）返回 null
     */
    public static int[] sizeOf(String fileName) {
        try {
            BufferedImage src = ImageIO.read(new File(UploadUtils.DIR.getAbsoluteFile(), fileName));
            if (src == null) return null;
            return new int[]{src.getWidth(), src.getHeight()};
        } catch (Exception e) {
            return null;
        }
    }

    private static void writeJpeg(BufferedImage img, File out, float quality) throws IOException {
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(quality);


        Files.deleteIfExists(out.toPath());

        try (ImageOutputStream os = ImageIO.createImageOutputStream(out)) {
            writer.setOutput(os);
            writer.write(null, new IIOImage(img, null, null), param);
        } finally {
            writer.dispose();
        }
    }
}
