package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleStatus;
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
@Table(name = "factory_material_receipt")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialReceipt extends AbstractDomainRoot {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @Column(name = "receipt_date", nullable = false)
    private LocalDate receiptDate;

    @Column(name = "receiver", length = 100)
    private String receiver;

    @Column(name = "remark", length = 500)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FactoryMaterialReceiptStatus status = FactoryMaterialReceiptStatus.DRAFT;

    @OneToMany(mappedBy = "receipt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FactoryMaterialReceiptItem> items = new ArrayList<>();

    public static FactoryMaterialReceipt create(Factory factory, LocalDate receiptDate) {
        var receipt = new FactoryMaterialReceipt();
        receipt.factory = factory;
        receipt.receiptDate = receiptDate;
        return receipt;
    }

    public FactoryMaterialReceipt setNo(No no) {
        this.no = no;
        return this;
    }

    public FactoryMaterialReceipt setReceiver(String receiver) {
        this.receiver = receiver;
        return this;
    }

    public FactoryMaterialReceipt setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public void submit() {
        AssertionUtils.must(this.status == FactoryMaterialReceiptStatus.DRAFT || this.status == FactoryMaterialReceiptStatus.REVOKED, "工厂收料单状态无效");
        AssertionUtils.must(isCompleted(), "收料单信息不完整");
        this.status = FactoryMaterialReceiptStatus.EFFECTIVE;
    }

    public boolean isCompleted() {
        return this.factory != null
               && this.items != null && !this.items.isEmpty();
    }

    public void revoke() {
        AssertionUtils.must(this.status == FactoryMaterialReceiptStatus.EFFECTIVE, "工厂收料单状态无效");
        this.status = FactoryMaterialReceiptStatus.REVOKED;
    }

    public boolean canDelete() {
        return this.status == FactoryMaterialReceiptStatus.DRAFT || this.status == FactoryMaterialReceiptStatus.REVOKED;
    }

    public void addItemsFromSchedules(List<MaterialSchedule> schedules) {
        AssertionUtils.must(this.status == FactoryMaterialReceiptStatus.DRAFT || this.status == FactoryMaterialReceiptStatus.REVOKED, "工厂收料单状态无效");
        if (CollectionUtils.isEmpty(schedules)) {
            return;
        }

        var existingScheduleIds = this.items.stream()
            .map(FactoryMaterialReceiptItem::getScheduleId)
            .collect(Collectors.toSet());

        var newItems = new ArrayList<FactoryMaterialReceiptItem>();
        for (MaterialSchedule schedule : schedules) {
            if (existingScheduleIds.contains(schedule.getId())) {
                continue;
            }

            AssertionUtils.must(schedule.getStatus() == MaterialScheduleStatus.CONTRACT_EFFECTIVE, "只有签了合同的物料采购计划才可以收料");
            AssertionUtils.must(schedule.getReceiveFactory() != null && Objects.equals(schedule.getReceiveFactory().getId(), this.factory.getId()), "物料采购计划的接收工厂与收料单工厂不一致");

            var item = FactoryMaterialReceiptItem.create(this, schedule);
            newItems.add(item);
        }

        this.items.addAll(newItems);
    }

    public void removeItem(Long itemId) {
        AssertionUtils.must(this.status == FactoryMaterialReceiptStatus.DRAFT || this.status == FactoryMaterialReceiptStatus.REVOKED, "工厂收料单状态无效");
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> this.items.remove(i));
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.items);
    }

}
