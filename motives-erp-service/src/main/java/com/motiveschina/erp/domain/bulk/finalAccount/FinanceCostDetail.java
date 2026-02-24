package com.motiveschina.erp.domain.bulk.finalAccount;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "t_finance_cost_detail")
@DynamicInsert
@DynamicUpdate
public class FinanceCostDetail {


    /**
     * 主键ID（自增）
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;


    //FinancialCost financialCost;

    //走货ID

    /**
     * 业务部门（如：业务四部、业务三部）
     */
    @Column(name = "business_dept", length = 20)
    private String businessDept;

    /**
     * 走货往来账户
     */
    @Column(name = "shipping_account", length = 100)
    private String shippingAccount;

    /**
     * 客户名称
     */
    @Column(name = "customer", length = 50)
    private String customer;

    //出口发票号（走货信息包含）

    //订单号（走货信息包含）

    //款号（走货信息包含）

    //船期 （走货信息关联）

    //海关手册号（走货信息包含）

    //加工厂名称（走货信息包含）

    //走货数量 （走货信息包含）

    //汇率 （提交走货信息包含）

//    /**
//     * 三部专用成本表单号
//     */
//    @Column(name = "three_dept_cost_no", length = 50)
//    private String threeDeptCostNo;

    /**
     * 美元面料成本
     */
    @Column(name = "usd_fabric_cost", precision = 16, scale = 6)
    private BigDecimal usdFabricCost;

    /**
     * 美元辅料成本
     */
    @Column(name = "usd_accessory_cost", precision = 16, scale = 6)
    private BigDecimal usdAccessoryCost;

    /**
     * 面料成本（人民币）
     */
    @Column(name = "rmb_fabric_cost", precision = 16, scale = 6)
    private BigDecimal rmbFabricCost;

    /**
     * 辅料成本（人民币）
     */
    @Column(name = "rmb_accessory_cost", precision = 16, scale = 6)
    private BigDecimal rmbAccessoryCost;

    /**
     * 加工费（人民币）
     */
    @Column(name = "rmb_processing_fee", precision = 16, scale = 6)
    private BigDecimal rmbProcessingFee;

    /**
     * 含税加工费（人民币）
     */
    @Column(name = "rmb_tax_incl_processing_fee", precision = 16, scale = 6)
    private BigDecimal rmbTaxInclProcessingFee;

    /**
     * 美金成本合计
     */
    @Column(name = "total_usd_cost", precision = 16, scale = 6)
    private BigDecimal totalUsdCost;

    /**
     * 人民币成本合计
     */
    @Column(name = "total_rmb_cost", precision = 16, scale = 6)
    private BigDecimal totalRmbCost;

    /**
     * CIF海运费（美元）
     */
    @Column(name = "cif_freight_usd", precision = 16, scale = 6)
    private BigDecimal cifFreightUsd;

    /**
     * 始发港杂费（人民币）
     */
    @Column(name = "origin_port_fee_rmb", precision = 16, scale = 6)
    private BigDecimal originPortFeeRmb;

    /**
     * 国内运费（人民币）
     */
    @Column(name = "domestic_freight_rmb", precision = 16, scale = 6)
    private BigDecimal domesticFreightRmb;

    /**
     * 瑞忠-面料成本
     */
    @Column(name = "ruizhong_fabric_cost", precision = 16, scale = 6)
    private BigDecimal ruizhongFabricCost;

    /**
     * 瑞忠-辅料成本
     */
    @Column(name = "ruizhong_accessory_cost", precision = 16, scale = 6)
    private BigDecimal ruizhongAccessoryCost;

    /**
     * 瑞忠-加工费
     */
    @Column(name = "ruizhong_processing_fee", precision = 16, scale = 6)
    private BigDecimal ruizhongProcessingFee;

    /**
     * 景泰蓝-面料成本
     */
    @Column(name = "jingtailan_fabric_cost", precision = 16, scale = 6)
    private BigDecimal jingtailanFabricCost;

    /**
     * 景泰蓝-辅料成本
     */
    @Column(name = "jingtailan_accessory_cost", precision = 16, scale = 6)
    private BigDecimal jingtailanAccessoryCost;

    /**
     * 景泰蓝-加工费
     */
    @Column(name = "jingtailan_processing_fee", precision = 16, scale = 6)
    private BigDecimal jingtailanProcessingFee;

    /**
     * Intl-面料成本
     */
    @Column(name = "intl_fabric_cost", precision = 16, scale = 6)
    private BigDecimal intlFabricCost;

    /**
     * Intl-辅料成本
     */
    @Column(name = "intl_accessory_cost", precision = 16, scale = 6)
    private BigDecimal intlAccessoryCost;

    /**
     * Intl-加工费
     */
    @Column(name = "intl_processing_fee", precision = 16, scale = 6)
    private BigDecimal intlProcessingFee;

    /**
     * SG-面料成本
     */
    @Column(name = "sg_fabric_cost", precision = 16, scale = 6)
    private BigDecimal sgFabricCost;

    /**
     * SG-辅料成本
     */
    @Column(name = "sg_accessory_cost", precision = 16, scale = 6)
    private BigDecimal sgAccessoryCost;

    /**
     * SG-加工费
     */
    @Column(name = "sg_processing_fee", precision = 16, scale = 6)
    private BigDecimal sgProcessingFee;

    /**
     * 税金
     */
    @Column(name = "tax_amount", precision = 16, scale = 6)
    private BigDecimal taxAmount;

    /**
     * 国外运费（美元）
     */
    @Column(name = "overseas_freight_usd", precision = 16, scale = 6)
    private BigDecimal overseasFreightUsd;

    /**
     * 面辅料出口运费（美元）
     */
    @Column(name = "fabric_accessory_export_freight_usd", precision = 16, scale = 6)
    private BigDecimal fabricAccessoryExportFreightUsd;

    /**
     * 始发港杂费（美元）
     */
    @Column(name = "origin_port_fee_usd", precision = 16, scale = 6)
    private BigDecimal originPortFeeUsd;

    /**
     * 目的港杂费（美元）
     */
    @Column(name = "destination_port_fee_usd", precision = 16, scale = 6)
    private BigDecimal destinationPortFeeUsd;

    /**
     * 佣金1
     */
    @Column(name = "commission1", precision = 16, scale = 6)
    private BigDecimal commission1;

    /**
     * 佣金2
     */
    @Column(name = "commission2", precision = 16, scale = 6)
    private BigDecimal commission2;

    /**
     * 其他费用（美元）
     */
    @Column(name = "other_fee_usd", precision = 16, scale = 6)
    private BigDecimal otherFeeUsd;

    /**
     * 其他费用备注
     */
    @Column(name = "other_fee_remark", length = 255)
    private String otherFeeRemark;

    /**
     * 成本合计
     */
    @Column(name = "total_cost", precision = 16, scale = 6, nullable = false)
    private BigDecimal totalCost;

    /**
     * 收汇合计
     */
    @Column(name = "total_foreign_exchange", precision = 16, scale = 6, nullable = false)
    private BigDecimal totalForeignExchange;

    /**
     * 利润
     */
    @Column(name = "profit", precision = 16, scale = 6)
    private BigDecimal profit;

    /**
     * 利润率（保留6位小数）
     */
    @Column(name = "profit_margin", precision = 10, scale = 6)
    private BigDecimal profitMargin;

    /**
     * 面料信息  //todo（有用么？）
     */
    @Column(name = "fabric_info", length = 100)
    private String fabricInfo;

    /**
     * 款号  //todo（有用么？）
     */
    @Column(name = "style_no", length = 50)
    private String styleNo;


    /**
     * 备注信息
     */
    @Column(name = "remark", length = 255)
    private String remark;


    //todo 税金每个po怎么来的？,前面的各种海运费,和后面的海运费什么关系？ 面辅料出口运费USD什么意思，是国外买面料,在发工厂么？
    //todo  佣金是能手动填写到每个po的么？还是什么模式？，其他费用usd 什么意思，为什么有个佣金2
    //todo 成本合计为什么国内的 蒙迪夫费用 + 海运 也要加上，
    //todo 收汇金额，每个po的来款 怎么填写的？
}
