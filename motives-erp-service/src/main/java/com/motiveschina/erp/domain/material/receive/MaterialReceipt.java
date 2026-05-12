package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.domain.core.model.CompleteStatus;
import com.motiveschina.erp.domain.core.model.InvoiceProgress;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptReceiveStatus;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchasePurpose;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlement;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 采购收料单
 * <p>
 * 记录采购单的实际收料情况，一个采购单可以登记多个收料单。
 * </p>
 */
@Entity
@Table(name = "material_receipt")
@Getter
@Setter
@FieldNameConstants
public class MaterialReceipt extends AbstractDomainRoot {

    // ==================== 继承采购单上下文 ====================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private PurchasePurpose purpose;

    // ==================== 关联实体 ====================

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_settlement_id")
    private PurchaseSettlement purchaseSettlement;

    // ==================== 用户指定字段 ====================

    // 收料人
    @Column(name = "receiver", length = 50)
    private String receiver;

    // 批次日期（前端显示为批次）
    @Column(name = "batch_date")
    private LocalDate batchDate;

    @Column(name = "remark", length = 500)
    private String remark;

    // ==================== 状态字段 ====================

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialReceiptStatus status = MaterialReceiptStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "receive_status", length = 20)
    private MaterialReceiptReceiveStatus receiveStatus = MaterialReceiptReceiveStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "shipment_status", length = 20)
    private CompleteStatus shipmentStatus = CompleteStatus.NA;

    // 是否我司负责运输
    @Column(name = "is_own_transport")
    private Boolean isOwnTransport = false;

    @Column(name = "is_settled")
    private Boolean isSettled = false;

    // 已对应发票金额
    @Column(name = "invoiced_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoicedAmount = BigDecimal.ZERO;

    // 开票状态：未开票、部分开票、全部开票
    @Enumerated(EnumType.STRING)
    @Column(name = "invoice_status", length = 20)
    private InvoiceProgress invoiceStatus = InvoiceProgress.NONE;

    // ==================== 收料明细 ====================

    @OneToMany(mappedBy = "materialReceipt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialBatch> items = new ArrayList<>();

    // ==================== 发货信息 ====================

    @ElementCollection
    @CollectionTable(name = "receipt_delivery_info", joinColumns = @JoinColumn(name = "receipt_id"))
    @AttributeOverrides({
        @AttributeOverride(name = "factoryId", column = @Column(name = "factory_id")),
        @AttributeOverride(name = "deliveryAddress", column = @Column(name = "delivery_address", length = 200)),
        @AttributeOverride(name = "deliveryContact", column = @Column(name = "delivery_contact", length = 50)),
        @AttributeOverride(name = "deliveryPhone", column = @Column(name = "delivery_phone", length = 30))
    })
    private List<MaterialReceiptDelivery> deliveryInfos = new ArrayList<>();

    public void removeItem(Long itemId) {
        AssertionUtils.must(this.status == MaterialReceiptStatus.DRAFT || this.status == MaterialReceiptStatus.CANCELED, "收料单状态无效");
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> this.items.remove(i));
    }

    public Optional<MaterialBatch> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return this.items.stream()
            .filter(item -> item.hasTheSameId(itemId))
            .findFirst();
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.items);
    }

    public void calculateShipmentStatus() {
        if (items == null || items.isEmpty()) {
            this.shipmentStatus = CompleteStatus.NA;
            return;
        }
        if (items.stream().allMatch(item -> item.getShipmentStatus() == CompleteStatus.NA)) {
            this.shipmentStatus = CompleteStatus.NA;
            return;
        }
        if (items.stream().allMatch(item -> item.getShipmentStatus() == CompleteStatus.COMPLETED)) {
            this.shipmentStatus = CompleteStatus.COMPLETED;
            return;
        }
        if (items.stream().allMatch(item -> item.getShipmentStatus() == CompleteStatus.PENDING)) {
            this.shipmentStatus = CompleteStatus.PENDING;
            return;
        }
        this.shipmentStatus = CompleteStatus.ONGOING;
    }
}
