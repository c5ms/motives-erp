package com.motiveschina.erp.domain.financial.profit;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.core.model.ProfitType;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.CounterpartyType;
import com.motiveschina.erp.domain.core.model.OwnerType;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 出货利润账
 * <p>
 * 记录出货产生的利润收益（沉淀账目），支持 EXPORT/SALES/MARGIN 三种利润类型
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>EXPORT：出口利润，主体卖给其他主体（公司或加工厂）</li>
 *   <li>SALES：销售利润，直接卖给客户</li>
 *   <li>MARGIN：集团毛利，独立计算，归属主体和交易对手为空</li>
 * </ul>
 *
 * <h3>计算公式</h3>
 * <ul>
 *   <li>公式：利润 = 收入 - 成本</li>
 *   <li>公式：毛利率 = 利润 / 收入 × 100</li>
 *   <li>公式：EXPORT收入 = 出口单价 × 数量</li>
 *   <li>公式：SALES收入 = 出货金额</li>
 *   <li>公式：MARGIN收入 = 最终收汇金额</li>
 * </ul>
 */
@Table(name = "shipment_profit_ledger")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ShipmentProfitLedger extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    private BulkShipment shipment;

    // ====== 归属主体（多外键+type标记）======

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_company_id")
    private Company ownerCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_factory_id")
    private Factory ownerFactory;

    @Enumerated(EnumType.STRING)
    @Column(name = "owner_type", length = 20)
    private OwnerType ownerType;

    @Column(name = "owner_name", length = 100)
    private String ownerName;

    // ====== 交易对手（多外键+type标记）======

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_company_id")
    private Company counterpartyCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_customer_id")
    private Customer counterpartyCustomer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_supplier_id")
    private Supplier counterpartySupplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counterparty_factory_id")
    private Factory counterpartyFactory;

    @Enumerated(EnumType.STRING)
    @Column(name = "counterparty_type", length = 20)
    private CounterpartyType counterpartyType;

    @Column(name = "counterparty_name", length = 100)
    private String counterpartyName;

    // ====== 业务分类 ======

    @Enumerated(EnumType.STRING)
    @Column(name = "profit_type", length = 20)
    private ProfitType profitType;

    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private DeliveryGoodType goodType;

    // ====== 业务模式与来源 ======

    // 从DeliveryRequest继承 用于账目生成和查询过滤
    @Enumerated(EnumType.STRING)
    @Column(name = "business_mode", length = 30)
    private BusinessMode businessMode;

    // 物料独立出口时记录来源订舱ID
    @Column(name = "source_booking_id")
    private Long sourceBookingId;

    // 物料跟随成衣时记录来源成本单ID
    @Column(name = "source_cost_id")
    private Long sourceCostId;

    // 物料利润账关联MaterialShipment 用于撤销时逆向追溯
    @Column(name = "material_shipment_id")
    private Long materialShipmentId;

    // ====== 来源判断方法 ======

    public boolean isFromBooking() {
        return sourceBookingId != null;
    }

    public boolean isFromCost() {
        return sourceCostId != null;
    }

    // ====== 金额数据 ======

    // 收入（美元）
    // EXPORT: 出口单价×数量（adjustedUnitPrice×quantity）
    // SALES: 出货金额
    // MARGIN: 最终收汇金额
    @Column(name = "income_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal incomeUsd = BigDecimal.ZERO;

    // 成本（美元）= 汇总 ShipmentCostLedger
    @Column(name = "cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal costUsd = BigDecimal.ZERO;

    // 毛利（美元）= 收入 - 成本
    @Column(name = "profit_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal profitUsd = BigDecimal.ZERO;

    // 毛利率 = 毛利 / 收入 × 100
    @Column(name = "profit_rate", precision = 5, scale = 2)
    private BigDecimal profitRate = BigDecimal.ZERO;

    // ====== 日期数量 ======

    @Column(name = "profit_date")
    private LocalDate profitDate;

    @Column(name = "quantity")
    private Integer quantity = 0;

    /**
     * 计算利润
     * <p>
     * 公式：利润 = 收入 - 成本
     * 公式：毛利率 = 利润 / 收入 × 100
     * </p>
     */
    public void calculateProfit() {
        if (this.incomeUsd != null && this.incomeUsd.compareTo(BigDecimal.ZERO) > 0) {
            this.profitUsd = this.incomeUsd.subtract(this.costUsd != null ? this.costUsd : BigDecimal.ZERO);
            this.profitRate = this.profitUsd.divide(this.incomeUsd, 4, java.math.RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).setScale(2, java.math.RoundingMode.HALF_UP);
        } else {
            this.profitUsd = BigDecimal.ZERO;
            this.profitRate = BigDecimal.ZERO;
        }
    }
}
