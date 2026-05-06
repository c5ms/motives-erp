package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "成衣发票对开明细DTO")
public class GarmentInvoiceCounterpartItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料成本ID")
    private Long materialCostId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "供应商信息")
    private SupplierVo supplier;

    @Schema(description = "收料工厂信息")
    private FactoryVo factory;

    @Schema(description = "往来账户信息")
    private CompanyVo company;

    @Schema(description = "物料颜色")
    private String materialColor;

    @Schema(description = "采购单号")
    private String contractNo;

    @Schema(description = "收料单号")
    private String materialReceiptNo;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "数量")
    private BigDecimal qty;

    @Schema(description = "发票单价")
    private BigDecimal unitPrice;

    @Schema(description = "对开金额")
    private BigDecimal counterpartAmount;

    @Schema(description = "对开单价")
    private BigDecimal counterpartUnitPrice;

    @Schema(description = "发票匹配状态")
    private String invoiceStatus;

    @Schema(description = "已开票金额")
    private BigDecimal invoicedAmount;

    @Schema(description = "发票号列表")
    private List<String> invoiceNos;

    @Schema(description = "备注")
    private String remark;
}