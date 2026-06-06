package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.application.actions.PurchaseOrderAction;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderStatus;
import com.motiveschina.erp.domain.core.model.PurchasePurpose;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "采购单")
public class PurchaseOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY,value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseOrderAction action;

    @Schema(description = "采购单号")
    private OrderNo no;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "合同文件ID")
    private Long contractFileId;

    @Schema(description = "合同文件信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SysFileVo contractFile;

    @Schema(description = "状态")
    private PurchaseOrderStatus status;

    @Schema(description = "公司抬头ID")
    private Long companyId;

    @Schema(description = "公司抬头信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;

    @Schema(description = "合同条款ID")
    private Long clauseId;

    @Schema(description = "合同条款信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ClauseVo clause;

    @Schema(description = "合同条款内容")
    private String clauseContent;

    @Schema(description = "签约地点")
    private String signingPlace;

    @Schema(description = "签订日期")
    private LocalDate signingDate;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "税率")
    private BigDecimal taxRate;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "物料类别")
    private MaterialCategory materialCategory;

    @Schema(description = "是否客户指定")
    private Boolean isCustomerSpecified;

    @Schema(description = "采购目的")
    private PurchasePurpose purpose;

    @Schema(description = "合同账期")
    private String paymentTerm;

    @Schema(description = "价格条款")
    private String incoterms;

    @Schema(description = "对色光源")
    private String lightSource;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "附加费用金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal extraAmount;

    @Schema(description = "收料单ID")
    private Long receiptId;

    @Schema(description = "是否需要预付定金")
    private Boolean requiresAdvancePayment;

    @Schema(description = "预付比例")
    private BigDecimal advancePaymentRatio;

    @Schema(description = "预付定金金额")
    private BigDecimal advancePaymentAmount;

    @Schema(description = "已付预付金额")
    private BigDecimal paidAdvanceAmount;

    @Schema(description = "剩余预付金额")
    private BigDecimal remainingAdvanceAmount;

    // 一对多关系，如果是 NULL，表示是列表查询，不输出
    @Valid
    @Schema(description = "采购单条目列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<PurchaseOrderEntryDto> entries;


}

