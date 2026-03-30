package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "收料单简单信息")
public class MaterialPurchaseReceiptVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "收料单编号")
    private OrderNo no;

    @Schema(description = "批次日期")
    private LocalDate batchDate;

    @Schema(description = "物料类别")
    private MaterialCategory materialCategory;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "状态")
    private MaterialPurchaseReceiptStatus status;

    @Schema(description = "是否已结算")
    private Boolean isSettled;

}
