package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.production.transfer.ProductionTransferMode;
import com.motiveschina.erp.domain.production.transfer.ProductionTransferStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "调厂申请")
public class ProductionTransferDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "调厂申请单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "原排产 ID")
    private Long fromScheduleId;

    @Schema(description = "原排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo fromSchedule;

    @Schema(description = "新排产 ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long toScheduleId;

    @Schema(description = "新排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo toSchedule;

    @Schema(description = "大货订单 ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "客户 ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式 ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "原工厂 ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long fromFactoryId;

    @Schema(description = "原工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo fromFactory;

    @Schema(description = "目标工厂 ID")
    private Long toFactoryId;

    @Schema(description = "目标工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo toFactory;

    @Schema(description = "调厂模式：全部/部分")
    private ProductionTransferMode transferMode;

    @Schema(description = "调厂原因")
    private String transferReason;

    @Schema(description = "新工厂交期")
    private LocalDate deliveryDate;

    @Schema(description = "新加工单价")
    private BigDecimal unitPrice;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "加工贸易手册 ID")
    private Long emlHeadId;

    @Schema(description = "加工贸易手册信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SasNptsEmlHeadVo emlHead;

    @Schema(description = "额外调厂费用")
    private BigDecimal extraTransferAmount;

    @Schema(description = "申请状态", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionTransferStatus status;
}
