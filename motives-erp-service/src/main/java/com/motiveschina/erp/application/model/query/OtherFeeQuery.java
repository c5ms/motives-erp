package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.otherfee.OtherFeeStatus;
import com.motiveschina.erp.domain.core.model.PayeeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "费用登记查询条件")
public class OtherFeeQuery {

    @Schema(description = "单据编号")
    private String no;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "状态")
    private OtherFeeStatus status;

    @Schema(description = "收款方类型")
    private PayeeType payeeType;

    @Schema(description = "付款方公司ID")
    private Long payerCompanyId;

    @Schema(description = "收款方供应商ID")
    private Long supplierId;

    @Schema(description = "收款方加工厂ID")
    private Long factoryId;

    @Schema(description = "收款方客户ID")
    private Long customerId;

    @Schema(description = "收款方货代ID")
    private Long forwarderId;

    @Schema(description = "收款方第三方公司ID")
    private Long thirdPartyCompanyId;

    @Schema(description = "业务人员ID")
    private Long userId;

    @Schema(description = "部门ID")
    private Long deptId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "归属客户ID")
    private Long ownedCustomerId;
}

