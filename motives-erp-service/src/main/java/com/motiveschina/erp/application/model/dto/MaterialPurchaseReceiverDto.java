package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料采购收料方")
public class MaterialPurchaseReceiverDto {

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系人电话")
    private String contactPhone;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "备注")
    private String remark;

}
