package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.ProductionContractStatus;
import com.motiveschina.erp.domain.production.ProductionOrderStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "加工单查询条件")
public class ProductionOrderQuery {

    @Schema(description = "加工厂ID")
    private Long factoryId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "状态")
    private ProductionOrderStatus status;

    @Schema(description = "合同状态")
    private ProductionContractStatus contractStatus;

    @Schema(description = "合同编号")
    private String contractNo;
}
