package com.motiveschina.erp.domain.common.user;

import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ding_user")
@Getter
@Setter
@FieldNameConstants
public class DingUser implements CurrentUser {

    @Id
    @Column(name = "id", unique = true, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /**
     * 钉钉用户id
     */
    @Column(name = "user_id")
    private String userId;

    /**
     * 钉钉union Id
     */
    @Column(name = "union_id")
    private String unionId;

    /**
     * 钉钉用户工号
     */
    @Column(name = "job_number")
    private String jobNumber;

    /**
     * 入职时间
     */
    @Column(name = "hire_date")
    private LocalDate hiredDate;

    /**
     * 姓名
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    /**
     * 头像
     */
    private String avatar;
    /**
     * 邮箱
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 手机号
     */
    @Column(name = "mobile", length = 20)
    private String mobile;
    /**
     * 座机
     */
    @Column(name = "telephone", length = 20)
    private String telephone;

    /**
     * 主部门ID
     */
    @Column(name = "dept_id")
    private long deptId;

    /**
     * 1级部门
     */
    @Column(name = "level1_dept", length = 100)
    private String level1Dept;

    /**
     * 2级部门
     */
    @Column(name = "level2_dept", length = 100)
    private String level2Dept;

    /**
     * 3级部门
     */
    @Column(name = "level3_dept", length = 100)
    private String level3Dept;

    /**
     * 部门主管
     */
    @Column(name = "dept_manager", length = 100)
    private String deptManager;

    /**
     * 直属主管
     */
    @Column(name = "direct_supervisor", length = 100)
    private String directSupervisor;

    /**
     * 直属主管ID
     */
    @Column(name = "direct_supervisor_id", length = 50)
    private String directSupervisorId;

    /**
     * 职位
     */
    @Column(name = "position", length = 100)
    private String position;

    /**
     * 办公地点
     */
    @Column(name = "office_location", length = 200)
    private String officeLocation;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;


    /**
     * 小号
     */
    @Column(name = "alias", length = 50)
    private String alias;

    /**
     * 是否启用
     */
    @Column(name = "active", nullable = false)
    private Boolean active = true;
    /**
     * 最后登录时间
     */
    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    /**
     * 用户角色列表（JSON格式存储）
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "roles", columnDefinition = "TEXT")
    private List<String> roles = new ArrayList<>();

    public static DingUser system() {
        DingUser system = new DingUser();
        system.setActive(true);
        system.setName("系统");
        system.setRoles(List.of("ROLE_ADMIN"));
        system.setId(-1L);
        system.setUserId("-1");
        return system;
    }

}
