package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.PurchaseSampleApplicationAction;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.purchase.ApplicationCategory;
import com.motiveschina.erp.domain.purchase.SampleCategory;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplicationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "采购调放样申请")
public class PurchaseSampleApplicationDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建人ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long createBy;

    @Schema(description = "创建人姓名", accessMode = Schema.AccessMode.READ_ONLY)
    private String creator;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "申请单号")
    private OrderNo no;

    @Schema(description = "样品类别")
    private SampleCategory sampleCategory;

    @Schema(description = "申请类别")
    private ApplicationCategory applicationCategory;

    @Schema(description = "采购担当ID")
    private Long purchaseManagerId;

    @Schema(description = "采购担当姓名")
    private String purchaseManager;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @NotNull
    @Schema(description = "客户指定")
    private Boolean customerDesignated;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "申请部门")
    private String department;

    @Schema(description = "业务备注")
    private String bizRemark;

    @Schema(description = "采购担当备注")
    private String purchaseRemark;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "期望交期")
    private LocalDate expectedDeliveryDate;

    @Schema(description = "客户简称")
    private String customerShortName;

    @Schema(description = "状态")
    private PurchaseSampleApplicationStatus status;

    @Schema(description = "申请金额合计")
    private BigDecimal totalAmount;

    @Schema(description = "申请数量合计")
    private BigDecimal totalQuantity;

    @Schema(description = "样料明细列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<PurchaseSampleDetailDto> details;

    @Schema(description = "付款申请ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long paymentRequestId;

    @Schema(description = "付款申请单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String paymentRequestNo;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseSampleApplicationAction action;
}