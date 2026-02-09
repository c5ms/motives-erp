package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.logistics.core.DeliveryType;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "出运申请")
public class DeliveryRequestDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "出运类型")
    private DeliveryType deliveryType;

    @Schema(description = "大货出运单ID")
    private Long bulkShipmentId;

    @Schema(description = "大货出运单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String bulkShipmentNo;

    @Schema(description = "走货发票号（来自大货出运单）", accessMode = Schema.AccessMode.READ_ONLY)
    private String invoiceNo;

    @Schema(description = "货运单ID（受理后）", accessMode = Schema.AccessMode.READ_ONLY)
    private Long deliveryOrderId;

    @Schema(description = "状态")
    private DeliveryRequestStatus status;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
