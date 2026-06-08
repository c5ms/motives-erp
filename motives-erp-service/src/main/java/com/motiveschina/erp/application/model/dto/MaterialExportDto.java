package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.shipment.material.MaterialExportType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "物料出运")
public class MaterialExportDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "出口单ID")
    private Long exportOrderId;

    @Schema(description = "订舱单ID，从出货单继承")
    private Long bookingId;

    @Schema(description = "物料出口单ID")
    private Long materialExportOrderId;

    @Schema(description = "物料出口单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialExportOrderNo;

    @Schema(description = "物料出口单状态", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialExportOrderStatus;

    @Schema(description = "采购排产ID")
    private Long purchaseScheduleId;

    @Schema(description = "出运单ID")
    private Long bulkShipmentOrderId;

    @Schema(description = "出运单", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkShipmentOrderVo bulkShipmentOrder;

    @Schema(description = "收料条目ID")
    private Long materialBatchId;

    @Schema(description = "收料条目", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialBatchVo materialBatch;

    @Schema(description = "采购单ID")
    private Long contractId;

    @Schema(description = "采购单", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseOrderVo purchaseOrder;

    @Schema(description = "物料", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "收料工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

    @Schema(description = "大货订单", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单编号")
    private String bulkOrderNo;

    @Schema(description = "所属客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "关联款式", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "出口数量")
    private BigDecimal exportQuantity;

    @Schema(description = "总毛重")
    private BigDecimal totalGrossWeight;

    @Schema(description = "总净重")
    private BigDecimal totalNetWeight;

    @Schema(description = "总体积")
    private BigDecimal totalVolume;

    @Schema(description = "总件数")
    private Integer totalPackages;

    @Schema(description = "包装方式")
    private String packagingMethod;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;



    @Schema(description = "合同单价")
    private BigDecimal contractUnitPrice;

    @Schema(description = "结算单价")
    private BigDecimal settledUnitPrice;

    @Schema(description = "成本率")
    private BigDecimal costRate;

    @Schema(description = "汇率")
    private BigDecimal exchangeRate;

    @Schema(description = "采购币种")
    private String purchaseCurrency;

    @Schema(description = "利润率ID")
    private Long profitRateId;

    @Schema(description = "成本单价 = invoiceUnitPrice || contractUnitPrice")
    private BigDecimal costUnitPrice;

    @Schema(description = "报关单价 = 成本单价 / 成本率")
    private BigDecimal customsUnitPrice;

    @Schema(description = "清关单价 = 成本单价")
    private BigDecimal clearanceUnitPrice;

    @Schema(description = "报关税率(%)")
    private BigDecimal tariffRate;

    @Schema(description = "报关税金 = 清关单价 × 税率 × 数量（按合同币种）")
    private BigDecimal tariffAmount;

    @Schema(description = "是否已到仓")
    private Boolean isStocked;

    @Schema(description = "加贸手册 ID")
    private Long emlHeadId;

    @Schema(description = "加贸手册信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SasNptsEmlHeadVo emlHead;

    @Schema(description = "手册项号")
    private Integer emlItemNo;

    @Schema(description = "分票标注")
    private String splitLabel;

    @Schema(description = "品牌")
    private String brand;

    @Schema(description = "境内货源地")
    private String inlandOrigin;

    @Schema(description = "海关编码")
    private String hsCode;

    @Schema(description = "往来账户（公司抬头/卖方）", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;

    @Schema(description = "项号（报关/发票等排序合并用）")
    private Integer itemNo;

    @Schema(description = "运输成本（原币），运输成本分摊确认后写入")
    private BigDecimal allocatedShippingCost;

    @Schema(description = "运输成本（美元），用于成本核算统一计算")
    private BigDecimal allocatedShippingCostUsd;

    @Schema(description = "是否需要报关")
    private Boolean needCustoms;

    @Schema(description = "供应商自报关，true表示供应商自行报关，该物料不在出口委托中展示")
    private Boolean isSupplierSelfDeclaration;

    @Schema(description = "物料出口类型：GENERAL_TRADE=一般贸易, RE_EXPORT=复出口")
    private MaterialExportType exportType;
}
