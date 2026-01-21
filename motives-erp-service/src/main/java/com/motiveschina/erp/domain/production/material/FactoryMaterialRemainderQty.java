package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter(AccessLevel.PROTECTED)
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FactoryMaterialRemainderQty {

    /**
     * 当前库存数量
     */
    @Column(name = "receive_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal receiveQty = BigDecimal.ZERO;

    /**
     * 生产消耗用量
     */
    @Column(name = "consume_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal consumeQty = BigDecimal.ZERO;

    /**
     * 余料数量
     */
    @Column(name = "remain_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal remainQty = BigDecimal.ZERO;

    /**
     *  实际库存基本单位数量
     */
    @Column(name = "actua_base_unit_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualBaseUnitQty = BigDecimal.ZERO;

    /**
     *  实际库存采购单位数量
     */
    @Column(name = "actual_purchase_unit_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualPurchaseUnitQty = BigDecimal.ZERO;

}
