package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产核料")
public class FactoryMaterialRemainderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "排产ID")
    private Long productionScheduleId;

    @Schema(description = "排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo productionSchedule;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "当前库存数量")
    private BigDecimal receiveQty;

    @Schema(description = "生产使用数量")
    private BigDecimal consumeQty;

    @Schema(description = "余料数量")
    private BigDecimal remainQty;

    @Schema(description = "业务情况说明")
    private String businessDescription;

    @Schema(description = "工厂情况说明")
    private String factoryDescription;

    @Schema(description = "实际库存基本单位数量")
    private BigDecimal actualBaseUnitQty;

    @Schema(description = "实际库存采购单位数量")
    private BigDecimal actualPurchaseUnitQty;

    @Schema(description = "状态")
    private FactoryMaterialRemainderStatus status;

    @Valid
    @Schema(description = "核料条目列表")
    private List<FactoryMaterialRemainderItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
