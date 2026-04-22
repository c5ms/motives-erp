package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "采购合同条目")
public class MaterialPurchaseContractEntryDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "采购合同 ID")
    private Long purchaseContractId;

    @Schema(description = "物料 ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商 ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    // ==================== 数量字段 ====================

    @Schema(description = "采购数量")
    private BigDecimal purchaseQty = BigDecimal.ZERO;

    @Schema(description = "基本单位采购数量")
    private BigDecimal effectivePurchaseQty = BigDecimal.ZERO;

    @Schema(description = "已结算数量")
    private BigDecimal settledQty = BigDecimal.ZERO;

    // ==================== 金额字段 ====================

    @Schema(description = "合同单价")
    private BigDecimal contractUnitPrice;

    @Schema(description = "采购金额")
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    // ==================== 其他字段 ====================

    @Schema(description = "到料日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate deliveryDate;

    @Schema(description = "收料完成")
    private Boolean isCompleted;

}