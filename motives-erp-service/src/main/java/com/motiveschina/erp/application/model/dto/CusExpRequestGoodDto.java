package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "出口报关申请货物明细")
public class CusExpRequestGoodDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "大货出运单ID")
    private Long bulkShipmentId;

    @Schema(description = "序号")
    private Integer elementSeq;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customerVo;

    @Schema(description = "报关公司名称")
    private String customsCompany;

    @Schema(description = "国内货源地")
    private String domesticSource;

    @Schema(description = "仓库编号")
    private String warehouseNo;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factoryVo;

    @Schema(description = "卷号或箱号")
    private String rollOrBoxNo;

    @Schema(description = "报关数量")
    private BigDecimal customsQuantity;

    @Schema(description = "包装方式")
    private String packingMethod;

    @Schema(description = "箱数")
    private Integer boxCount;

    @Schema(description = "净重(KG)")
    private BigDecimal netWeight;

    @Schema(description = "毛重(KG)")
    private BigDecimal grossWeight;

    @Schema(description = "总体积")
    private BigDecimal totalVolume;

    @Schema(description = "计量单位")
    private String unit;

    @Schema(description = "HS编码")
    private String hsCode;

    @Schema(description = "报关产品名称")
    private String customsProductName;

    @Schema(description = "英文产品名称")
    private String englishProductName;

    @Schema(description = "采购方式")
    private String purchaseMethod;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "出口单价")
    private BigDecimal exportUnitPrice;

    @Schema(description = "出口总金额")
    private BigDecimal exportTotalAmount;

    @Schema(description = "出口退税率")
    private BigDecimal exportRebateRate;

    @Schema(description = "英文计量单位")
    private String englishUnit;

    @Schema(description = "出口美元单价")
    private BigDecimal exportUsdUnitPrice;

    @Schema(description = "出口美元金额")
    private BigDecimal exportUsdAmount;

    @Schema(description = "备注")
    private String remark;
}
