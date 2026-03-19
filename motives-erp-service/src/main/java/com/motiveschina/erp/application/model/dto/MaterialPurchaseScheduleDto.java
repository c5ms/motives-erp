package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "物料采购计划")
public class MaterialPurchaseScheduleDto {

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

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "物料类别", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialCategory materialCategory;

    @Schema(description = "是否客户指定", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isCustomerSpecified;

    @Schema(description = "大货订单", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "物料采购单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseOrderVo purchaseOrder;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "采购数量")
    private BigDecimal purchaseQuantity;

    @Schema(description = "有效数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal effectiveQty;

    @Schema(description = "收料数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal receivedQty;

    @Schema(description = "退料数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal returnedQty;

    @Schema(description = "已记账数量（根据收料单汇总，用于与供应商结算）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal bookedQty;

    @Schema(description = "收料完成", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isReceived;

    @Schema(description = "已出运数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal shippedQty;

    @Schema(description = "采购单价")
    private BigDecimal unitPrice;

    @Schema(description = "采购币种", accessMode = Schema.AccessMode.READ_ONLY)
    private String currency;

    @Schema(description = "采购金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal purchaseAmount;

    @Schema(description = "附加费用", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal extraAmount;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "采购目的")
    private MaterialRequestPurpose purpose;

    @Schema(description = "合同信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseContractVo contract;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseScheduleStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "收料工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "收料工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal contractTotalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "附加费用列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPurchaseFeeDto> purchaseFees;

}
