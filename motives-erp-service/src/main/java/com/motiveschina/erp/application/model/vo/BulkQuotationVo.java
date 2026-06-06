package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "大货报价单展示信息")
public class BulkQuotationVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "报价编号")
    private OrderNo no;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "大货款号")
    private String bulkStyleNo;

    @Schema(description = "款名")
    private String styleName;

    @Schema(description = "品名")
    private String productName;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "数量")
    private Integer qty;

    @Schema(description = "单件成本")
    private BigDecimal unitCost;

    @Schema(description = "单件报价")
    private BigDecimal unitPrice;

    @Schema(description = "GP")
    private BigDecimal gp;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "季节")
    private String season;

    @Schema(description = "附件")
    private String attachment;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "报价轮次")
    private Integer quotationRound;

    @Schema(description = "状态")
    private com.motiveschina.erp.domain.bulk.quotation.BulkQuotationStatus status;

    @Schema(description = "是否退货")
    private Boolean isReturn;

    @Schema(description = "价格条款")
    private String incoterms;

}
