package com.motiveschina.erp.domain.sys.user;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户实体。
 * 存储用户身份信息，包括基本信息、联系方式、部门归属等。
 * 用于身份认证和用户管理。
 */
@Entity
@Table(name = "sys_user")
@Getter
@Setter
@FieldNameConstants
public class User {

    @Id
    @Column(name = "id", unique = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /**
     * 钉钉用户ID（用于钉钉认证和同步）
     */
    @Column(name = "ding_user_id")
    private String dingUserId;

    /**
     * 钉钉Union ID（用于跨应用识别）
     */
    @Column(name = "ding_union_id")
    private String dingUnionId;

    /**
     * 用户工号
     */
    @Column(name = "job_number")
    private String jobNumber;

    /**
     * 入职时间
     */
    @Column(name = "hire_date")
    private LocalDate hiredDate;

    /**
     * 用户姓名
     */
    @Column(name = "name", length = 100)
    private String name;

    /**
     * 用户头像URL
     */
    private String avatar;

    /**
     * 用户邮箱
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 用户手机号
     */
    @Column(name = "mobile", length = 20)
    private String mobile;

    /**
     * 用户座机号
     */
    @Column(name = "telephone", length = 20)
    private String telephone;

    /**
     * 主部门ID（关联部门）
     */
    @Column(name = "ding_dept_id")
    private long dingDeptId;

    /**
     * 用户的所有钉钉部门ID（包括主部门+兼职部门）
     */
    @Type(JsonType.class)
    @Column(name = "ding_dept_ids", columnDefinition = "TEXT")
    private List<Long> dingDeptIds = new ArrayList<>();

    /**
     * 用户是否启用，禁用用户无法登录系统
     */
    @Column(name = "active")
    private Boolean active = true;

    /**
     * 最后登录时间
     */
    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;
}
