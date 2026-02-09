package com.motiveschina.erp.domain.financial;


import com.motiveschina.erp.domain.common.partner.Customer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

//@Entity
//@Table(name = "financial_cost")
//@Getter
//@Setter
//@FieldNameConstants
public class FinancialCost {

    /**
     * 客户信息
     */
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 款号
     */
//    @Column(name = "style_no",  length = 50)
    private String styleNo;

}
