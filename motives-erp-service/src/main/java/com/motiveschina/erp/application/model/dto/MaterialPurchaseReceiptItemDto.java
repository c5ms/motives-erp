package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "采购收料单条目")
public class MaterialPurchaseReceiptItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "物料采购计划ID")
    private Long purchaseId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "收料工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "收料工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

    @Schema(description = "收料数量")
    private BigDecimal receiveQty;

    @Schema(description = "记账数量（用于与供应商结算）")
    private BigDecimal bookQty;

    @Schema(description = "入账数量（记账数量中已走货并分摊到成本的数量）")
    private BigDecimal postedQty;

    @Schema(description = "合同单价（收料时从采购计划快照）")
    private BigDecimal contractUnitPrice;

    @Schema(description = "成本单价 = (记账数量 × 合同单价) / 入库数量")
    private BigDecimal costPrice;

    @Schema(description = "已退料数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal returnedQty;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "大货物料ID")
    private Long bulkMaterialId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "是否最后一次收料")
    private Boolean isFinal;

    @Schema(description = "物料采购计划信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseScheduleVo purchaseSchedule;

    @Schema(description = "采购订单 ID")
    private Long purchaseOrderId;

    @Schema(description = "采购订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseOrderVo purchaseOrder;
}
