package com.motiveschina.erp.domain.financial;


import com.dingtalk.api.request.OapiCalendarListRequest;
import com.motiveschina.erp.domain.common.partner.Customer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;

//@Entity
//@Table(name = "financial_cost")
//@Getter
//@Setter
//@FieldNameConstants
public class FinancialCost {

    /**
     *  往来账户 (走货加工厂)
     */


    /**
     * 客户信息
     */
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 大货单号
     */
    //@Column(name = "bulk_order_id")
    private Long bulkOrderId;
    /**
     * 款号
     */
   // @Column(name = "style_no",  length = 50)
    private String styleNo;

    /**
     * 出口发票号
     */
   // @Column(name = "invoice_no",  length = 50)
    private String invoiceNo;

    /**
     * 船期
     */
   // @Column(name = "delivery_date")
    private LocalDateTime deliveryDate;

    /**
     * 工厂
     */

    /**
     * 数量
     */

    /**
     * 汇率
     */

    //-------------------------------- 国内走货成本计算(不含税）

    /**
     *  美元面料成本
     */


    /**
     *  美元辅料成本
     */

    /**
     *  人民币面料成本
     */

    /**
     *  人民币辅料成本
     */

    /**
     *  人民币加工费（不含税）
     */

    /**
     *  人民币含税加工费
     */

    /**
     * 人民币辅料成本
     */


    /**
     *  美金成本合计
     */


    /**
     *  人民币成本合计
     */

    /**
     * 订舱费算到哪里了？
     */

    //todo 税金每个po怎么来的？,前面的各种海运费,和后面的海运费什么关系？ 面辅料出口运费USD什么意思，是国外买面料,在发工厂么？
    //todo  佣金是能手动填写到每个po的么？还是什么模式？，其他费用usd 什么意思，为什么有个佣金2
    //todo 成本合计为什么国内的 蒙迪夫费用 + 海运 也要加上，
    //todo 收汇金额，每个po的来款 怎么填写的？
}
