package com.motiveschina.erp.domain.purchase.contract;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.purchase.plan.MaterialSchedule;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;


@Entity
@Table(name = "purchase_contract_receive_factory")
@Getter
@Setter
@FieldNameConstants
public class PurchaseContractReceiveFactory extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id", nullable = false)
    private PurchaseContract purchaseContract;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    @Column(name = "contact_name", length = 100)
    private String contactName;

    @Column(name = "contact_phone", length = 50)
    private String contactPhone;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "remark", length = 500)
    private String remark;

    public static PurchaseContractReceiveFactory fromSchedule(PurchaseContract contract, MaterialSchedule schedule) {
        if (schedule.getReceiveFactory() == null) {
            return null;
        }
        var receiveFactory = new PurchaseContractReceiveFactory();
        receiveFactory.setPurchaseContract(contract);
        receiveFactory.setFactory(schedule.getReceiveFactory());
        var factory = schedule.getReceiveFactory();
        var firstContact = factory.getContacts() != null && !factory.getContacts().isEmpty()
            ? factory.getContacts().get(0)
            : null;
        receiveFactory.setContactName(firstContact != null ? firstContact.getContactName() : null);
        receiveFactory.setContactPhone(firstContact != null ? firstContact.getContactPhone() : null);
        receiveFactory.setAddress(factory.getAddress());
        receiveFactory.setRemark(null);
        return receiveFactory;
    }

    public PurchaseContractReceiveFactory merge(PurchaseContractReceiveFactory other) {
        if (other == null) {
            return this;
        }
        if (this.contactName == null && other.contactName != null) {
            this.contactName = other.contactName;
        }
        if (this.contactPhone == null && other.contactPhone != null) {
            this.contactPhone = other.contactPhone;
        }
        if (this.address == null && other.address != null) {
            this.address = other.address;
        }
        if (this.remark == null && other.remark != null) {
            this.remark = other.remark;
        }
        return this;
    }

}
