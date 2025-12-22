package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.domain.purchase.MaterialDeliveryDestinationType;
import com.motiveschina.erp.domain.purchase.MaterialDeliveryNotesStatus;
import com.motiveschina.erp.domain.purchase.MaterialDeliveryProgress;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "送货通知单")
public class MaterialDeliveryNotesDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "采购单ID")
    @NotNull
    private Long materialPurchaseOrderId;

    @Schema(description = "采购单信息")
    private MaterialPurchaseOrderVo materialPurchaseOrder;

    @Schema(description = "送货单号")
    private No no;

    @Schema(description = "送货目的地类型")
    private MaterialDeliveryDestinationType destinationType;

    @Schema(description = "工厂ID")
    @NotNull
    private Long factoryId;

    @Schema(description = "工厂信息")
    private FactoryVo factory;

    @Schema(description = "收货方")
    private String consignee;

    @Schema(description = "到货日期")
    @NotNull
    private LocalDate deliveryDate;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "电话")
    private String tel;

    @Schema(description = "联系人")
    private String contact;

    @Schema(description = "送货通知单项目")
    private List<MaterialDeliveryNotesItemDto> items;

    @Schema(description = "送货备注")
    private String remark;

    @Schema(description = "送货进展")
    private MaterialDeliveryProgress deliveryProgress;

    @Schema(description = "状态")
    private MaterialDeliveryNotesStatus status;
}

