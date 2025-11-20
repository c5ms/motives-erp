package com.motiveschina.erp.domain.common.partner;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 联系人抽象基类，包含所有联系人的通用字段
 */
@Getter
@Setter
@MappedSuperclass
public abstract class AbstractContact {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    /**
     *  备注
     */
    @Column(name = "remark", length = 100)
    private String remark;

}
