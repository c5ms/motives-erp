package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "采购合同项")
public class MaterialPurchaseContractItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "采购合同ID")
    private Long purchaseContractId;

    @Schema(description = "物料采购计划ID")
    private Long scheduleId;

    @Schema(description = "物料采购计划信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseVo materialPurchase;

    @Schema(description = "收料工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiver;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "物料采购单ID")
    private Long purchaseOrderId;

    @Schema(description = "物料采购单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseOrderVo preparation;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "采购金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal purchaseAmount;

    @Schema(description = "附加费用金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal extraAmount;

    @Schema(description = "附加费用", accessMode = Schema.AccessMode.READ_ONLY)
    private List<PurchaseContractItemFeeDto> fees;
}

