package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.SettlementProgress;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料收货单查询条件")
public class MaterialReceiptQuery {

    @Schema(description = "收料单编号")
    private OrderNo no;

    @Schema(description = "关键词，匹配收料单编号或供应商简称")
    private String keyword;

    @Schema(description = "状态")
    private MaterialReceiptStatus status;

    @Schema(description = "结算进度")
    private SettlementProgress settlementProgress;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "供应商 ID")
    private Long supplierId;
}
