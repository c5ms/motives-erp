package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.material.testing.MaterialTestCategory;
import com.motiveschina.erp.domain.material.testing.MaterialTestNature;
import com.motiveschina.erp.domain.material.testing.MaterialTestRequestStatus;
import com.motiveschina.erp.domain.material.testing.MaterialTestType;
import com.motiveschina.erp.domain.shared.model.FeeBearer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料测试申请查询条件")
public class MaterialTestRequestQuery {

    @Schema(description = "测试种类")
    private MaterialTestType testType;

    @Schema(description = "测试类别")
    private MaterialTestCategory testCategory;

    @Schema(description = "测试性质")
    private MaterialTestNature testNature;

    @Schema(description = "费用承担方")
    private FeeBearer feeBearer;

    @Schema(description = "测试机构ID")
    private Long testOrgId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "状态")
    private MaterialTestRequestStatus status;

    @Schema(description = "是否加急")
    private Boolean isUrgent;

    @Schema(description = "是否已结算")
    private Boolean isSettled;

    @Schema(description = "单据号")
    private String no;
}