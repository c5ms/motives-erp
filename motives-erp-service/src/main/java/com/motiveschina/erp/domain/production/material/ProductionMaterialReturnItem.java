package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "production_material_return_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionMaterialReturnItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_material_return_id")
    private ProductionMaterialReturn productionMaterialReturn;

    // 对应库存记录
    @Column(name = "inventory_id")
    private Long inventoryId;

    // 对应物料
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    //  领料数量(截至核料触发的时候，工厂收到多少料)
    @Column(name = "received_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receivedQty = BigDecimal.ZERO;

    //  理论消耗数量 (成衣件数 x 单耗 )
    @Column(name = "expected_consumed_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedConsumeQty = BigDecimal.ZERO;

    // 理论余料数量 (实际领料 - 理论消耗)
    @Column(name = "expected_remain_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedRemainQty = BigDecimal.ZERO;

    // 实际剩余数量（工厂录入）
    @Setter(AccessLevel.PUBLIC)
    @Column(name = "actual_remain_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualRemainQty = BigDecimal.ZERO;

    // 实际消耗数量（提交时由 receivedQty - actualRemainQty 计算）
    @Column(name = "actual_consumed_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualConsumeQty = BigDecimal.ZERO;

    // 业务备注 (我司业务员填写)
    @Setter(AccessLevel.PUBLIC)
    @Column(name = "business_remark", length = 500)
    private String businessRemark;

    // 工厂备注 （工厂核料员填写）
    @Setter(AccessLevel.PUBLIC)
    @Column(name = "factory_remark", length = 500)
    private String factoryRemark;

    public void tidyActualConsume() {
        BigDecimal remain = actualRemainQty != null ? actualRemainQty : BigDecimal.ZERO;
        this.actualConsumeQty = getReceivedQty().subtract(remain);
    }
}
