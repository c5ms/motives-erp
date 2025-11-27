package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.order.SalesOrderExecutionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "订单执行计划")
public class SalesOrderExecutionDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "订单状态")
    private SalesOrderExecutionStatus status;

    @Schema(description = "备注")
    private LocalDate remark;

    @Schema(description = "尺码组")
    private List<String> sizes;

    @Schema(description = "颜色组")
    private List<String> colors;
}

