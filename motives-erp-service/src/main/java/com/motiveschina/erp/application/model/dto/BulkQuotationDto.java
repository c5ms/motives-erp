package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "大货报价单")
public class BulkQuotationDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "编号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @NotNull(message = "客户不能为空")
    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @NotNull(message = "款式 ID 不能为空")
    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Size(max = 50, message = "季节长度不能超过 50 个字符")
    @Schema(description = "季节")
    private String season;

    @Size(max = 100, message = "品名长度不能超过 100 个字符")
    @Schema(description = "品名")
    private String productName;

    @Size(max = 500, message = "附件长度不能超过500个字符")
    @Schema(description = "附件")
    private String attachment;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "报价轮数")
    private Integer quotationRound;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkQuotationStatus status;

    @Size(max = 100, message = "颜色长度不能超过100个字符")
    @Schema(description = "颜色")
    private String color;

    @NotNull(message = "数量不能为空")
    @Schema(description = "数量")
    private Integer qty;

    @NotNull(message = "单件成本不能为空")
    @Schema(description = "单件成本")
    private BigDecimal unitCost;

    @NotNull(message = "单件报价不能为空")
    @Schema(description = "单件报价")
    private BigDecimal unitPrice;

    @Schema(description = "GP", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal gp;

    @NotBlank(message = "币种不能为空")
    @Size(max = 50, message = "币种长度不能超过50个字符")
    @Schema(description = "币种")
    private String currency;

    @Schema(description = "是否返单")
    private Boolean isReturn;

    @Size(max = 50, message = "价格条款长度不能超过50个字符")
    @Schema(description = "价格条款")
    private String incoterms;

    @Schema(description = "所属系统组织架构编号")
    private String groupCode;

    @Schema(description = "所属系统组织架构名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String groupName;
}