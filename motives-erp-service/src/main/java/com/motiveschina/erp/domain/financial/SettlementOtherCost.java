package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;

@Entity
@Table(name = "settlement_other_cost")
@Getter
@Setter
@FieldNameConstants
public class SettlementOtherCost extends AbstractDomainRoot {

    /**
     * 待结算项
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id", nullable = false)
    private Settlement settlement;

    /**
     * 销售订单号
     */
    @Column(name = "sales_order_id")
    private Long salesOrderId;

    /**
     * 费用来源
     */
    @Column(name = "type", length = 20)
    private SettlementOtherCostType type;

    /**
     * 名称
     */
    @Column(name = "name", length = 50)
    private String name;

    /**
     * 金额
     */
    @Column(name = "amount", precision = 22, scale = 4)
    private BigDecimal amount = BigDecimal.valueOf(0);

    /**
     * 备注
     */
    @Column(name = "remark", length = 200)
    private String remark;


}
