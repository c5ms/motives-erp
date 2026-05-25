package com.motiveschina.erp.domain.financial.cost;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.*;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.partner.ThirdCompany;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 成本账
 * <p>
 * 财务视角下的最小原子化成本记录，用于财务分析报表底层支持。
 * </p>
 */
@Table(name = "shipment_cost_ledger")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ShipmentCostLedger extends AbstractDomainRoot {

    // 成本账所属出货单（OtherFee 场景下为 null）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    private BulkShipment shipment;

    // 归属类型：标记成本归属主体类型，用于多外键实体关联
    @Enumerated(EnumType.STRING)
    @Column(name = "owner_type", length = 20)
    private OwnerType ownerType;

    // 成本归属主体（费用承担方）：财务报表查询的主要维度
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_company_id")
    private Company ownerCompany;

    // 成本归属加工厂：ownerType=FACTORY 时使用
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_factory_id")
    private Factory ownerFactory;

    // 交易对手类型：标记交易对手实体类型，用于多外键实体关联
    @Enumerated(EnumType.STRING)
    @Column(name = "counterparty_type", length = 20)
    private CounterpartyType counterpartyType;

    // 交易对手公司：主体间内部交易场景
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_company_id")
    private Company counterpartyCompany;

    // 交易对手供应商：物料成本账场景
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_supplier_id")
    private Supplier counterpartySupplier;

    // 交易对手工厂：加工费成本账场景
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_factory_id")
    private Factory counterpartyFactory;

    // 交易对手货代：船务费成本账场景
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_forwarder_id")
    private Forwarder counterpartyForwarder;

    // 交易对手第三方公司：其他费用场景
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_third_company_id")
    private ThirdCompany counterpartyThirdCompany;

    // 内部流转标记：标记主体间内部交易成本，集团视角报表筛选维度（isInternal=true 时排除）
    @Column(name = "is_internal")
    private Boolean isInternal;

    // 主体地域：标记成本归属主体的地域，从 ownerCompany.region 继承，用于快速筛选国内/海外主体成本账
    @Enumerated(EnumType.STRING)
    @Column(name = "owner_region", length = 20)
    private Region ownerRegion = Region.DOMESTIC;

    // 成本类型：财务视角下的成本分类，财务报表查询的主要维度
    @Enumerated(EnumType.STRING)
    @Column(name = "cost_type", length = 30)
    private CostType costType;

    // 费用类型：船务费的细分类别，仅 SHIPPING 成本账使用
    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 20)
    private FeeType feeType;

    // 货物类型：区分成衣成本账和物料成本账，用于船务费成本账分类
    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType;

    // 生产地域：标记生产所在地，从 shipment.factory.region 推断，影响汇率和币种计算规则
    @Enumerated(EnumType.STRING)
    @Column(name = "production_region", length = 20)
    private Region productionRegion = Region.DOMESTIC;

    // 价格条款：国际贸易条款，标记运输成本分摊规则
    @Enumerated(EnumType.STRING)
    @Column(name = "incoterms", length = 10)
    private Incoterms incoterms;

    // Money 值对象：原币金额（币种 + 金额），财务报表按币种分组统计
    @Embedded
    private Money amount = Money.zero();

    // 原币汇率：原币对 USD 的汇率快照（如 EUR→USD、GBP→USD），用于多币种转 USD 计算
    @Column(name = "usd_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal usdRate = BigDecimal.ZERO;

    // 税率：成本账创建时的税率快照，仅人民币币种需要（其他币种为零）
    @Column(name = "tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate = BigDecimal.ZERO;

    // USD 金额：成本账的 USD 金额（财务本位币），用于集团视角统一统计
    @Column(name = "amount_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amountUsd = BigDecimal.ZERO;

    // 税额：原币种的税额，仅原币有税场景有意义
    // 规则：税额币种 = 原币币种
    // 规则：当前已支持任何币种有税场景，只需设置 taxRate 即可
    // 规则：当前只有RMB场景有税（业务现状），其他币种为零
    @Column(name = "tax_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    // 成本日期：成本账的入账日期，从成本单报关日期传入，财务报表按日期范围筛选
    @Column(name = "cost_date")
    private LocalDate costDate;

    // ========== 计算方法 ==========

    /**
     * 创建国内生产成本账
     * <p>
     * 场景：国内工厂生产（工厂 region=DOMESTIC）
     * <br>
     * 规则：物料成本、加工费多为人民币，汇率必需
     * <br>
     * 规则：productionRegion=DOMESTIC
     * </p>
     */
    public static ShipmentCostLedger ofDomestic() {
        var ledger = new ShipmentCostLedger();
        ledger.setProductionRegion(Region.DOMESTIC);
        return ledger;
    }

    // ========== 税额 Getter 方法 ==========

    /**
     * 创建海外生产成本账
     * <p>
     * 场景：海外工厂生产（工厂 region=OVERSEAS）
     * <br>
     * 规则：物料成本、加工费多为美金，汇率可选
     * <br>
     * 规则：productionRegion=OVERSEAS
     * </p>
     */
    public static ShipmentCostLedger ofOverseas() {
        var ledger = new ShipmentCostLedger();
        ledger.setProductionRegion(Region.OVERSEAS);
        return ledger;
    }

    /**
     * 计算 USD 金额和税额
     * <p>
     * 规则：汇率为空时跳过计算，所有金额设置为零
     * <br>
     * 规则：有税率则计算税额后转 USD（支持任何币种）
     * <br>
     * 公式：税额 = 含税金额 × 税率 / (1 + 税率)（Money封装）
     * <br>
     * 公式：不含税金额 = 含税金额 - 税额（Money封装）
     * <br>
     * 公式：USD 金额 = 不含税金额 / 汇率
     * <br>
     * 规则：人民币成本账，amount字段保存不含税金额（原币）
     * <br>
     * 规则：无税率则直接转换含税金额为 USD（支持任何币种）
     * <br>
     * 规则：参数决定结果，统一计算逻辑（以不变应万变）
     * </p>
     */
    public void calculateAmounts() {
        // 规则：汇率为空时跳过计算
        if (usdRate == null || usdRate.compareTo(BigDecimal.ZERO) <= 0) {
            this.amountUsd = BigDecimal.ZERO;
            this.taxAmount = BigDecimal.ZERO;
            return;
        }

        // 规则：有税率则计算税额后转 USD（支持任何币种）
        if (taxRate != null && taxRate.compareTo(BigDecimal.ZERO) > 0) {
            // ✅ 链式调用：Money 承担完整计算链
            // 公式：税额 = 含税金额 × 税率 / (1 + 税率)（Money封装）
            // 公式：不含税金额 = 含税金额 - 税额（Money封装）
            // 公式：USD金额 = 不含税金额 / 汇率（Money封装）
            this.taxAmount = amount.calculateTax(taxRate).getAmount();
            
            // 规则：人民币成本账，amount字段保存不含税金额（原币）
            if (Money.isRmb(amount.getCurrency())) {
                var amountWithoutTax = amount.calculateAmountWithoutTax(taxRate);
                this.amount = amountWithoutTax;  // ✅ 修改为不含税金额（原币）
                this.amountUsd = amountWithoutTax.toUsd(usdRate).getAmount();
            } else {
                // 规则：其他币种，amount字段保持含税金额
                this.amountUsd = amount.calculateAmountWithoutTax(taxRate).toUsd(usdRate).getAmount();
            }
            return;
        }

        // 规则：无税率则直接转换含税金额为 USD（支持任何币种）
        this.taxAmount = BigDecimal.ZERO;
        this.amountUsd = amount.toUsd(usdRate).getAmount();
    }

    // ========== 静态工厂方法：生产地域入口 ==========

    /**
     * 获取含税金额
     * <p>
     * 规则：含税金额 = 不含税金额 + 税额
     * </p>
     */
    public BigDecimal getAmountWithTax() {
        return amount.getAmount().add(taxAmount);
    }

    /**
     * 获取不含税金额
     * <p>
     * 规则：amount字段保存不含税金额（原币）
     * </p>
     */
    public BigDecimal getAmountWithoutTax() {
        return amount.getAmount();
    }

}
