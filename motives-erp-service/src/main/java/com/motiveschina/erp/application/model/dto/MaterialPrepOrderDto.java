package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.material.prepare.MaterialPrepOrderPurpose;
import com.motiveschina.erp.domain.material.prepare.MaterialPrepOrderStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
@Schema(description = "备料单")
public class MaterialPrepOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "备料单号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @NotNull(message = "客户不能为空")
    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @NotBlank(message = "款号不能为空")
    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "款季")
    private String season;

    @NotNull(message = "物料类型不能为空")
    @Schema(description = "物料类型")
    private MaterialCategory category;

    @NotNull(message = "备料原因不能为空")
    @Schema(description = "备料原因")
    private MaterialPrepOrderPurpose purpose;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPrepOrderStatus status;

    @Schema(description = "备注")
    private String remark;

    @Valid
    @Schema(description = "明细列表")
    private List<MaterialPrepOrderItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}


