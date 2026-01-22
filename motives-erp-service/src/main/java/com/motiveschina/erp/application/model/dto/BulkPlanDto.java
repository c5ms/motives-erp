package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.bulk.bom.BulkPlanMaterialStatus;
import com.motiveschina.erp.domain.bulk.bom.BulkPlanStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单执行计划")
public class BulkPlanDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "跟单计划编号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息")
    private CustomerVo customer;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "名称")
    @NotBlank
    private String name;

    @Schema(description = "订单状态")
    private BulkPlanStatus status;

    @Schema(description = "物料计划状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkPlanMaterialStatus materialPlanStatus;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "尺码组", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkPlanSizeDto> sizes;

    @Schema(description = "颜色组", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkPlanColorDto> colors;

    @Schema(description = "客户订单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkPlanCustomerOrderNoDto> customerOrderNos;

    @Schema(description = "BOM列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkBomDto> boms;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
