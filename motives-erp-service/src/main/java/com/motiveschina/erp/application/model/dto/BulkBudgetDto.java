package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetStatus;
import com.motiveschina.erp.domain.bulk.bom.BulkPlanBudgetStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "大货预算")
public class BulkBudgetDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "预算编号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息")
    private CustomerVo customer;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "订单状态")
    private BulkBudgetStatus status;

    @Schema(description = "预算状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkPlanBudgetStatus budgetStatus;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "面料费")
    private BigDecimal fabricFee;

    @Schema(description = "辅料费")
    private BigDecimal accessoryFee;

    @Schema(description = "汇率")
    private BigDecimal exchangeRate;

    @Schema(description = "税率")
    private BigDecimal taxRate;

    @Schema(description = "物料清单")
    private List<BulkBudgetMaterialDto> materials;

    @Schema(description = "预算明细")
    private List<BulkBudgetItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}

