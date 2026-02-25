package com.motiveschina.erp.domain.material.purchase;

import lombok.Data;

import java.io.Serializable;

import com.motiveschina.erp.domain.sys.partner.Factory;

@Data
public class MaterialPurchaseContractReceiver implements Serializable {

    // 工厂 ID
    private Long factoryId;
    // 联系人姓名
    private String contactName;
    // 联系电话
    private String contactPhone;
    // 地址
    private String address;
    // 备注
    private String remark;

    public static MaterialPurchaseContractReceiver create(Factory factory) {
        var receiver = new MaterialPurchaseContractReceiver();
        receiver.setFactoryId(factory.getId());
        receiver.setContactName(factory.getWarehouseContact());
        receiver.setContactPhone(factory.getWarehouseContactPhone());
        receiver.setAddress(factory.getAddress());
        return receiver;
    }


}
