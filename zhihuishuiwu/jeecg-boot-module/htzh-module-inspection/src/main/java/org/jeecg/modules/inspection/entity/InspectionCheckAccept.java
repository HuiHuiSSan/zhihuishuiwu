package org.jeecg.modules.inspection.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import org.jeecg.common.constant.ProvinceCityArea;
import org.jeecg.common.util.SpringContextUtils;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 维修验收
 * @Author: jeecg-boot
 * @Date:   2025-07-22
 * @Version: V1.0
 */
@Data
@TableName("inspection_check_accept")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="维修验收")
public class InspectionCheckAccept implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
	/**验收编号*/
	@Excel(name = "验收编号", width = 15)
    @Schema(description = "验收编号")
    private java.lang.String checkAcceptCode;
	/**工单编号*/
	@Excel(name = "工单编号", width = 15)
    @Schema(description = "工单编号")
    private java.lang.String workOrderCode;
	/**指派人id*/
//	@Excel(name = "指派人id", width = 15)
    @Schema(description = "指派人id")
    private java.lang.String assignById;
	/**指派人*/
	@Excel(name = "指派人", width = 15)
    @Schema(description = "指派人")
    private java.lang.String assignBy;
	/**指派人部门id*/
//	@Excel(name = "指派人部门id", width = 15)
    @Schema(description = "指派人部门id")
    private java.lang.String assignDeptId;
	/**指派人部门*/
	@Excel(name = "指派人部门", width = 15)
    @Schema(description = "指派人部门")
    private java.lang.String assignDeptName;
	/**指派人联系方式*/
	@Excel(name = "指派人联系方式", width = 15)
    @Schema(description = "指派人联系方式")
    private java.lang.String assignPhone;
	/**指派时间*/
	@Excel(name = "指派时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "指派时间")
    private java.util.Date assignTime;
	/**维修人id*/
//	@Excel(name = "维修人id", width = 15)
    @Schema(description = "维修人id")
    private java.lang.String repairById;
	/**维修人*/
	@Excel(name = "维修人", width = 15)
    @Schema(description = "维修人")
    private java.lang.String repairBy;
	/**维修人电话*/
	@Excel(name = "维修人电话", width = 15)
    @Schema(description = "维修人电话")
    private java.lang.String repairByPhone;
	/**维修人部门id*/
//	@Excel(name = "维修人部门id", width = 15)
    @Schema(description = "维修人部门id")
    private java.lang.String repairDeptId;
	/**维修人部门*/
	@Excel(name = "维修人部门", width = 15)
    @Schema(description = "维修人部门")
    private java.lang.String repairDept;
	/**维修情况*/
	@Excel(name = "维修情况", width = 15)
    @Schema(description = "维修情况")
    private java.lang.String repairSituation;
	/**验收意见*/
	@Excel(name = "验收意见", width = 15)
    @Schema(description = "验收意见")
    private java.lang.String checkAcceptOpinion;
	/**其他意见*/
	@Excel(name = "其他意见", width = 15)
    @Schema(description = "其他意见")
    private java.lang.String otherOpinion;
	/**验收时间*/
	@Excel(name = "验收时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "验收时间")
    private java.util.Date checkAcceptTime;
	/**验收状态(0：待验收 1：验收中 2：验收通过 3：验收未通过)*/
	@Excel(name = "验收状态", width = 15,dicCode = "check_accept_state")
    @Schema(description = "验收状态(0：待验收 1：验收中 2：验收通过 3：验收未通过)")
    private java.lang.String checkAcceptState;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
