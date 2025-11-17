package com.motiveschina.erp.domain.common.customer;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "common_customer_contact")
public class CustomerContact {

    //todo 可以考虑延续原逻辑 extends AbstractContact,工厂、供应商都有共同
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;
    /**
     *  联系人姓名
     */
    @Column(name = "contact_name", length = 100)
    private String contactName;
    /**
     *  联系人电话
     */
    @Column(name = "contact_phone", length = 50)
    private String  contactPhone;
    /**
     *  联系人传真
     */
    @Column(name = "contact_fax", length = 50)
    private String contactFax;
    /**
     *  联系人邮箱
     */
    @Column(name = "contact_email", length = 100)
    private String contactEmail;

}
