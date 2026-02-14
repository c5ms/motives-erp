package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Entity
@Table(name = "material_purchase_receipt")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseReceipt extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @Column(name = "receive_date")
    private LocalDate receiveDate;

    @Column(name = "receiver", length = 100)
    private String receiver;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "contract_id")
    private Long contractId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialPurchaseReceiptStatus status = MaterialPurchaseReceiptStatus.DRAFT;

    @OneToMany(mappedBy = "receipt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseReceiptItem> items = new ArrayList<>();

    public static MaterialPurchaseReceipt create(LocalDate receiveDate) {
        var receipt = new MaterialPurchaseReceipt();
        receipt.receiveDate = receiveDate;
        return receipt;
    }

    public void submit() {
        AssertionUtils.must(this.status == MaterialPurchaseReceiptStatus.DRAFT || this.status == MaterialPurchaseReceiptStatus.CANCELED, "收料单状态无效");
        AssertionUtils.must(isCompleted(), "收料单信息不完整");
        this.status = MaterialPurchaseReceiptStatus.EFFECTIVE;
    }

    public boolean isCompleted() {
        if (this.receiveDate == null) {
            return false;
        }
        return this.supplier != null && this.materialCategory != null && this.items != null && !this.items.isEmpty();
    }

    public void revoke() {
        AssertionUtils.must(this.status == MaterialPurchaseReceiptStatus.EFFECTIVE, "收料单状态无效");
        this.status = MaterialPurchaseReceiptStatus.CANCELED;
    }

    public boolean canDelete() {
        return this.status == MaterialPurchaseReceiptStatus.DRAFT || this.status == MaterialPurchaseReceiptStatus.CANCELED;
    }

    public void addItems(List<MaterialPurchase> purchases) {
        AssertionUtils.must(this.status == MaterialPurchaseReceiptStatus.DRAFT || this.status == MaterialPurchaseReceiptStatus.CANCELED, "收料单状态无效");
        if (CollectionUtils.isEmpty(purchases)) {
            return;
        }

        var existingPurchaseIds = this.items.stream()
            .map(MaterialPurchaseReceiptItem::getPurchaseId)
            .collect(Collectors.toSet());

        var newItems = new ArrayList<MaterialPurchaseReceiptItem>();
        for (MaterialPurchase purchase : purchases) {
            if (existingPurchaseIds.contains(purchase.getId())) {
                continue;
            }

            var item = MaterialPurchaseReceiptItem.create(this, purchase);
            newItems.add(item);
        }

        this.items.addAll(newItems);
    }

    public void removeItem(Long itemId) {
        AssertionUtils.must(this.status == MaterialPurchaseReceiptStatus.DRAFT || this.status == MaterialPurchaseReceiptStatus.CANCELED, "收料单状态无效");
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> this.items.remove(i));
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.items);
    }
}
