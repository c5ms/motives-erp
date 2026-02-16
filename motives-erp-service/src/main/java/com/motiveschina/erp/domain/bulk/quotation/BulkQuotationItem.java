package com.motiveschina.erp.domain.bulk.quotation;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;


@Getter
@Setter
@Entity
@Table(name = "bulk_quotation_item")
public class BulkQuotationItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quotation_id")
    private BulkQuotation bulkQuotation;

    // 报价编号
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", length = 50)
    private OrderNo no;

    @Column(name = "color", length = 100)
    private String color;// 颜色

    @Column(name = "qty")
    private Integer qty;// 数量

    @Column(name = "unit_cost", precision = 20, scale = 2)
    private BigDecimal unitCost;// 单件成本

    @Column(name = "unit_price", precision = 20, scale = 2)
    private BigDecimal unitPrice;// 单件报价

    @Column(name = "gp", precision = 20, scale = 2)
    private BigDecimal gp;// GP

    @Column(name = "currency", length = 50)
    private String currency;// 币种

    @Column(name = "is_return")
    private Boolean isReturn = false;// 是否返单

    @Column(name = "incoterms", length = 50)
    private String incoterms;// 贸易条款

    @Column(name = "remark", length = 500)
    private String remark;// 备注

    // 计算GP
    public void calculateGp() {
        if (this.unitPrice != null && this.unitCost != null && this.unitPrice.compareTo(BigDecimal.ZERO) > 0) {
            var subtract = this.unitPrice.subtract(this.unitCost);
            this.gp = subtract.divide(this.unitPrice, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
        } else {
            this.gp = BigDecimal.ZERO;
        }
    }


}
