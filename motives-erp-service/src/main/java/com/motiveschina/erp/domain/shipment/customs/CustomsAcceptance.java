package com.motiveschina.erp.domain.shipment.customs;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.CustomsType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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
 * 关务受理
 * <p>
 * 业务定位：船务部门对关务相关业务的处理单据
 */
@Table(name = "customs_acceptance")
@Entity
@Getter
@Setter
@FieldNameConstants
public class CustomsAcceptance extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.BULK;

    // 报关类型
    @Enumerated(EnumType.STRING)
    @Column(name = "customs_type", length = 30)
    private CustomsType customsType = CustomsType.EXPORT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private Company buyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    private Company seller;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Column(name = "port_of_loading", length = 100)
    private String portOfLoading;

    @Column(name = "port_of_destination", length = 100)
    private String portOfDestination;

    @Type(JsonType.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    @OneToMany(mappedBy = "customsAcceptance", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomsAcceptanceFile> files = new ArrayList<>();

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

    @Column(name = "total_container_quantity")
    private Integer totalContainerQuantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private CustomsAcceptanceStatus status = CustomsAcceptanceStatus.DRAFT;

    public void submit() {
        AssertionUtils.must(this.status == CustomsAcceptanceStatus.DRAFT, "仅草稿可提交");
        AssertionUtils.must(this.portOfLoading != null, "起运港必填");
        AssertionUtils.must(this.portOfDestination != null, "目的港必填");
        this.status = CustomsAcceptanceStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == CustomsAcceptanceStatus.EFFECTIVE, "仅生效状态可撤销");
        this.status = CustomsAcceptanceStatus.DRAFT;
    }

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
            .map(AmountUtil::roundMoney)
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
}
