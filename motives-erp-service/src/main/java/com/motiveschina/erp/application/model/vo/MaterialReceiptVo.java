package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.core.model.SettlementProgress;
import com.motiveschina.erp.domain.core.model.ShipmentResponsibility;
import com.motiveschina.erp.domain.core.model.MaterialReceiveStatus;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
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
    private MaterialReceiveStatus receiveStatus;

    @Schema(description = "出运责任方")
    private ShipmentResponsibility shipmentResponsibility;

    @Schema(description = "结算进度")
    private SettlementProgress settlementProgress;

}
