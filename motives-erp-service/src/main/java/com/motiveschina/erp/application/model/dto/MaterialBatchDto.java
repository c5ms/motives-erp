package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.core.model.CustomsProgress;
import com.motiveschina.erp.domain.core.model.InvoiceProgress;
import com.motiveschina.erp.domain.core.model.MaterialReceiveStatus;
import com.motiveschina.erp.domain.core.model.SettlementProgress;
import com.motiveschina.erp.domain.core.model.ShipmentProgress;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "物料批次")
public class MaterialBatchDto {

    @Schema(description = "ID")
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "收料单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long materialReceiptId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "收料单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialReceiptNo;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "收料单批次日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate materialReceiptBatchDate;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "收料单状态", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialReceiptStatus;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "采购单条目ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long purchaseOrderEntryId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "采购单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseOrderVo purchaseOrder;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "物料ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long materialId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "供应商ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long supplierId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "生产物料需求ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long productionMaterialRequestId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "生产物料需求信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionMaterialRequestVo productionMaterialRequest;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "排产ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long productionScheduleId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo productionSchedule;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "收料工厂ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long receiveFactoryId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "收料工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "客户ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long customerId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "款式ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long styleId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "大货订单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bulkOrderId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "VAS清单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long vasBomId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "VAS清单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private VasBomVo vasBom;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "VAS物料行ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long vasBomItemId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "VAS物料行信息", accessMode = Schema.AccessMode.READ_ONLY)
    private VasBomItemVo vasBomItem;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "大货清单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bulkBomId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "大货清单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkBomVo bulkBom;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "大货物料ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bulkMaterialId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "大货物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkMaterialVo bulkMaterial;

    @Schema(description = "预计数量（供应商出厂数量）")
    private BigDecimal expectedQty;

    @Schema(description = "入库数量")
    private BigDecimal receiveQty;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "合同单价", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal contractUnitPrice;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "结算数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal settledQty;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "结算单价", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal settledUnitPrice;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "结算金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal settledAmount;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "开票单价（13位小数）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal invoiceUnitPrice;

    @Schema(description = "备注")
    private String remark;

    

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "结算差异原因", accessMode = Schema.AccessMode.READ_ONLY)
    private String settlementRemark;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "已对应发票金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal invoicedAmount;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "开票进度", accessMode = Schema.AccessMode.READ_ONLY)
    private InvoiceProgress invoiceProgress;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "出运进度", accessMode = Schema.AccessMode.READ_ONLY)
    private ShipmentProgress shipmentProgress;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "报关进度", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomsProgress customsProgress;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "结算进度", accessMode = Schema.AccessMode.READ_ONLY)
    private SettlementProgress settlementProgress;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "入库状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialReceiveStatus receiveStatus;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "附加费用列表", accessMode = Schema.AccessMode.READ_ONLY)
    private java.util.List<PurchaseSettlementFeeDto> fees;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "费用分摊明细列表", accessMode = Schema.AccessMode.READ_ONLY)
    private java.util.List<PurchaseSettlementFeeAllocationDto> allocations;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "附加费用总额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalFeeAmount;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
@Schema(description = "费用分摊金额", accessMode = Schema.AccessMode.READ_ONLY)
     private BigDecimal allocatedFeeAmount;

     @JsonProperty(access = JsonProperty.Access.READ_ONLY)
     @Schema(description = "往来账户ID（公司）", accessMode = Schema.AccessMode.READ_ONLY)
     private Long companyId;

     @JsonProperty(access = JsonProperty.Access.READ_ONLY)
     @Schema(description = "往来账户（公司抬头）", accessMode = Schema.AccessMode.READ_ONLY)
     private CompanyVo company;
}
