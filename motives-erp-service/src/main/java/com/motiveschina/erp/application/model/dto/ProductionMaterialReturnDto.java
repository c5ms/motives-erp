package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.actions.ProductionMaterialReturnAction;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@Schema(description = "生产核料单")
public class ProductionMaterialReturnDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "核料单号")
    private OrderNo no;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "已选走货数量")
    private Integer shipmentCount;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    private ProductionMaterialReturnAction action;

    @Schema(description = "状态")
    private ProductionMaterialReturnStatus status;
}
