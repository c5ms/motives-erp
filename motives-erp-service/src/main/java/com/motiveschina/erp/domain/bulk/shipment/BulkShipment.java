package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Table(name = "bulk_shipment")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipment extends AbstractDomainRoot {

    /**
     * 出货单编号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "shipment_no", unique = true, length = 50)
    private No no;

    /**
     * 出货日期
     */
    @Column(name = "shipment_date")
    private LocalDate shipmentDate;

    /**
     * 生产排产ID
     */
    @Column(name = "production_schedule_id")
    private Long productionScheduleId;

    /**
     * 大货订单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id", nullable = false)
    private BulkOrder bulkOrder;

    /**
     * 客户信息
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * 加工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    /**
     * 单价
     */
    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    /**
     * 总数量
     */
    @Column(name = "total_quantity", nullable = false)
    private Integer totalQuantity = 0;

    /**
     * 总金额
     */
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    /**
     * 币种
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 备注
     */
    @Column(name = "remark", length = 1000)
    private String remark;

    /**
     * 出运项目
     */
    @OneToMany(mappedBy = "bulkShipment", cascade = CascadeType.ALL)
    private List<BulkShipmentItem> items = new ArrayList<>();

    public void tidy() {
        this.totalQuantity = this.items.stream().mapToInt(BulkShipmentItem::getQuantity).sum();
        this.totalAmount = this.unitPrice.multiply(BigDecimal.valueOf(totalQuantity));
    }

    public Optional<BulkShipmentItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return this.items.stream()
            .filter(item -> Objects.equals(item.getId(), itemId))
            .findFirst();
    }

}
