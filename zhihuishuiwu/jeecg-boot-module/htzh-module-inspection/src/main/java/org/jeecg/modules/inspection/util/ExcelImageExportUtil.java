package org.jeecg.modules.inspection.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.*;
import org.jeecg.modules.managesystem.entity.TFiles;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;
import java.util.List;

/**
 * Excel图片导出工具类 - 精确控制图片大小版本
 */
@Slf4j
@Component
public class ExcelImageExportUtil {

    @Value("${jeecg.path.upload:}")
    private String uploadPath;

    @Value("${jeecg.uploadType:}")
    private String uploadType;

    private static String staticUploadPath;
    private static String staticUploadType;

    @PostConstruct
    public void init() {
        staticUploadPath = uploadPath;
        staticUploadType = uploadType;
    }

    /**
     * 创建表头样式
     */
    public static XSSFCellStyle createHeaderStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        return style;
    }

    /**
     * 创建数据样式
     */
    public static XSSFCellStyle createDataStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setWrapText(true);
        return style;
    }

    /**
     * 创建图片单元格样式
     */
    public static XSSFCellStyle createImageCellStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        return style;
    }

    /**
     * 设置单元格值
     */
    public static void setCellValue(XSSFRow row, int colNum, Object value, XSSFCellStyle style) {
        XSSFCell cell = row.createCell(colNum);

        if (style != null) {
            cell.setCellStyle(style);
        }

        if (value == null) {
            cell.setCellValue("");
        } else if (value instanceof java.util.Date) {
            cell.setCellValue((Date) value);
        } else if (value instanceof java.sql.Date) {
            cell.setCellValue(new java.util.Date(((java.sql.Date) value).getTime()));
        } else if (value instanceof Number) {
            if (value instanceof Double || value instanceof Float) {
                cell.setCellValue(((Number) value).doubleValue());
            } else {
                cell.setCellValue(((Number) value).longValue());
            }
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else {
            cell.setCellValue(value.toString());
        }
    }

    /**
     * 插入精确大小的图片到单元格（2.5cm × 2.5cm）
     * 这个方法更稳定，会读取图片原始尺寸并进行精确缩放
     */
    public static void insertPreciseSizeImage(XSSFWorkbook workbook, XSSFSheet sheet, int rowNum, int colNum,
                                              TFiles file) {
        if (file == null || !StringUtils.hasText(file.getFileUrl())) {
            return;
        }

        try {
            XSSFDrawing drawing = sheet.createDrawingPatriarch();

            // 读取图片数据
            byte[] imageBytes = readImageBytes(file.getFileUrl());
            if (imageBytes == null || imageBytes.length == 0) {
                log.warn("读取图片失败: {}", file.getFileUrl());
                return;
            }

            // 获取图片类型
            int pictureType = getPictureType(file.getFileName());
            int pictureIdx = workbook.addPicture(imageBytes, pictureType);

            // 创建锚点
            XSSFClientAnchor anchor = workbook.getCreationHelper().createClientAnchor();

            // 设置锚点位置（固定在一个单元格内）
            anchor.setCol1(colNum);
            anchor.setCol2(colNum + 1);
            anchor.setRow1(rowNum);
            anchor.setRow2(rowNum + 1);

            // 使用固定边距，确保图片在单元格内
            int margin = 5000; // 边距

            // 设置图片大小为2.5cm × 2.5cm
            // Excel单位转换：1 cm = 360000 EMU
            int cmInEMU = 360000;
            int imageSize = (int)(2.5 * cmInEMU); // 2.5cm对应的EMU

            // 设置锚点位置（居中显示）
            anchor.setDx1(margin);
            anchor.setDx2(margin + imageSize);
            anchor.setDy1(margin);
            anchor.setDy2(margin + imageSize);

            // 插入图片
            XSSFPicture picture = drawing.createPicture(anchor, pictureIdx);

            // 强制图片使用我们设置的锚点大小
            picture.resize();

            log.debug("成功插入精确大小图片: {}cm × {}cm, 文件: {}", 2.5, 2.5, file.getFileName());

        } catch (Exception e) {
            log.error("插入精确大小图片失败: {}", file.getFileUrl(), e);
        }
    }

    /**
     * 插入图片并保持原始比例（限制最大尺寸为2.5cm）
     */
    public static void insertImageWithRatio(XSSFWorkbook workbook, XSSFSheet sheet, int rowNum, int colNum,
                                            TFiles file) {
        if (file == null || !StringUtils.hasText(file.getFileUrl())) {
            return;
        }

        try {
            XSSFDrawing drawing = sheet.createDrawingPatriarch();

            // 读取图片数据
            byte[] imageBytes = readImageBytes(file.getFileUrl());
            if (imageBytes == null || imageBytes.length == 0) {
                return;
            }

            // 读取图片原始尺寸
            BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (originalImage == null) {
                return;
            }

            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();

            // 获取图片类型
            int pictureType = getPictureType(file.getFileName());
            int pictureIdx = workbook.addPicture(imageBytes, pictureType);

            // 创建锚点
            XSSFClientAnchor anchor = workbook.getCreationHelper().createClientAnchor();
            anchor.setCol1(colNum);
            anchor.setCol2(colNum + 1);
            anchor.setRow1(rowNum);
            anchor.setRow2(rowNum + 1);

            // 计算缩放比例（限制最大尺寸为2.5cm）
            double cmInEMU = 360000.0;
            double maxSize = 2.5 * cmInEMU;

            // 计算宽高比例
            double ratio = (double) originalWidth / originalHeight;

            // 计算缩放后的尺寸（保持原比例）
            int scaledWidth, scaledHeight;
            if (originalWidth > originalHeight) {
                // 宽图
                scaledWidth = (int) maxSize;
                scaledHeight = (int) (maxSize / ratio);
            } else {
                // 高图或方图
                scaledHeight = (int) maxSize;
                scaledWidth = (int) (maxSize * ratio);
            }

            // 居中显示
            int marginX = (int) ((maxSize - scaledWidth) / 2);
            int marginY = (int) ((maxSize - scaledHeight) / 2);

            // 确保边距不小于0
            marginX = Math.max(0, marginX);
            marginY = Math.max(0, marginY);

            // 设置图片位置和大小
            int baseMargin = 5000; // 基础边距
            anchor.setDx1(baseMargin + marginX);
            anchor.setDx2(baseMargin + marginX + scaledWidth);
            anchor.setDy1(baseMargin + marginY);
            anchor.setDy2(baseMargin + marginY + scaledHeight);

            // 插入图片
            XSSFPicture picture = drawing.createPicture(anchor, pictureIdx);
            picture.resize();

            log.debug("图片原始尺寸: {}×{}, 缩放后: {}×{} EMU",
                    originalWidth, originalHeight, scaledWidth, scaledHeight);

        } catch (Exception e) {
            log.error("插入比例图片失败: {}", file.getFileUrl(), e);
        }
    }

    /**
     * 简化的插入方法 - 使用固定缩放比例
     */
    public static void insertSimpleFixedImage(XSSFWorkbook workbook, XSSFSheet sheet, int rowNum, int colNum,
                                              TFiles file) {
        if (file == null || !StringUtils.hasText(file.getFileUrl())) {
            return;
        }

        try {
            XSSFDrawing drawing = sheet.createDrawingPatriarch();

            byte[] imageBytes = readImageBytes(file.getFileUrl());
            if (imageBytes == null || imageBytes.length == 0) {
                return;
            }

            int pictureType = getPictureType(file.getFileName());
            int pictureIdx = workbook.addPicture(imageBytes, pictureType);

            XSSFClientAnchor anchor = workbook.getCreationHelper().createClientAnchor();

            // 设置锚点在一个单元格内
            anchor.setCol1(colNum);
            anchor.setCol2(colNum + 1);
            anchor.setRow1(rowNum);
            anchor.setRow2(rowNum + 1);

            // 使用较小的固定尺寸
            // 设置边距，让图片在单元格中间
            int margin = 10000;
            int imageSize = 70000; // 大约1cm的图片

            anchor.setDx1(margin);
            anchor.setDx2(margin + imageSize);
            anchor.setDy1(margin);
            anchor.setDy2(margin + imageSize);

            XSSFPicture picture = drawing.createPicture(anchor, pictureIdx);

            // 使用固定的缩放比例
            picture.resize(0.5); // 缩放50%

        } catch (Exception e) {
            log.error("插入简单固定图片失败: {}", file.getFileUrl(), e);
        }
    }

    /**
     * 读取图片字节数据
     */
    private static byte[] readImageBytes(String fileUrl) {
        InputStream is = null;
        try {
            log.debug("开始读取图片: {}", fileUrl);

            if (fileUrl.startsWith("http://") || fileUrl.startsWith("https://")) {
                is = new URL(fileUrl).openStream();
                log.debug("读取网络图片: {}", fileUrl);
            } else {
                String filePath;
                if (fileUrl.startsWith("/") || fileUrl.contains(":")) {
                    filePath = fileUrl;
                } else {
                    if (staticUploadType != null && "local".equals(staticUploadType)) {
                        filePath = staticUploadPath + File.separator + fileUrl;
                    } else {
                        log.warn("未知的存储类型或文件路径: {}", fileUrl);
                        return null;
                    }
                }

                filePath = filePath.replace("\\", "/");
                if (filePath.contains("..")) {
                    filePath = filePath.replace("..", "");
                }

                log.debug("尝试读取文件路径: {}", filePath);
                File file = new File(filePath);

                if (!file.exists()) {
                    String[] possiblePaths = {
                            filePath,
                            staticUploadPath + File.separator + "upload" + File.separator + fileUrl,
                            staticUploadPath + File.separator + "files" + File.separator + fileUrl,
                            "D:/upload/" + fileUrl,
                            "/opt/upFiles/" + fileUrl
                    };

                    for (String path : possiblePaths) {
                        file = new File(path);
                        if (file.exists()) {
                            filePath = path;
                            break;
                        }
                    }
                }

                if (file.exists() && file.isFile()) {
                    is = new FileInputStream(file);
                    log.debug("成功找到文件: {}", filePath);
                } else {
                    log.warn("图片文件不存在: {}", filePath);
                    return null;
                }
            }

            byte[] bytes = IOUtils.toByteArray(is);
            log.debug("成功读取图片字节数: {} bytes", bytes.length);
            return bytes;

        } catch (Exception e) {
            log.error("读取图片失败: {}", fileUrl, e);
            return null;
        } finally {
            if (is != null) {
                try {
                    is.close();
                } catch (Exception e) {
                    log.error("关闭图片流失败", e);
                }
            }
        }
    }

    /**
     * 获取图片类型
     */
    private static int getPictureType(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return Workbook.PICTURE_TYPE_PNG;
        }

        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "jpg":
            case "jpeg":
                return Workbook.PICTURE_TYPE_JPEG;
            case "png":
                return Workbook.PICTURE_TYPE_PNG;
            case "bmp":
                return Workbook.PICTURE_TYPE_DIB;
            case "gif":
                return Workbook.PICTURE_TYPE_EMF;
            default:
                return Workbook.PICTURE_TYPE_PNG;
        }
    }
}