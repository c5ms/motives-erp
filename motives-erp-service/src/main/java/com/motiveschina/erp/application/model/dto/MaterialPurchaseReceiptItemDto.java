package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptInvoiceStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    @Schema(description = "收料单ID")
    private Long receiptId;

    @Schema(description = "收料单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String receiptNo;

    @Schema(description = "收料单批次日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate receiptBatchDate;

    @Schema(description = "收料单状态", accessMode = Schema.AccessMode.READ_ONLY)
    private String receiptStatus;

    @Schema(description = "合同行号")
    private Long contractEntryId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "生产物料需求ID")
    private Long productionMaterialRequestId;

    @Schema(description = "生产物料需求信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionMaterialRequestVo productionMaterialRequest;

    @Schema(description = "排产ID")
    private Long productionScheduleId;

    @Schema(description = "排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo productionSchedule;

    @Schema(description = "收料工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "收料工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "VAS清单ID")
    private Long vasBomId;

    @Schema(description = "VAS清单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private VasBomVo vasBom;

    @Schema(description = "VAS物料行ID")
    private Long vasBomItemId;

    @Schema(description = "VAS物料行信息", accessMode = Schema.AccessMode.READ_ONLY)
    private VasBomItemVo vasBomItem;

    @Schema(description = "大货清单ID")
    private Long bulkBomId;

    @Schema(description = "大货清单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkBomVo bulkBom;

    @Schema(description = "大货物料ID")
    private Long bulkMaterialId;

    @Schema(description = "大货物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkMaterialVo bulkMaterial;

    @Schema(description = "预计数量（供应商出厂数量）")
    private BigDecimal expectedQty;

    @Schema(description = "入库数量")
    private BigDecimal receiveQty;

    @Schema(description = "发料数量")
    private BigDecimal dispatchQty;

    @Schema(description = "合同单价")
    private BigDecimal contractUnitPrice;

    @Schema(description = "结算数量")
    private BigDecimal settledQty;

    @Schema(description = "结算单价")
    private BigDecimal settledUnitPrice;

    @Schema(description = "结算金额")
    private BigDecimal settledAmount;

    @Schema(description = "开票单价（13位小数）")
    private BigDecimal invoiceUnitPrice;

    @Schema(description = "是否已出运")
    private Boolean isShipped;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "结算差异原因")
    private String settlementRemark;

    @Schema(description = "已对应发票金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal invoicedAmount;

    @Schema(description = "开票状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseReceiptInvoiceStatus invoiceStatus;

    @Schema(description = "附加费用列表", accessMode = Schema.AccessMode.READ_ONLY)
    private java.util.List<MaterialPurchaseSettlementFeeDto> fees;

    @Schema(description = "附加费用总额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalFeeAmount;

    @Schema(description = "往来账户（公司抬头）", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;
}
