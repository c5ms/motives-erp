package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.MaterialTestRequestAction;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.ThirdCompanyVo;
import com.motiveschina.erp.domain.material.testing.MaterialTestCategory;
import com.motiveschina.erp.domain.material.testing.MaterialTestNature;
import com.motiveschina.erp.domain.material.testing.MaterialTestRequestStatus;
import com.motiveschina.erp.domain.material.testing.MaterialTestType;
import com.motiveschina.erp.domain.shared.model.FeeBearer;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "物料测试申请")
public class MaterialTestRequestDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialTestRequestAction action;

    @Schema(description = "单据号")
    private OrderNo no;

    @Schema(description = "测试种类")
    private MaterialTestType testType;

    @Schema(description = "测试类别")
    private MaterialTestCategory testCategory;

    @Schema(description = "测试性质")
    private MaterialTestNature testNature;

    @Schema(description = "测试项")
    private String testItem;

    @Schema(description = "是否加急")
    private Boolean isUrgent;

    @Schema(description = "费用承担方")
    private FeeBearer feeBearer;

    @Schema(description = "测试机构ID")
    private Long testOrgId;

    @Schema(description = "测试机构信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ThirdCompanyVo testOrg;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "报告号")
    private String reportNo;

    @Schema(description = "报告日期")
    private LocalDate reportDate;

    @Schema(description = "结算金额")
    private BigDecimal settlementAmount;

    @Schema(description = "是否已结算")
    private Boolean isSettled;

    @Schema(description = "状态")
    private MaterialTestRequestStatus status;

    @Schema(description = "备注")
    private String remark;
}