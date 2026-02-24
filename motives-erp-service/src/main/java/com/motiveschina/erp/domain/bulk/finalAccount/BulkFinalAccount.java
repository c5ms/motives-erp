package com.motiveschina.erp.domain.bulk.finalAccount;


import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "bulk_final_account")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkFinalAccount extends AbstractDomainRoot {

    //todo 加工费付款金额 Q3  有用么？


    //成本单号
    @Column(name = "no", unique = true, length = 50)
    OrderNo no;

    //船务对应的发票号

    //船务费用分摊比率

    //走货单（款或订单）
    @JoinColumn(name = "bulk_shipment_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private BulkShipment bulkShipment;

    //走货日期
    //走货件数(走货计划下的全部总数)
    //收汇金额USD （走货数量*单件）
    //汇率 （当月月初的汇率？）   //todo 可能存在 欧元汇率 什么时候取？

    //利润（总成本-收汇金额）

    //利润率 （利润/收汇金额）

    //美金成本合计 （采购 加工 船务）

    //税金

    //佣金

    //总成本（美金成本+其他杂费+样品费+验货费用+佣金+税金）
    //todo 验货费用 有带发票和不带发票部分？现在分开录入，还是录入一个其他费用？


    //其他费用

    //其他杂费说明：包括费用项目和产生原因 【其他杂费】为验货费和验厂费中无发票那部分






    //出口报关日期

    //手册号

    //集装箱体积占比

    //客户信息
    @JoinColumn(name = "customer_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Customer customer;


    //对应订单的报价GP  //todo（还有一个总的GP是怎么求的？）

    //对应订单预算的GP //todo（还有一个总的GP是怎么求的？）

    //出口发票号

    //todo 采购成本的 账户 需要区分 本司是国内还是国外账户，需要补充账户信息字段


    //拉取出采购数据 存ID

    //拉取出加工费数据 存ID

    //船务费用







}
