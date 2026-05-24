package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.ShipmentOrderAction;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.TransportType;
import com.motiveschina.erp.domain.shipment.shipment.ShipmentOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

import static com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "出货单")
public class ShipmentOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "出货单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "进舱编号")
    private String loadingNo;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customerVo;

    @Schema(description = "收料工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "收料工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactoryVo;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "走货船期")
    private LocalDate deliveryDate;

    @Schema(description = "启运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;

    @Schema(description = "发货人")
    private String shipper;

    @Schema(description = "收货人")
    private String consignee;

    @Schema(description = "收货人地址")
    private String consigneeAddress;

    @Schema(description = "通知人")
    private String notifier;

    @Schema(description = "装货联系人")
    private String loadingContact;

    @Schema(description = "运输方式")
    private TransportType transportType;

    @Schema(description = "集装箱规格")
    private String containerType;

    @Schema(description = "集装箱数量")
    private Integer containerQuantity;

    @Schema(description = "装箱方式")
    private String packingDescription;

    @Schema(description = "状态")
    private ShipmentOrderStatus status;

    @Schema(description = "费用分摊方式")
    private FeeAllocationMethod feeAllocationMethod;

    @Schema(description = "备注")
    private String remark;

    @JsonProperty(access = READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private ShipmentOrderAction action;

    @Schema(description = "商品明细")
    private List<ShipmentOrderGoodDto> goods;
}
