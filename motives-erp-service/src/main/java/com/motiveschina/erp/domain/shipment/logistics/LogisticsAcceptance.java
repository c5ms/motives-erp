package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.CustomsType;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AmountUtil;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * 物流受理
 * <p>
 * 业务定位：船务部门对物流处理的单据
 */
@Table(name = "logistics_acceptance")
@Entity
@Getter
@Setter
@FieldNameConstants
public class LogisticsAcceptance extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 货物类型
    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.BULK;

    // 报关类型
    @Enumerated(EnumType.STRING)
    @Column(name = "customs_type", length = 30)
    private CustomsType customsType = CustomsType.EXPORT;

    // 关联客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 买方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private Company buyer;

    // 卖方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sellers_id")
    private Company sellers;


    @Column(name = "currency", length = 20)
    private String currency;

    //todo 预算费用的总计
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    @Column(name = "total_boxes")
    private Integer totalCarton;

    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    @Column(name = "total_value", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalValue;

    // 集装箱数量
    @Column(name = "total_container_quantity")
    private Integer totalContainerQuantity;

    @Type(JsonType.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    @OneToMany(mappedBy = "logisticsAcceptance", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LogisticsFee> fees = new ArrayList<>();

    // 运输成本分摊方式
    @Enumerated(EnumType.STRING)
    @Column(name = "fee_allocation_method", length = 30)
    private FeeAllocationMethod feeAllocationMethod = FeeAllocationMethod.VOLUME;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private LogisticsAcceptanceStatus status = LogisticsAcceptanceStatus.DRAFT;

    public void updateFromRequests(Collection<ShipmentOrder> shipmentOrders) {
        if (shipmentOrders == null || shipmentOrders.isEmpty()) {
            this.totalGrossWeight = BigDecimal.ZERO;
            this.totalNetWeight = BigDecimal.ZERO;
            this.totalCarton = 0;
            this.totalVolume = BigDecimal.ZERO;
            this.totalValue = BigDecimal.ZERO;
            this.totalContainerQuantity = 0;
            this.invoiceNos = new ArrayList<>();
            return;
        }
        this.totalGrossWeight = shipmentOrders.stream()
            .map(ShipmentOrder::getTotalGrossWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalNetWeight = shipmentOrders.stream()
            .map(ShipmentOrder::getTotalNetWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalCarton = shipmentOrders.stream()
            .map(ShipmentOrder::getTotalCarton)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
        this.totalVolume = shipmentOrders.stream()
            .map(ShipmentOrder::getTotalVolume)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalValue = shipmentOrders.stream()
            .map(ShipmentOrder::getTotalValue)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalContainerQuantity = shipmentOrders.stream()
            .map(ShipmentOrder::getContainerQuantity)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
        this.invoiceNos = shipmentOrders.stream()
            .map(ShipmentOrder::getInvoiceNos)
            .filter(Objects::nonNull)
            .flatMap(List::stream)
            .map(String::trim)
            .filter(s -> !s.isBlank())
            .distinct()
            .sorted()
            .toList();
    }

    public BigDecimal getTotalExpectedFeeAmount() {
        return this.fees.stream()
            .map(LogisticsFee::getExpectedAmount)
            .filter(Objects::nonNull)
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
