package com.motiveschina.erp.domain.financial.cost;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.domain.sys.partner.ThirdCompany;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.DeliveryGoodType;
import com.motiveschina.erp.domain.shared.model.BusinessMode;
import com.motiveschina.erp.domain.shared.model.TradeTerm;
import com.motiveschina.erp.domain.shared.model.OwnerType;
import com.motiveschina.erp.domain.shared.model.CounterpartyType;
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
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>最小原子化：财务视角不可再拆分的成本统计单元</li>
 *   <li>粒度：公司 + 供应商/工厂 + 币种 + 成本类型</li>
 *   <li>用途：财务报表查询、成本分析、利润分析</li>
 * </ul>
 *
 * <h3>成本类型说明</h3>
 * <ul>
 *   <li>FABRIC_RAW/ACCESSORY_RAW：物料原始成本</li>
 *   <li>FABRIC_MARKUP/ACCESSORY_MARKUP：物料加价成本（内部流转）</li>
 *   <li>PROCESSING_RAW/PROCESSING_MARKUP：加工费原始成本/加价成本</li>
 *   <li>SHIPPING：船务费（goodType 区分 BULK/MATERIAL）</li>
 *   <li>TAX：税金（报关税）</li>
 *   <li>COMMISSION：佣金</li>
 *   <li>INSPECTION：检品费</li>
 *   <li>OTHER：其他费用</li>
 * </ul>
 *
 * <h3>维度说明</h3>
 * <ul>
 *   <li>归属维度：ownerType + ownerCompany/ownerFactory</li>
 *   <li>交易对手维度：counterpartyType + 对应实体</li>
 *   <li>内部流转：isInternal 标记主体间流转成本</li>
 * </ul>
 *
 * <h3>视角查询示例</h3>
 * <ul>
 *   <li>国内主体成本统计：WHERE ownerCompany=X GROUP BY costType</li>
 *   <li>集团视角外部成本：WHERE isInternal=false</li>
 *   <li>供应商成本分析：WHERE counterpartySupplier=X</li>
 * </ul>
 */
@Table(name = "shipment_cost_ledger")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ShipmentCostLedger extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    private BulkShipment shipment;

    // ====== 归属维度（类型+多外键实体关联）======

    @Enumerated(EnumType.STRING)
    @Column(name = "owner_type", length = 20)
    private OwnerType ownerType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_company_id")
    private Company ownerCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_factory_id")
    private Factory ownerFactory;

    // 冗余字段（性能优化）：用于快速查询国内/国外主体
    @Column(name = "is_overseas")
    private Boolean isOverseas;

    // ====== 交易对手维度（类型+多外键实体关联）======

    @Enumerated(EnumType.STRING)
    @Column(name = "counterparty_type", length = 20)
    private CounterpartyType counterpartyType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_company_id")
    private Company counterpartyCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_supplier_id")
    private Supplier counterpartySupplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_factory_id")
    private Factory counterpartyFactory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_forwarder_id")
    private Forwarder counterpartyForwarder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_third_company_id")
    private ThirdCompany counterpartyThirdCompany;

    // ====== 内部流转标记 ======

    @Column(name = "is_internal")
    private Boolean isInternal;

    // ====== 成本分类维度 ======

    @Enumerated(EnumType.STRING)
    @Column(name = "cost_type", length = 30)
    private ShipmentCostLedgerType costType;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 20)
    private ShipmentCostFeeType feeType;

    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private DeliveryGoodType goodType;

    // ====== 业务维度 ======

    @Enumerated(EnumType.STRING)
    @Column(name = "business_mode", length = 30)
    private BusinessMode businessMode;

    // todo rename into incoterms
    @Enumerated(EnumType.STRING)
    @Column(name = "trade_term", length = 10)
    private TradeTerm tradeTerm;

    // ====== 金额维度 ======

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount;

    @Column(name = "amount_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amountUsd;

    @Column(name = "amount_rmb_without_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amountRmbWithoutTax;

    @Column(name = "amount_rmb_with_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amountRmbWithTax;

    // ====== 数量与时间维度 ======

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "cost_date")
    private LocalDate costDate;

}
