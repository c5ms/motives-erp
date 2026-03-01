package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "生产日报")
public class ProductionReportDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "日报日期")
    @NotNull(message = "日报日期不能为空")
    private LocalDate reportDate;

    @Schema(description = "生产需求 ID")
    @NotNull(message = "生产需求 ID 不能为空")
    private Long planId;

    @Schema(description = "生产需求信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionRequestVo plan;

    @Schema(description = "排产 ID")
    private Long scheduleId;

    @Schema(description = "排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo schedule;

    @Schema(description = "大货订单 ID")
    private Long bulkOrderId;

    @Schema(description = "订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "合同 ID")
    private Long contractId;

    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "工厂 ID")
    @NotNull(message = "工厂 ID 不能为空")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "放料日期")
    private LocalDate materialReleaseDate;

    @Schema(description = "投产日期")
    private LocalDate productionStartDate;

    @Schema(description = "生产班组")
    private String productionTeam;

    @Schema(description = "在册人数")
    private Integer registeredCount;

    @Schema(description = "出勤人数")
    private Integer attendanceCount;

    @Schema(description = "裁剪数量")
    private Integer cuttingQuantity;

    @Schema(description = "上线数量")
    private Integer onlineQuantity;

    @Schema(description = "下线数量")
    private Integer offlineQuantity;

    @Schema(description = "整熨数量")
    private Integer ironingQuantity;

    @Schema(description = "包装数量")
    private Integer packagingQuantity;
}
