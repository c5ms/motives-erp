package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleContractStatus;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleMaterialRemainderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "排产记录")
public class ProductionScheduleDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "生产计划ID")
    private Long planId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "总排产数量")
    private Integer quantity;

    @Schema(description = "生产进度（已生产数量）", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer produced;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "实际裁剪日")
    private LocalDate actualCuttingDate;

    @Schema(description = "齐料日")
    private LocalDate materialReadyDate;

    @Schema(description = "放料日")
    private LocalDate materialReleaseDate;

    @Schema(description = "投产日")
    private LocalDate productionStartDate;

    @Schema(description = "首周日产能")
    private Integer firstWeekCapacity;

    @Schema(description = "次周日产能")
    private Integer secondWeekCapacity;

    @Schema(description = "加工单价")
    private BigDecimal unitPrice;

    @Schema(description = "单价币种")
    private String currency;

    @Schema(description = "总成本")
    private BigDecimal totalAmount;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同编号")
    private String contractNo;

    @Schema(description = "合同状态")
    private ProductionScheduleContractStatus contractStatus;

    @Schema(description = "核料状态")
    private ProductionScheduleMaterialRemainderStatus materialRemainderStatus;

    @Schema(description = "是否完成")
    private Boolean isCompleted;

    @Valid
    @Schema(description = "排产明细列表")
    private List<ProductionScheduleItemDto> items;
}
