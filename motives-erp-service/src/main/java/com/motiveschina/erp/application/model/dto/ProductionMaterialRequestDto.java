package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "生产物料需求")
public class ProductionMaterialRequestDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本")
    private Long version;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "供应商")
    private SupplierVo supplier;

    @Schema(description = "需求数量")
    private BigDecimal productionDemandQty;

    @Schema(description = "采购需求数量（用于分发计算）")
    private BigDecimal purchaseDemandQty;

    @Schema(description = "已收料数量")
    private BigDecimal receivedQty;

    @Schema(description = "是否已齐料")
    private Boolean isReady;

    @Schema(description = "大货物料")
    private BulkMaterialVo bulkMaterial;

    @Schema(description = "大货物料清单")
    private BulkBomVo bulkBom;

    @Schema(description = "VAS清单")
    private VasBomVo vasBom;

    @Schema(description = "VAS物料行")
    private VasBomItemVo vasBomItem;

    @Schema(description = "客户")
    private CustomerVo customer;

    @Schema(description = "款式")
    private StyleVo style;

    @Schema(description = "大货订单")
    private BulkOrderVo bulkOrder;

    @Schema(description = "工厂")
    private FactoryVo factory;

    @Schema(description = "排产")
    private ProductionScheduleVo schedule;

    @Schema(description = "需求明细")
    private List<ProductionMaterialRequestItemDto> items;

    // ==================== 核料字段 ====================

    @Schema(description = "核料单ID")
    private Long returnId;

    @Schema(description = "理论消耗")
    private BigDecimal expectedConsumeQty;

    @Schema(description = "理论余料")
    private BigDecimal expectedRemainQty;

    @Schema(description = "实际余量")
    private BigDecimal actualRemainQty;

    @Schema(description = "实际消耗")
    private BigDecimal actualConsumeQty;

    @Schema(description = "业务备注")
    private String businessRemark;

    @Schema(description = "工厂备注")
    private String factoryRemark;

    @Schema(description = "用途（物料清单中的用途）")
    private String purpose;
}