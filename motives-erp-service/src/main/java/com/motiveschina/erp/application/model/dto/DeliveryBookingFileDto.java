package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "订舱单据统一 DTO（发票/箱单/合同/报关单）")
public class DeliveryBookingFileDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "订舱ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long deliveryBookingId;

    @Schema(description = "文件ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long fileId;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "货物类型（MATERIAL=物料/BULK=大货）", accessMode = Schema.AccessMode.READ_ONLY)
    private DeliveryGoodType goodType;

    @Schema(description = "分组用发票号", accessMode = Schema.AccessMode.READ_ONLY)
    private String groupInvoiceNo;

    @Schema(description = "分票标注", accessMode = Schema.AccessMode.READ_ONLY)
    private String groupSplitLabel;

    @Schema(description = "分组用手册ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long groupEmlHeadId;

    @Schema(description = "加贸手册号", accessMode = Schema.AccessMode.READ_ONLY)
    private String groupEmlNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "发票号")
    private String invoiceNo;

}

