package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.production.ProductionMode;
import com.motiveschina.erp.domain.production.ProductionOrderStatus;
import com.motiveschina.erp.domain.production.ProductionOrderType;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "加工单")
public class ProductionOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "编号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @Schema(description = "加工厂ID")
    @NotNull
    private Long factoryId;

    @Schema(description = "加工厂信息")
    private FactoryVo factory;

    @Schema(description = "加工模式")
    private ProductionMode productionMode;

    @Schema(description = "加工单类型")
    private ProductionOrderType type;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "加工单价")
    private BigDecimal unitPrice;

    @Schema(description = "总价", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "状态")
    private ProductionOrderStatus status;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "加工项列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<ProductionOrderItemDto> items;
}
