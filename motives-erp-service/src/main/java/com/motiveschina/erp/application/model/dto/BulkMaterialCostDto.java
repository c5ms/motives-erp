package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "物料成本明细DTO")
public class BulkMaterialCostDto {

    private Long id;

    private Long bulkShipmentCostId;

    private Long bulkShipmentId;

    @Schema(description = "大货出货信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkShipmentVo bulkShipment;

    private BigDecimal consumeQty;

    private BigDecimal ledgerQty;

    private BigDecimal conversionRate;

    private String purchaseUnit;

    private String baseUnit;

    private BigDecimal invoiceUnitPrice;

    private BigDecimal consumeAmount;

    @Schema(description = "去税金额（人民币）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal consumeAmountWithoutTax;

    private BigDecimal consumeAmountUsd;

    private String currency;

    private String materialColor;

    private String materialColorEn;

    private MaterialCategory materialCategory;

    @Schema(description = "采购单号")
    private OrderNo purchaseOrderNo;

    private BigDecimal taxRate;

    private LocalDate shipDate;

    private Long productionScheduleId;

    @Schema(description = "排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo productionSchedule;

    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    private Long materialBatchId;

    private Long materialReceiptId;

    @Schema(description = "收料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialReceiptVo materialReceipt;

    @Schema(description = "采购结算单ID")
    private Long purchaseSettlementId;

    @Schema(description = "采购结算信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseSettlementVo purchaseSettlement;

    private Long purchaseOrderId;

    @Schema(description = "采购单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseOrderVo purchaseOrder;

    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    private Long companyId;

    @Schema(description = "往来账户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;

    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "出运运输成本分摊明细", accessMode = Schema.AccessMode.READ_ONLY)
    private java.util.List<BulkMaterialCostFreightDto> freightCosts;

    @Schema(description = "出运费用汇总（美元）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalFreightCostUsd;
}
