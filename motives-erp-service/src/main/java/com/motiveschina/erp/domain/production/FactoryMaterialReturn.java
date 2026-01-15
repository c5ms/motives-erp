package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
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
@Table(name = "factory_material_return")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialReturn extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @Column(name = "verify_date", nullable = false)
    private LocalDate verifyDate;

    @Column(name = "verifier", length = 100)
    private String verifier;

    @Column(name = "remark", length = 500)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FactoryMaterialReturnStatus status = FactoryMaterialReturnStatus.DRAFT;

    @OneToMany(mappedBy = "factoryMaterialReturn", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FactoryMaterialReturnItem> items = new ArrayList<>();

    public static FactoryMaterialReturn create(Factory factory, LocalDate verifyDate) {
        var returnSlip = new FactoryMaterialReturn();
        returnSlip.factory = factory;
        returnSlip.verifyDate = verifyDate;
        return returnSlip;
    }

    public FactoryMaterialReturn setNo(No no) {
        this.no = no;
        return this;
    }

    public FactoryMaterialReturn setVerifier(String verifier) {
        this.verifier = verifier;
        return this;
    }

    public FactoryMaterialReturn setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public void submit() {
        AssertionUtils.must(this.status == FactoryMaterialReturnStatus.DRAFT || this.status == FactoryMaterialReturnStatus.REVOKED, "工厂核料单状态无效");
        AssertionUtils.must(isCompleted(), "核料单信息不完整");
        this.status = FactoryMaterialReturnStatus.EFFECTIVE;
    }

    public boolean isCompleted() {
        return this.factory != null
               && this.items != null && !this.items.isEmpty();
    }

    public void revoke() {
        AssertionUtils.must(this.status == FactoryMaterialReturnStatus.EFFECTIVE, "工厂核料单状态无效");
        this.status = FactoryMaterialReturnStatus.REVOKED;
    }

    public boolean canDelete() {
        return this.status == FactoryMaterialReturnStatus.DRAFT || this.status == FactoryMaterialReturnStatus.REVOKED;
    }

    public void addItemsFromInventories(List<Inventory> inventories) {
        AssertionUtils.must(this.status == FactoryMaterialReturnStatus.DRAFT || this.status == FactoryMaterialReturnStatus.REVOKED, "工厂核料单状态无效");
        if (CollectionUtils.isEmpty(inventories)) {
            return;
        }

        var existingInventoryIds = this.items.stream()
            .map(FactoryMaterialReturnItem::getInventoryId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        var newItems = new ArrayList<FactoryMaterialReturnItem>();
        for (Inventory inventory : inventories) {
            if (inventory.getId() == null || existingInventoryIds.contains(inventory.getId())) {
                continue;
            }

            AssertionUtils.must(inventory.getStatus() == InventoryStatus.NORMAL, "只有正常状态的库存才可以核料");
            AssertionUtils.must(inventory.getLocation() != null && inventory.getLocation().getFactory() != null
                && Objects.equals(inventory.getLocation().getFactory().getId(), this.factory.getId()), "库存的工厂与核料单工厂不一致");

            var item = FactoryMaterialReturnItem.create(this, inventory);
            newItems.add(item);
        }

        this.items.addAll(newItems);
    }

    public void removeItem(Long itemId) {
        AssertionUtils.must(this.status == FactoryMaterialReturnStatus.DRAFT || this.status == FactoryMaterialReturnStatus.REVOKED, "工厂核料单状态无效");
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> this.items.remove(i));
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.items);
    }
}
