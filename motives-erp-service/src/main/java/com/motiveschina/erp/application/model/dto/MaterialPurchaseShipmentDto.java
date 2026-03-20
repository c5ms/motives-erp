package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseScheduleVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "物料出运")
public class MaterialPurchaseShipmentDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "出运委托ID")
    private Long deliveryRequestId;

    @Schema(description = "采购计划ID")
    private Long purchaseScheduleId;

    @Schema(description = "采购计划", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseScheduleVo purchaseSchedule;

    @Schema(description = "采购合同ID")
    private Long contractId;

    @Schema(description = "采购合同", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseContractVo contract;

    @Schema(description = "物料", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "大货订单", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "所属客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "关联款式", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "海关编码")
    private String hsCode;

    @Schema(description = "送仓编号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo warehouseNo;

    @Schema(description = "出运数量")
    private BigDecimal shipQuantity;

    @Schema(description = "总毛重")
    private BigDecimal totalGrossWeight;

    @Schema(description = "总净重")
    private BigDecimal totalNetWeight;

    @Schema(description = "总体积")
    private BigDecimal totalVolume;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "是否已到仓")
    private Boolean isStocked;

    @Schema(description = "供应商自报关")
    private Boolean supplierCustoms;

    @Schema(description = "加贸手册 ID")
    private Long emlHeadId;

    @Schema(description = "加贸手册信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SasNptsEmlHeadVo emlHead;

    @Schema(description = "手册项号")
    private Integer emlItemNo;

    @Schema(description = "分票标注")
    private String splitLabel;

    @Schema(description = "价格条款（取自采购合同）")
    private String incoterms;

    @Schema(description = "品牌")
    private String brand;

    @Schema(description = "境内货源地")
    private String inlandOrigin;

    @Schema(description = "往来账户（公司抬头/卖方）", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;

    @Schema(description = "项号（报关/发票等排序合并用）")
    private Integer itemNo;
}
