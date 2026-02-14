package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseStatus;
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
@Table(name = "production_material_receipt")
@Getter
@Setter
@FieldNameConstants
public class ProductionMaterialReceipt extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ProductionMaterialReceiptStatus status = ProductionMaterialReceiptStatus.DRAFT;

    @OneToMany(mappedBy = "receipt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionMaterialReceiptItem> items = new ArrayList<>();

    public static ProductionMaterialReceipt create(LocalDate receiveDate) {
        var receipt = new ProductionMaterialReceipt();
        receipt.receiveDate = receiveDate;
        return receipt;
    }

    public ProductionMaterialReceipt setNo(No no) {
        this.no = no;
        return this;
    }

    public ProductionMaterialReceipt setFactory(Factory factory) {
        this.factory = factory;
        return this;
    }

    public ProductionMaterialReceipt setSupplier(Supplier supplier) {
        this.supplier = supplier;
        return this;
    }

    public ProductionMaterialReceipt setMaterialCategory(MaterialCategory materialCategory) {
        this.materialCategory = materialCategory;
        return this;
    }

    public ProductionMaterialReceipt setReceiver(String receiver) {
        this.receiver = receiver;
        return this;
    }

    public ProductionMaterialReceipt setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public void submit() {
        AssertionUtils.must(this.status == ProductionMaterialReceiptStatus.DRAFT || this.status == ProductionMaterialReceiptStatus.CANCELED, "收料单状态无效");
        AssertionUtils.must(isCompleted(), "收料单信息不完整");
        this.status = ProductionMaterialReceiptStatus.EFFECTIVE;
    }

    public boolean isCompleted() {
        if (this.factory == null || this.receiveDate == null) {
            return false;
        }
        return this.supplier != null && this.materialCategory != null && this.items != null && !this.items.isEmpty();
    }

    public void revoke() {
        AssertionUtils.must(this.status == ProductionMaterialReceiptStatus.EFFECTIVE, "收料单状态无效");
        this.status = ProductionMaterialReceiptStatus.CANCELED;
    }

    public boolean canDelete() {
        return this.status == ProductionMaterialReceiptStatus.DRAFT || this.status == ProductionMaterialReceiptStatus.CANCELED;
    }

    public void addItems(List<MaterialPurchase> purchases) {
        AssertionUtils.must(this.status == ProductionMaterialReceiptStatus.DRAFT || this.status == ProductionMaterialReceiptStatus.CANCELED, "收料单状态无效");
        if (CollectionUtils.isEmpty(purchases)) {
            return;
        }

        var existingPurchaseIds = this.items.stream()
            .map(ProductionMaterialReceiptItem::getPurchaseId)
            .collect(Collectors.toSet());

        var newItems = new ArrayList<ProductionMaterialReceiptItem>();
        for (MaterialPurchase purchase : purchases) {
            if (existingPurchaseIds.contains(purchase.getId())) {
                continue;
            }

            AssertionUtils.must(purchase.getStatus() == MaterialPurchaseStatus.CONTRACT_EFFECTIVE, "只有签了合同的物料采购计划才可以收料");
            AssertionUtils.must(purchase.getReceiveFactory() != null && Objects.equals(purchase.getReceiveFactory().getId(), this.factory.getId()), "物料采购计划的接收工厂与收料单工厂不一致");
            AssertionUtils.must(this.supplier != null && purchase.getSupplier() != null && Objects.equals(purchase.getSupplier().getId(), this.supplier.getId()), "物料采购计划的供应商与收料单供应商不一致");
            AssertionUtils.must(this.materialCategory != null && purchase.getMaterialCategory() == this.materialCategory, "物料采购计划的物料类型与收料单物料类型不一致");

            var item = ProductionMaterialReceiptItem.create(this, purchase);
            newItems.add(item);
        }

        this.items.addAll(newItems);
    }

    public void removeItem(Long itemId) {
        AssertionUtils.must(this.status == ProductionMaterialReceiptStatus.DRAFT || this.status == ProductionMaterialReceiptStatus.CANCELED, "收料单状态无效");
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> this.items.remove(i));
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.items);
    }
}
