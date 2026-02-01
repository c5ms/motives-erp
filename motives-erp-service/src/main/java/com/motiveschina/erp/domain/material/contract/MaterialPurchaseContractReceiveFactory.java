package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;


@Entity
@Table(name = "material_purchase_contract_receive_factory")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseContractReceiveFactory extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id")
    private MaterialPurchaseContract materialPurchaseContract;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    @Column(name = "contact_name", length = 100)
    private String contactName;

    @Column(name = "contact_phone", length = 50)
    private String contactPhone;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "remark", length = 500)
    private String remark;

    public static MaterialPurchaseContractReceiveFactory from(MaterialPurchaseContract contract, MaterialPurchase purchase) {
        if (purchase.getReceiveFactory() == null) {
            return null;
        }
        var receiveFactory = new MaterialPurchaseContractReceiveFactory();
        receiveFactory.setMaterialPurchaseContract(contract);
        receiveFactory.setFactory(purchase.getReceiveFactory());
        var factory = purchase.getReceiveFactory();
        receiveFactory.setContactName(factory.getWarehouseContact());
        receiveFactory.setContactPhone(factory.getWarehouseContactPhone());
        receiveFactory.setAddress(factory.getAddress());
        receiveFactory.setRemark(null);
        return receiveFactory;
    }


    public MaterialPurchaseContractReceiveFactory merge(MaterialPurchaseContractReceiveFactory other) {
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
