package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.ProductionScheduleAction;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionContractVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.domain.core.model.CompleteStatus;
import com.motiveschina.erp.domain.core.model.Region;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "生产排产")
public class ProductionScheduleDto {

    @Schema(description = "ID")
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleAction action;

    @Schema(description = "大货订单 ID")
    private Long bulkOrderId;

    @Schema(description = "工厂 ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "排产数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer scheduleQty;

    @Schema(description = "排产明细")
    private List<ProductionScheduleItemDto> items;

    @Schema(description = "已生产数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer producedQty;

    @Schema(description = "已出运数量")
    private Integer deliveredQty;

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

    @Schema(description = "加工费金额")
    private BigDecimal productionAmount;

    @Schema(description = "合同信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionContractVo contract;

    @Schema(description = "排产状态")
    private ProductionScheduleStatus status;

    @Schema(description = "生产地域")
    private Region region;

    @Schema(description = "核料状态")
    private CompleteStatus stockStatus;

    @Schema(description = "走货状态", accessMode = Schema.AccessMode.READ_ONLY)
    private CompleteStatus deliveryStatus;

    @Schema(description = "附加费用", accessMode = Schema.AccessMode.READ_ONLY)
    private java.util.List<ProductionContractFeeDto> fees;

    @Schema(description = "附加费用总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal extraAmount;

    @Schema(description = "加贸手册 ID")
    private Long emlHeadId;

    @Schema(description = "加贸手册信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SasNptsEmlHeadVo emlHead;

    @Schema(description = "班组人数")
    private Integer teamSize;

    @Schema(description = "班组产量")
    private Integer teamOutput;

    @Schema(description = "人均产量")
    private Integer perCapitaOutput;
}
