package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.imp.ImportOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "进口单")
public class ImportOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "进口单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private ImportOrderStatus status;

    @Schema(description = "物料进口明细列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialImportDto> materialImports;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private Object action;
}