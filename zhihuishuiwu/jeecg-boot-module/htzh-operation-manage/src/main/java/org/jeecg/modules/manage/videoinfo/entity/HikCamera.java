package org.jeecg.modules.manage.videoinfo.entity;

import lombok.Data;
import java.io.Serializable;

/**
 * 海康摄像头实体类（映射接口返回字段）
 */
@Data
public class HikCamera implements Serializable {
    private static final long serialVersionUID = 1L;

    // 摄像头唯一标识
    private String cameraIndexCode;
    // 摄像头名称
    private String cameraName;
    // 摄像头类型（0=枪机，2=快球）
    private Integer cameraType;
    // 摄像头类型名称
    private String cameraTypeName;
    // 通道号
    private String channelNo;
    // 通道类型
    private String channelType;
    // 通道类型名称
    private String channelTypeName;
    // GB编码
    private String gbIndexCode;
    // 安装位置
    private String installLocation;
    // 传输类型
    private Integer transType;
    // 传输类型名称
    private String transTypeName;
    // 所属区域编码
    private String regionIndexCode;
    // 创建时间
    private String createTime;
    // 更新时间
    private String updateTime;
    // 录像存储位置
    private String recordLocation;
    // 录像存储位置名称
    private String recordLocationName;
    // 编码设备编码
    private String encodeDevIndexCode;
    // 能力集
    private String capabilitySet;
    // 能力集名称
    private String capabilitySetName;

    // 其他字段可根据需要补充，如altitude、latitude、longitude等
}
