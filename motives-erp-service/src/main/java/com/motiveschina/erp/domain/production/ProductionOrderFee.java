package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 加工价格
 * <p>
 * 加工单的价格信息，包含加工单价和汇总后的总价。
 */
@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class ProductionOrderFee {

    /**
     * 加工单价
     * <p>
     * 每件成衣的加工单价。
     */
    @Column(name = "unit_price", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    /**
     * 总价
     * <p>
     * 根据加工单价和加工数量汇总计算的总价。
     */
    @Column(name = "total_amount", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    public static ProductionOrderFee empty() {
        return new ProductionOrderFee();
    }
}
