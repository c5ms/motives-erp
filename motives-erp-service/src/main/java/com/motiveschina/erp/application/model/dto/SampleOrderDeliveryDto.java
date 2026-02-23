package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.develop.delivery.SampleOrderDeliveryStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "打样交付记录")
public class SampleOrderDeliveryDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "交付单号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "打样单ID")
    private Long sampleOrderId;

    @Schema(description = "交付日期")
    private LocalDate deliveryDate;

    @Schema(description = "快递单号")
    private String expressNo;

    @Schema(description = "状态")
    private SampleOrderDeliveryStatus status = SampleOrderDeliveryStatus.DRAFT;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "备注")
    private String remark;


}
