package com.motiveschina.erp.domain.purchase.receipt;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.purchase.plan.MaterialSchedule;
import com.motiveschina.erp.domain.purchase.plan.MaterialScheduleStatus;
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
@Table(name = "material_receipt")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialReceipt extends AbstractDomainRoot {

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private MaterialReceiptType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    @Column(name = "receive_address", length = 500)
    private String receiveAddress;

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @Column(name = "receive_date", nullable = false)
    private LocalDate receiveDate;

    @Column(name = "receiver", length = 100)
    private String receiver;

    @Column(name = "remark", length = 500)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialReceiptStatus status = MaterialReceiptStatus.DRAFT;

    @OneToMany(mappedBy = "receipt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialReceiptItem> items = new ArrayList<>();

    public static MaterialReceipt create(MaterialReceiptType type, LocalDate receiveDate) {
        var receipt = new MaterialReceipt();
        receipt.type = type;
        receipt.receiveDate = receiveDate;
        return receipt;
    }

    public MaterialReceipt setNo(No no) {
        this.no = no;
        return this;
    }

    public MaterialReceipt setFactory(Factory factory) {
        this.factory = factory;
        return this;
    }

    public MaterialReceipt setReceiveAddress(String receiveAddress) {
        this.receiveAddress = receiveAddress;
        return this;
    }

    public MaterialReceipt setReceiver(String receiver) {
        this.receiver = receiver;
        return this;
    }

    public MaterialReceipt setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public void submit() {
        AssertionUtils.must(this.status == MaterialReceiptStatus.DRAFT || this.status == MaterialReceiptStatus.REVOKED, "收料单状态无效");
        AssertionUtils.must(isCompleted(), "收料单信息不完整");
        this.status = MaterialReceiptStatus.EFFECTIVE;
    }

    public boolean isCompleted() {
        if (this.type == null || this.receiveDate == null) {
            return false;
        }
        if (this.type == MaterialReceiptType.FACTORY && this.factory == null) {
            return false;
        }
        return this.items != null && !this.items.isEmpty();
    }

    public void revoke() {
        AssertionUtils.must(this.status == MaterialReceiptStatus.EFFECTIVE, "收料单状态无效");
        this.status = MaterialReceiptStatus.REVOKED;
    }

    public boolean canDelete() {
        return this.status == MaterialReceiptStatus.DRAFT || this.status == MaterialReceiptStatus.REVOKED;
    }

    public void addItemsFromSchedules(List<MaterialSchedule> schedules) {
        AssertionUtils.must(this.status == MaterialReceiptStatus.DRAFT || this.status == MaterialReceiptStatus.REVOKED, "收料单状态无效");
        if (CollectionUtils.isEmpty(schedules)) {
            return;
        }

        var existingScheduleIds = this.items.stream()
            .map(MaterialReceiptItem::getScheduleId)
            .collect(Collectors.toSet());

        var newItems = new ArrayList<MaterialReceiptItem>();
        for (MaterialSchedule schedule : schedules) {
            if (existingScheduleIds.contains(schedule.getId())) {
                continue;
            }

            AssertionUtils.must(schedule.getStatus() == MaterialScheduleStatus.CONTRACT_EFFECTIVE, "只有签了合同的物料采购计划才可以收料");
            if (this.type == MaterialReceiptType.FACTORY) {
                AssertionUtils.must(schedule.getReceiveFactory() != null && Objects.equals(schedule.getReceiveFactory().getId(), this.factory.getId()), "物料采购计划的接收工厂与收料单工厂不一致");
            }

            var item = MaterialReceiptItem.create(this, schedule);
            newItems.add(item);
        }

        this.items.addAll(newItems);
    }

    public void removeItem(Long itemId) {
        AssertionUtils.must(this.status == MaterialReceiptStatus.DRAFT || this.status == MaterialReceiptStatus.REVOKED, "收料单状态无效");
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> this.items.remove(i));
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.items);
    }
}
