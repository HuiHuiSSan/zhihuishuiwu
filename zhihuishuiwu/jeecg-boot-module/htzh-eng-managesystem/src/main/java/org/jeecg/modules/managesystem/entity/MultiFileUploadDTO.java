package org.jeecg.modules.managesystem.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.List;
@Data
public class MultiFileUploadDTO {

    // 文件分类类型 (对应图中的 "type": "jdgl")
    private String type;

    // 逗号分隔的文件路径 (对应图中的 filesList)
    private String filesList;

    // 文件对象数组 (对应图中的 tFilesList)
    private List<FileItem> tFilesList;

    @Data
    public static class FileItem {
        // 文件ID (对应图中的 "id": "1952924107212275714")
        private String id;

        // 原始文件名 (不带扩展名，如 "66be53114fcee6807e279f016bf5159_1754618973121")
        private String fileName;

        // 文件扩展名 (如 "png", "docx")
        private String fileExtension;

        // 文件存储路径 (如 "temp/0_1754618983480.docx")
        private String fileUrl;

        /**文件类型 0附件 1图片*/
        private java.lang.String fileType;
        /**附件名称*/
        private java.lang.String originFileFame;
        /**创建人*/
        private java.lang.String createBy;
        /**创建时间*/
        private java.time.LocalDateTime createTime;
        /**更新人*/
        private java.lang.String updateBy;
        /**更新时间*/
        @Schema(description = "更新时间")
        private java.time.LocalDateTime updateTime;
        /**删除状态 0 未删除 1 已删除*/
        @TableLogic
        private java.lang.String delFlag;
        /**备注*/
        private java.lang.String remark;
    }
}
