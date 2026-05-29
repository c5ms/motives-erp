package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.core.model.SampleGarmentSource;
import com.motiveschina.erp.domain.inventory.stock.StockStatus;
import com.motiveschina.erp.domain.inventory.stock.StockType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "库存V2")
public class StockDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "库存状态")
    private StockStatus status;

    @Schema(description = "库存类型")
    private StockType stockType;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "总数量")
    private BigDecimal totalQty;

    @Schema(description = "可用数量")
    private BigDecimal availableQty;

    @Schema(description = "锁定数量")
    private BigDecimal lockedQty;

    @Schema(description = "总价值")
    private BigDecimal totalValue;

    @Schema(description = "是否共享")
    private Boolean shared;

    @Schema(description = "是否锁定")
    private Boolean locked;

    @Schema(description = "入库时间")
    private LocalDateTime stockInTime;

    @Schema(description = "出库时间")
    private LocalDateTime stockOutTime;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "成分描述")
    private String composition;

    @Schema(description = "样衣来源")
    private SampleGarmentSource sampleGarmentSource;

    @Schema(description = "样衣入库明细ID")
    private Long sampleGarmentInboundItemId;

    @Schema(description = "库位备注")
    private String locationRemark;

    @Schema(description = "入库单ID（样衣入库）")
    private Long inboundId;

    @Schema(description = "入库单号（样衣入库）")
    private String inboundNo;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "仓库信息", accessMode = Schema.AccessMode.READ_ONLY)
    private WarehouseVo warehouse;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "采购申请单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseRequestVo purchaseRequest;

    @Schema(description = "款式信息（样衣/成衣）", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "打样单信息（样衣）", accessMode = Schema.AccessMode.READ_ONLY)
    private SampleOrderVo sampleOrder;
}
