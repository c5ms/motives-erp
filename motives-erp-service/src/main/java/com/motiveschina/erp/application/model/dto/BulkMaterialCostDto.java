package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "物料成本明细DTO")
public class BulkMaterialCostDto {

    private Long id;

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

    private OrderNo contractNo;

    private BigDecimal taxRate;

    private LocalDate shipDate;

    private Long shipmentId;

    @Schema(description = "出货信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ShipmentVo shipment;

    private Long productionScheduleId;

    @Schema(description = "排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo productionSchedule;

    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    private Long receiptItemId;

    private Long receiptId;

    @Schema(description = "收料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseReceiptVo receipt;

    private Long settlementId;

    @Schema(description = "结算信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseSettlementVo settlement;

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

    private Long orderId;

    @Schema(description = "订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo order;

    @Schema(description = "出运费用分摊明细", accessMode = Schema.AccessMode.READ_ONLY)
    private java.util.List<BulkMaterialCostFreightDto> freightCosts;

    @Schema(description = "出运费用汇总（美元）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalFreightCostUsd;
}
