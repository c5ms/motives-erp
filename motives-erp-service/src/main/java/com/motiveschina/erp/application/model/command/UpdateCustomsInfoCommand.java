package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "更新报关信息命令")
public class UpdateCustomsInfoCommand {

    @Schema(description = "大货出货单报关信息")
    private List<BulkShipmentCustomsInfo> bulkShipments;

    @Schema(description = "物料出货单报关信息")
    private List<MaterialShipmentCustomsInfo> materialShipments;

    @Data
    @Schema(description = "大货出货单报关信息")
    public static class BulkShipmentCustomsInfo {
        @Schema(description = "大货出货单ID", required = true)
        private Long id;

        @Schema(description = "报关项号（报关单对应项号）")
        private Integer itemNo;

        @Schema(description = "加贸手册ID")
        private Long emlHeadId;

        @Schema(description = "手册项号")
        private Integer emlItemNo;
    }

    @Data
    @Schema(description = "物料出货单报关信息")
    public static class MaterialShipmentCustomsInfo {
        @Schema(description = "物料出货单ID", required = true)
        private Long id;

        @Schema(description = "报关项号（报关单对应项号）")
        private Integer itemNo;

        @Schema(description = "加贸手册ID")
        private Long emlHeadId;

        @Schema(description = "手册项号")
        private Integer emlItemNo;

        @Schema(description = "分票标注")
        private String splitLabel;

        @Schema(description = "品牌")
        private String brand;

        @Schema(description = "境内货源地")
        private String inlandOrigin;
    }
}