package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.shipment.TransportType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "出运委托明细")
public class ShipmentOrderItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "出运委托ID")
    private Long shipmentOrderId;

    @Schema(description = "大货出运单ID")
    private Long bulkShipmentId;

    @Schema(description = "大货出运单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String bulkShipmentNo;

    @Schema(description = "发票号（来自大货出运单）", accessMode = Schema.AccessMode.READ_ONLY)
    private String invoiceNo;

    @Schema(description = "品名（来自大货出运单）", accessMode = Schema.AccessMode.READ_ONLY)
    private List<String> productNames;

    @Schema(description = "款号（来自大货出运单）", accessMode = Schema.AccessMode.READ_ONLY)
    private List<String> styleNos;

    @Schema(description = "实际走货船期（来自大货出运单）", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate actualShipDate;

    @Schema(description = "运输方式（来自大货出运单）", accessMode = Schema.AccessMode.READ_ONLY)
    private TransportType transportType;

    @Schema(description = "价格条款（来自大货出运单）", accessMode = Schema.AccessMode.READ_ONLY)
    private String incoterms;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "毛重")
    private BigDecimal grossWeight;

    @Schema(description = "净重")
    private BigDecimal netWeight;

    @Schema(description = "箱数")
    private Integer boxes;

    @Schema(description = "长")
    private BigDecimal length;

    @Schema(description = "宽")
    private BigDecimal width;

    @Schema(description = "高")
    private BigDecimal height;

    @Schema(description = "体积")
    private BigDecimal volume;

    @Schema(description = "备注")
    private String remark;
}
