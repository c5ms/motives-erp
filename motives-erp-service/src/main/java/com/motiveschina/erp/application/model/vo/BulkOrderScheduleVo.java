package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "订单排产摘要（一订单一排产，挂于 BulkOrder 下展示）")
public class BulkOrderScheduleVo {

    @Schema(description = "排产ID")
    private Long id;

    @Schema(description = "排产工厂ID")
    private Long factoryId;

    @Schema(description = "排产工厂信息")
    private FactoryVo factory;

    @Schema(description = "排产合同状态")
    private ProductionScheduleStatus status;

    @Schema(description = "排产交期")
    private LocalDate deliveryDate;

    @Schema(description = "排产加工单价")
    private BigDecimal unitPrice;

    @Schema(description = "排产单价币种")
    private String currency;

    @Schema(description = "加工合同ID")
    private Long contractId;

    @Schema(description = "加工合同编号")
    private String contractNo;

    @Schema(description = "核料状态")
    private CompleteStatus stockStatus;

    @Schema(description = "排产数量")
    private Integer quantity;

    @Schema(description = "已出运数量")
    private Integer deliveredQty;

    @Schema(description = "生产是否完成")
    private Boolean isCompleted;

    @Schema(description = "走货状态")
    private CompleteStatus deliveryStatus;
}
