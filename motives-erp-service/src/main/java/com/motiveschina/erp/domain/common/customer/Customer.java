package com.motiveschina.erp.domain.common.customer;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
//@Table(name = "basic_customer")
@FieldNameConstants
public class Customer  {









//    // 客户特有字段
//    @Column(name = "insured")
//    private Boolean insured; // 是否投保，如: true (是), false (否)
//
//    @Column(name = "buyer_code", length = 50)
//    private String buyerCode; // 中信保买方代码，如: "GBR/318962", "DEU/238932"
//
//    @Column(name = "credit_limit")
//    private Double creditLimit; // 中信保生效额度，如: 3000000.0 (SLATER'S MENSWEAR)
//
//    @Column(name = "insured_ratio")
//    private Double insuredRatio; // 投保比例，如: 1.0 (100%), 0.5 (50%)
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "status", length = 20)
//    private PartnerStatus status = PartnerStatus.DRAFT; // 客户状态
//
//    @Column(name = "is_deleted")
//    private boolean deleted = false; // 删除标志
//
//    // 关联实体
//    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "customer")
//    private List<CustomerContact> contacts = new ArrayList<>();


}
