package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionPlanVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产日报")
public class ProductionReportDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "日报日期")
    @NotNull(message = "日报日期不能为空")
    private LocalDate reportDate;

    @Schema(description = "生产计划ID")
    @NotNull(message = "生产计划ID不能为空")
    private Long planId;

    @Schema(description = "生产计划信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionPlanVo plan;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderVo salesOrder;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "工厂ID")
    @NotNull(message = "工厂ID不能为空")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "总生产数量")
    private Integer quantity;

    @Schema(description = "总B品（残次品）数量")
    private Integer defectiveQuantity;

    @Valid
    @Schema(description = "日报项目列表")
    private List<ProductionReportItemDto> items;
}