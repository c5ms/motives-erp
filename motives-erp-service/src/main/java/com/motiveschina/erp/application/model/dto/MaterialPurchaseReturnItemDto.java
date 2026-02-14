package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "采购退料单条目")
public class MaterialPurchaseReturnItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "收料单条目ID")
    private Long receiptItemId;

    @Schema(description = "物料采购计划ID")
    private Long purchaseId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "收料工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "收料工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

    @Schema(description = "退料数量")
    private BigDecimal returnQty;

    @Schema(description = "收料数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal receiveQty;

    @Schema(description = "已退数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal returnedQty;

    @Schema(description = "可退数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal returnableQty;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "大货物料ID")
    private Long bulkMaterialId;

    @Schema(description = "物料采购计划信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseVo purchase;
}
