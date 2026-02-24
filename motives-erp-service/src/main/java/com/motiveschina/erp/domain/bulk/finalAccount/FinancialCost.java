package com.motiveschina.erp.domain.bulk.finalAccount;


import com.motiveschina.erp.domain.sys.partner.Customer;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//@Entity
//@Table(name = "financial_cost")
//@Getter
//@Setter
//@FieldNameConstants
public class FinancialCost {

    //todo 财务成本表上面的 汇率 有用么？下面都是按照各自的提交汇率计算的
    //需要确定 一次走货 是走一个款 还是一个订单，这个决定于要不要拆分多条财务成本的列表数据
    //如果 是多订单 可能还需要关注 每个订单走货的 面辅料成本，和其他相关成本呢，业务成本的功能 就要在细化
   //baseID 干啥用的？ 三部专用成本表单号 干啥用的
    //POID 和 订单PO号 有什么区别？

    /**
     * 主键ID（自增）
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    //起始日期

    //截至日期

    //List<FinanceCostDetail> financeCostDetailList = new ArrayList<>();

}

