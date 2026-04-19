package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 采购岗位查询条件。
 */
@Data
@Schema(description = "采购岗位查询条件")
public class PurchasePositionQuery {
    @Schema(description = "岗位名称模糊")
    private String name;
}