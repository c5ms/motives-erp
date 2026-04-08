package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "报关商品DTO")
public class CusDeclareGoodDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "商品项号")
    private Integer gdsNo;

    @Schema(description = "商品编号")
    private String gdsHsCode;

    @Schema(description = "商品名称")
    private String gdsName;

    @Schema(description = "规格型号描述")
    private String gdsModelDesc;

    @Schema(description = "申报数量")
    private BigDecimal declQty;

    @Schema(description = "申报计量单位")
    private String declUnit;

    @Schema(description = "申报币制")
    private String declCurr;

    @Schema(description = "申报单价")
    private BigDecimal declPrice;

    @Schema(description = "申报总价")
    private BigDecimal declPriceTotal;

    @Schema(description = "原产国")
    private String originCountry;

    @Schema(description = "HS编码")
    private String hsCode;

    @Schema(description = "报关品名")
    private String declarationName;

    @Schema(description = "申报要素")
    private String declarationElement;

    @Schema(description = "成份/原料/组份")
    private String stuff;

    @Schema(description = "货物规格")
    private String goodsSpec;

    @Schema(description = "货物型号")
    private String goodsModel;

    @Schema(description = "货物品牌")
    private String goodsBrand;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "境内货源地")
    private String domesticSource;

    @Schema(description = "类型（BULK/MATERIAL）")
    private String type;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式编号")
    private String styleNo;

    @Schema(description = "款式名称")
    private String styleName;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料名称")
    private String materialName;
}
