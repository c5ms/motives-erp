package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.core.model.GoodType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "物料装箱明细")
public class MaterialPackingDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "出货单ID")
    private Long shipmentOrderId;

    @Schema(description = "出货单编号")
    private String shipmentOrderNo;

    @Schema(description = "订舱单ID")
    private Long shipmentBookingId;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "包装单位")
    private String packingUnit;

    @Schema(description = "预计数量")
    private Integer estimatedQty;

    @Schema(description = "预计重量")
    private BigDecimal estimatedWeight;

    @Schema(description = "预计体积")
    private BigDecimal estimatedVolume;

    @Schema(description = "实际数量")
    private Integer actualQty;

    @Schema(description = "实际重量")
    private BigDecimal actualWeight;

    @Schema(description = "实际体积")
    private BigDecimal actualVolume;

    @Schema(description = "是否已到仓")
    private Boolean isStocked;

    @Schema(description = "负责人")
    private String responsiblePerson;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商")
    private SupplierVo supplierVo;

    @Schema(description = "预计最早到货时间")
    private LocalDate estimatedArrivalDate;

    @Schema(description = "仓库费用是否司机现场结算")
    private Boolean isWarehouseFeeOnSite;

    @Schema(description = "最晚入货时间")
    private LocalDate latestDeliveryDate;

    @Schema(description = "进仓编号")
    private String warehouseNo;
}
