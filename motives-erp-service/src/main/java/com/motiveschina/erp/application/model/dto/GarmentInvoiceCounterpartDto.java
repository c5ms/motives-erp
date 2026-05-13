package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "成衣发票对开记录DTO")
public class GarmentInvoiceCounterpartDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "单号")
    private String no;

    @Schema(description = "出货单ID")
    private Long shipmentId;

    @Schema(description = "出货单号")
    private String shipmentNo;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "出货日期")
    private LocalDate shipDate;

    @Schema(description = "出货数量")
    private Integer shipQuantity;

    @Schema(description = "结算数量")
    private Integer settledQty;

    @Schema(description = "加工费单价")
    private BigDecimal settledUnitPrice;

    @Schema(description = "扣补款")
    private BigDecimal totalFeeAmount;

    @Schema(description = "费用分摊")
    private BigDecimal allocatedFeeAmount;

    @Schema(description = "结算金额")
    private BigDecimal settledAmount;

    @Schema(description = "发票单价")
    private BigDecimal invoiceUnitPrice;

    @Schema(description = "往来账户")
    private CompanyVo company;

    @Schema(description = "出货工厂")
    private FactoryVo outboundFactory;

    @Schema(description = "客户")
    private CustomerVo customer;

    @Schema(description = "款式")
    private StyleVo style;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "物料总金额")
    private BigDecimal materialTotalAmount;

    @Schema(description = "加工费金额")
    private BigDecimal processingAmount;

    @Schema(description = "对开金额")
    private BigDecimal counterpartAmount;

    @Schema(description = "差额（对开金额 - 物料总金额 - 加工费）")
    private BigDecimal differenceAmount;

    @Schema(description = "对开日期")
    private LocalDate counterpartDate;

    @Schema(description = "操作人")
    private String operator;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "明细列表")
    private List<GarmentInvoiceCounterpartItemDto> items;

    @Schema(description = "可编辑")
    private Boolean canEdit;

    @Schema(description = "可提交")
    private Boolean canSubmit;

    @Schema(description = "可撤销")
    private Boolean canRevoke;

    @Schema(description = "可删除")
    private Boolean canDelete;

    @Schema(description = "发票匹配状态汇总（ALL_INVOICED/PARTIAL_INVOICED/NONE_INVOICED）")
    private String totalInvoiceStatus;

    @Schema(description = "已开票物料数")
    private Integer invoicedItemCount;

    @Schema(description = "未开票物料数")
    private Integer uninvoicedItemCount;
}