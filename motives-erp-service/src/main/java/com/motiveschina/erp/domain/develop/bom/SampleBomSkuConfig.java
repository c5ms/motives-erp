package com.motiveschina.erp.domain.develop.bom;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 样品BOM SKU配置
 * 用于分色分码模式下每个打样条目的物料配置
 */
@Data
public class SampleBomSkuConfig implements Serializable {

    /**
     * 打样条目ID
     */
    private Long sampleOrderItemId;

    /**
     * 物料ID
     */
    private Long materialId;

    /**
     * 需求量
     */
    private BigDecimal demandQty;
}