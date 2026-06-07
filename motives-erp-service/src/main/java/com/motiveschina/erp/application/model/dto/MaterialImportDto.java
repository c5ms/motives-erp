package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "物料进口明细")
public class MaterialImportDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "进口单ID")
    private Long importOrderId;

    @Schema(description = "进口单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String importOrderNo;

    @Schema(description = "采购排产ID")
    private Long purchaseScheduleId;

    @Schema(description = "采购订单ID")
    private Long purchaseOrderId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo materialVo;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplierVo;

    @Schema(description = "收货工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "收货工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactoryVo;

    @Schema(description = "公司主体ID")
    private Long companyId;

    @Schema(description = "公司主体", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo companyVo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customerVo;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "进口数量")
    private BigDecimal importQty;

    @Schema(description = "包装方式")
    private String packagingMethod;

    @Schema(description = "采购币种")
    private String purchaseCurrency;

    @Schema(description = "合同单价（原币）")
    private BigDecimal contractUnitPrice;

    @Schema(description = "报关单价（美元）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal customsUnitPrice;

    @Schema(description = "总金额（原币）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税率")
    private BigDecimal tariffRate;

    @Schema(description = "税金（美元）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal tariffAmount;

    @Schema(description = "已分配保税数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal assignedQty;

    @Schema(description = "剩余可分配数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal remainingQty;

    @Schema(description = "是否入库", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isStocked;

    @Schema(description = "已复出口数量（= SUM 关联的 MaterialShipment.exportQuantity）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal reExportedQty;

    @Schema(description = "可复出口数量（= importQty - reExportedQty）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal availableReExportQty;

    @Schema(description = "是否已入利润账", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isProfitLedgered;

    @Schema(description = "保税物料列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialBondedDto> materialBondeds;
}