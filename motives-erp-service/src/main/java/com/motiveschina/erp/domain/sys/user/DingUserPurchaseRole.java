package com.motiveschina.erp.domain.sys.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@Entity
@Table(name = "sys_ding_user_purchase_role")
@FieldNameConstants
public class DingUserPurchaseRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "ding_user_id", nullable = false)
    private Long dingUserId;

    @Column(name = "purchase_role_id", nullable = false)
    private Long purchaseRoleId;
}
