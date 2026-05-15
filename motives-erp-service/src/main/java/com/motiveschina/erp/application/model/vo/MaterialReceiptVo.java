package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.material.receive.MaterialReceiptReceiveStatus;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "收料单简单信息")
public class MaterialReceiptVo {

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
    private MaterialReceiptStatus status;

    @Schema(description = "收货状态")
    private MaterialReceiptReceiveStatus receiveStatus;

    @Schema(description = "是否我司负责运输")
    private Boolean isOwnTransport;

    @Schema(description = "是否已结算")
    private Boolean isSettled;

}
