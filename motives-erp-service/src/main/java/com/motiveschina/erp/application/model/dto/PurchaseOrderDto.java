package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.purchase.PurchaseOrderItemType;
import com.motiveschina.erp.domain.purchase.PurchaseOrderStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "采购单")
public class PurchaseOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "采购单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @NotNull(message = "物料类型不能为空")
    @Schema(description = "物料类型")
    private MaterialCategory materialCategory;

    @NotNull(message = "采购类型不能为空")
    @Schema(description = "采购类型")
    private PurchaseOrderItemType type;

    @Schema(description = "状态")
    private PurchaseOrderStatus status;

    @Schema(description = "部门ID")
    private Long departmentId;

    @NotNull(message = "客户不能为空")
    @Schema(description = "客户ID", accessMode = Schema.AccessMode.WRITE_ONLY)
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @jakarta.validation.constraints.NotBlank(message = "款号不能为空")
    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "采购单项")
    private List<PurchaseOrderItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
