package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MaterialPurchaseReceiver {

    private Long factoryId;
    private String contactName;
    private String contactPhone;
    private String address;
    private String remark;

    public static MaterialPurchaseReceiver from(MaterialPurchase purchase) {
        if (purchase.getReceiveFactory() == null) {
            return null;
        }
        var factory = purchase.getReceiveFactory();
        var receiver = new MaterialPurchaseReceiver();
        receiver.setFactoryId(factory.getId());
        receiver.setContactName(factory.getWarehouseContact());
        receiver.setContactPhone(factory.getWarehouseContactPhone());
        receiver.setAddress(factory.getAddress());
        receiver.setRemark(null);
        return receiver;
    }

    public MaterialPurchaseReceiver merge(MaterialPurchaseReceiver other) {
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
