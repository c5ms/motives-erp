package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 采购岗位 DTO。
 */
@Data
@Schema(description = "采购岗位")
public class PurchasePositionDto {
    private Long id;

    @Schema(description = "岗位名称")
    private String name;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "状态")
    private String status;
}