package org.jeecg.modules.manage.bigScreen.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 管网资产及部件统计结果
 * @Author: jeecg-boot
 * @Date: 2025-01-27
 * @Version: V1.0
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "管网资产及部件统计结果")
public class PipeNetworkAssetStatistics implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 统计列表 */
    @Schema(description = "统计列表")
    private List<AssetStatistics> statisticsList;

    /**
     * 资产统计项
     */
    @Data
    @Accessors(chain = true)
    @EqualsAndHashCode(callSuper = false)
    @Schema(description = "资产统计项")
    public static class AssetStatistics implements Serializable {
        private static final long serialVersionUID = 1L;

        /** 资产名称 */
        @Schema(description = "资产名称")
        private String assetName;

        /** 资产数量 */
        @Schema(description = "资产数量")
        private BigDecimal assetCount;

        /** 单位 */
        @Schema(description = "单位")
        private String unit;
    }
}
