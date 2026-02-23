package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.develop.delivery.SampleOrderDeliveryStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "打样交付记录")
public class SampleOrderDeliveryVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "交付单号")
    private OrderNo no;

    @Schema(description = "交付日期")
    private LocalDate deliveryDate;

    @Schema(description = "收件人")
    private String receiver;

    @Schema(description = "快递公司")
    private String expressCompany;

    @Schema(description = "快递单号")
    private String expressNo;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "状态")
    private SampleOrderDeliveryStatus status;
}
