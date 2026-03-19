package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.financial.BillFeePayeeType;
import com.motiveschina.erp.domain.financial.BillFeePayerType;
import com.motiveschina.erp.domain.financial.BillFeeStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "费用登记单")
public class BillFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "单据编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "单据日期")
    @NotNull(message = "单据日期不能为空")
    private String billDate;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "费用金额")
    @NotNull(message = "费用金额不能为空")
    private BigDecimal amount;

    @Schema(description = "币种")
    @NotNull(message = "币种不能为空")
    private String currency;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String bulkOrderNo;

    @Schema(description = "大货订单客户", accessMode = Schema.AccessMode.READ_ONLY)
    private String bulkOrderCustomerName;

    @Schema(description = "用户ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long userId;

    @Schema(description = "用户部门", accessMode = Schema.AccessMode.READ_ONLY)
    private Long deptId;

    @Schema(description = "付款方类型", accessMode = Schema.AccessMode.READ_ONLY)
    private BillFeePayerType payerType;

    @Schema(description = "公司抬头ID")
    private Long companyId;

    @Schema(description = "公司抬头名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String companyName;

    @Schema(description = "收款方类型", accessMode = Schema.AccessMode.READ_ONLY)
    private BillFeePayeeType payeeType;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String supplierName;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BillFeeStatus status;

    @Schema(description = "业务人员名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String userName;

    @Schema(description = "部门名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String deptName;
}

