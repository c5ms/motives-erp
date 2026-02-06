package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.inventory.InventoryLocationType;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderStatus;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderBizType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "库存调拨单")
public class InventoryTransferOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "调拨单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "业务类型")
    private InventoryTransferOrderBizType type;

    @NotBlank(message = "款号不能为空")
    @Size(max = 100, message = "款号长度不能超过100个字符")
    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "位置类型")
    private InventoryLocationType sourceLocationType;

    @Schema(description = "源工厂ID")
    private Long sourceFactoryId;

    @Schema(description = "源工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo sourceFactory;

    @Schema(description = "目标工厂ID")
    private Long targetFactoryId;

    @Schema(description = "目标工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo targetFactory;

    @Schema(description = "调拨数量（汇总）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal quantity;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private InventoryTransferOrderStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "调拨明细列表")
    private List<InventoryTransferOrderItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;
}
