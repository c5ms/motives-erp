package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "采购送货单")
public class PurchaseShipmentDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "采购合同ID")
    private Long purchaseContractId;

    @Schema(description = "送货单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "目的地类型")
    private String destinationType;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "收货人")
    private String consignee;

    @Schema(description = "发货日期")
    private LocalDate shipmentDate;

    @Schema(description = "收货地址")
    private String address;

    @Schema(description = "联系电话")
    private String tel;

    @Schema(description = "联系人")
    private String contact;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "明细项", accessMode = Schema.AccessMode.READ_ONLY)
    private List<PurchaseShipmentItemDto> items;

    @Schema(description = "交付进度")
    private String progress;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private java.time.LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private java.time.LocalDateTime updateAt;
}

