package com.motiveschina.erp.domain.sys.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Entity
@Table(name = "sys_ding_user_role")
@Getter
@Setter
@FieldNameConstants
public class DingUserRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "ding_user_id", nullable = false)
    private Long dingUserId;

    @Column(name = "role_id", nullable = false)
    private Long roleId;
}
