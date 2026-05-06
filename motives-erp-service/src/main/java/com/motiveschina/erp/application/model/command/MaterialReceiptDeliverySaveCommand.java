package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "保存发货信息命令")
public class MaterialReceiptDeliverySaveCommand {

    @NotNull(message = "收料单ID不能为空")
    @Schema(description = "收料单ID")
    private Long receiptId;

    @Schema(description = "发货信息列表")
    private List<DeliveryInfo> deliveryInfos = new ArrayList<>();

    @Data
    @Schema(description = "发货信息")
    public static class DeliveryInfo {

        @Schema(description = "工厂ID")
        private Long factoryId;

        @Schema(description = "发货地址")
        private String deliveryAddress;

        @Schema(description = "发货联系人")
        private String deliveryContact;

        @Schema(description = "发货联系电话")
        private String deliveryPhone;
    }
}
