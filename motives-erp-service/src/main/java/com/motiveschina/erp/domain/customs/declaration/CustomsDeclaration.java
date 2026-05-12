package com.motiveschina.erp.domain.customs.declaration;

import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.core.model.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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

@Table(name = "customs_declaration")
@Entity
@Getter
@Setter
@FieldNameConstants
public class CustomsDeclaration extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private DeliveryGoodType goodType = DeliveryGoodType.BULK;

    @Enumerated(EnumType.STRING)
    @Column(name = "trade_mode", length = 30)
    private DeliveryTradeMode tradeMode = DeliveryTradeMode.EXPORT;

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

    @OneToMany(mappedBy = "customsDeclaration", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomsDeclarationFile> files = new ArrayList<>();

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
    private CustomsDeclarationStatus status = CustomsDeclarationStatus.DRAFT;

    public void submit() {
        AssertionUtils.must(this.status == CustomsDeclarationStatus.DRAFT, "仅草稿可提交");
        AssertionUtils.must(this.portOfLoading != null, "起运港必填");
        AssertionUtils.must(this.portOfDestination != null, "目的港必填");
        this.status = CustomsDeclarationStatus.EFFECTIVE;
    }

    public void updateFromRequests(Collection<DeliveryRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            this.totalGrossWeight = BigDecimal.ZERO;
            this.totalNetWeight = BigDecimal.ZERO;
            this.totalCarton = 0;
            this.totalVolume = BigDecimal.ZERO;
            this.totalValue = BigDecimal.ZERO;
            this.totalContainerQuantity = 0;
            this.invoiceNos = new ArrayList<>();
            return;
        }
        this.totalGrossWeight = requests.stream()
            .map(DeliveryRequest::getTotalGrossWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalNetWeight = requests.stream()
            .map(DeliveryRequest::getTotalNetWeight)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalCarton = requests.stream()
            .map(DeliveryRequest::getTotalCarton)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
        this.totalVolume = requests.stream()
            .map(DeliveryRequest::getTotalVolume)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalValue = requests.stream()
            .map(DeliveryRequest::getTotalValue)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalContainerQuantity = requests.stream()
            .map(DeliveryRequest::getContainerQuantity)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
        this.invoiceNos = requests.stream()
            .map(DeliveryRequest::getInvoiceNos)
            .filter(Objects::nonNull)
            .flatMap(List::stream)
            .map(String::trim)
            .filter(s -> !s.isBlank())
            .distinct()
            .sorted()
            .toList();
    }
}