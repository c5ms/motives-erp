package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.domain.core.model.CompleteStatus;
import com.motiveschina.erp.domain.core.model.Region;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "生产计划简单信息")
public class ProductionScheduleVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "生产需求ID")
    private Long requestId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂名称")
    private String factoryName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "总排产数量")
    private Integer scheduleQty;

    @Schema(description = "已出运数量")
    private Integer deliveredQty;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "首周日产能")
    private Integer firstWeekCapacity;

    @Schema(description = "次周日产能")
    private Integer secondWeekCapacity;

    @Schema(description = "实际裁剪日")
    private LocalDate actualCuttingDate;

    @Schema(description = "齐料日")
    private LocalDate materialReadyDate;

    @Schema(description = "放料日")
    private LocalDate materialReleaseDate;

    @Schema(description = "投产日")
    private LocalDate productionStartDate;

    @Schema(description = "加工单价")
    private BigDecimal unitPrice;

    @Schema(description = "单价币种")
    private String currency;

    @Schema(description = "加工费金额")
    private BigDecimal productionAmount;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同编号")
    private String contractNo;

    @Schema(description = "合同状态")
    private CompleteStatus contractStatus;

    @Schema(description = "排产状态")
    private ProductionScheduleStatus status;

    @Schema(description = "生产地域")
    private Region region;

    @Schema(description = "核料状态")
    private CompleteStatus stockStatus;

    @Schema(description = "走货状态")
    private CompleteStatus deliveryStatus;

    @Schema(description = "已生产数量")
    private Integer producedQty;
}
