package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;

import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleStatus;
import com.motiveschina.erp.domain.core.model.PurchasePurpose;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 物料采购进度 DTO。
 */
@Data
@Schema(description = "物料采购计划")
public class PurchaseScheduleDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求 ID")
    private Long requestId;

    @Schema(description = "大货订单 ID")
    private Long bulkOrderId;

    @Schema(description = "供应商 ID")
    private Long supplierId;

    @Schema(description = "物料 ID")
    private Long materialId;

    @Schema(description = "物料价格 ID")
    private Long materialPriceId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "物料价格信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPriceVo materialPrice;

    @Schema(description = "物料类别", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialCategory materialCategory;

    @Schema(description = "是否客户指定", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isCustomerSpecified;

    @Schema(description = "大货订单", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "物料采购申请单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseRequestVo purchaseRequest;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "生产工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "采购数量")
    private BigDecimal purchaseQuantity;

    @Schema(description = "有效数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal effectiveQty;

    @Schema(description = "已出运数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal shippedQty;

    @Schema(description = "采购单价")
    private BigDecimal unitPrice;

    @Schema(description = "采购币种", accessMode = Schema.AccessMode.READ_ONLY)
    private String currency;

    @Schema(description = "采购金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal purchaseAmount;

    @Schema(description = "采购目的")
    private PurchasePurpose purpose;

    @Schema(description = "合同信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseOrderVo contract;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseScheduleStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal contractTotalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "采购岗位ID")
    private Long purchasePositionId;

    @Schema(description = "采购岗位信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchasePositionDto purchasePosition;
}
