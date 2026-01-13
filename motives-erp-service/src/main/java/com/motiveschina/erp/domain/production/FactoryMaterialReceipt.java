package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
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

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "收料单状态无效");
    public static final ErrorCode CANNOT_DELETE = SimpleErrorCode.of("CANNOT_DELETE", "只有草稿状态的收料单可以删除");
    public static final ErrorCode SCHEDULE_NOT_CONTRACT_EFFECTIVE = SimpleErrorCode.of("SCHEDULE_NOT_CONTRACT_EFFECTIVE", "只有签了合同的物料采购计划才可以收料");
    public static final ErrorCode FACTORY_MISMATCH = SimpleErrorCode.of("FACTORY_MISMATCH", "物料采购计划的接收工厂与收料单工厂不一致");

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

    public void addItemsFromSchedules(List<MaterialSchedule> schedules) {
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

            AssertionUtils.must(schedule.getStatus() == MaterialScheduleStatus.CONTRACT_EFFECTIVE, SCHEDULE_NOT_CONTRACT_EFFECTIVE);
            AssertionUtils.must(schedule.getReceiveFactory() != null && Objects.equals(schedule.getReceiveFactory().getId(), this.factory.getId()), FACTORY_MISMATCH);

            var item = FactoryMaterialReceiptItem.create(this, schedule);
            newItems.add(item);
        }

        this.items.addAll(newItems);
    }

    public void removeItem(Long itemId) {
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> this.items.remove(i));
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.items);
    }

}
