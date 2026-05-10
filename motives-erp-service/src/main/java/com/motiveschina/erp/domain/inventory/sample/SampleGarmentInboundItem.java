package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "sample_garment_inbound_item")
public class SampleGarmentInboundItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inbound_id")
    private SampleGarmentInbound inbound;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "color")
    private String color;

    @Column(name = "size")
    private String size;

    @Column(name = "qty")
    private Integer qty;

    @Enumerated(EnumType.STRING)
    @Column(name = "sample_garment_type")
    private SampleGarmentType sampleGarmentType;

    @Column(name = "unit_price")
    private BigDecimal unitPrice;

    @Column(name = "composition")
    private String composition;

    @Column(name = "location_remark")
    private String locationRemark;

    /**
     * 校验明细数据的有效性
     * 规则：数量必须大于0，单价不能为负数
     */
    public void validate() {
        AssertionUtils.must(qty != null && qty > 0, "入库数量必须大于0");
        AssertionUtils.must(unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) >= 0, 
            "单价不能为负数");
        AssertionUtils.must(style != null, "款号不能为空");
    }

    /**
     * 计算总价值
     * 公式：总价值 = 数量 × 单价
     */
    public BigDecimal calculateTotalValue() {
        if (qty == null || unitPrice == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(BigDecimal.valueOf(qty))
            .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 是否有效明细
     * 规则：有款号且数量大于0
     */
    public boolean isValid() {
        return style != null && qty != null && qty > 0;
    }
}