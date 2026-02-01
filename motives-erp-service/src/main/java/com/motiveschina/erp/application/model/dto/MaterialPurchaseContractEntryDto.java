package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.MaterialPrepOrderVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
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
@Schema(description = "采购合同条目")
public class MaterialPurchaseContractEntryDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "采购合同ID")
    private Long purchaseContractId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "物料颜色")
    private String materialColor;

    @Schema(description = "物料尺码")
    private String materialSize;

    @Schema(description = "采购数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal quantity;

    @Schema(description = "单价", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal unitPrice;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "备料单ID")
    private Long preparationId;

    @Schema(description = "备料单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPrepOrderVo preparation;

    @Schema(description = "单位标签")
    private String unitLabel;

    @Schema(description = "收料工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

    @Schema(description = "到料日期", accessMode = Schema.AccessMode.READ_ONLY)
    private java.time.LocalDate deliveryDate;

}

