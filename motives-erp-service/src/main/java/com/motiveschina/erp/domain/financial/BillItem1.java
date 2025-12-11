package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "bill_item")
@Getter
@Setter
@FieldNameConstants
public class BillItem1 extends AbstractDomainRoot {


    /**
     * 待结算账单ID
     */
     private Long billId;

    /**
     * 类型 合同过程附加,结算过程附加
     */
    @Column(name = "type", length = 20)
    private String type;

    /**
     * po订单ID
     */
    @Column(name = "po_order_id")
    private Long poOrderId;

    /**
     * 名称
     */
    @Column(name = "color", length = 50)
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
