package com.motiveschina.erp.domain.common.partner;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 供应商联系人信息实体类，存储供应商联系人的具体信息
 */

@Getter
@Setter
@Entity
@Table(name = "com_basic_supplier_contact")
public class SupplierContact extends AbstractContact {


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id",nullable = false)
    private Supplier supplier;
}
