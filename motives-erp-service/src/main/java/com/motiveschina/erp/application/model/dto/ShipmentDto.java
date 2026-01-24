package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "大货出运单")
public class ShipmentDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "出货单编号")
    private No no;

    @Schema(description = "出货日期")
    private LocalDate shipmentDate;

    @NotNull(message = "大货订单ID不能为空")
    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "生产排产ID")
    private Long productionScheduleId;

    @NotNull(message = "加工厂ID不能为空")
    @Schema(description = "加工厂ID")
    private Long factoryId;

    @Schema(description = "加工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "出货数量")
    private Integer quantity;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Size(max = 20, message = "币种长度不能超过20个字符")
    @Schema(description = "币种")
    private String currency;

    @Schema(description = "出货状态")
    @Builder.Default
    private ShipmentStatus status = ShipmentStatus.DRAFT;

    @Size(max = 1000, message = "备注长度不能超过1000个字符")
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
