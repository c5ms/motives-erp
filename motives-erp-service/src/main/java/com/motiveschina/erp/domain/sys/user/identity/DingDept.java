package com.motiveschina.erp.domain.sys.user.identity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 钉钉部门实体。
 * 存储从钉钉同步的部门组织结构信息，用于部门管理和用户归属。
 */
@Entity
@Table(name = "sys_ding_dept")
@Getter
@Setter
@FieldNameConstants
public class DingDept {

    public static final Long SYSTEM_UDEPT_ID = -1L;

    @Id
    @Column(name = "id", unique = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /**
     * 部门名称
     */
    @Column(name = "name", length = 100)
    private String name;

    /**
     * 对应钉钉部门ID
     */
    @Column(name = "dept_id")
    private Long deptId;

    /**
     * 对应钉钉部门父ID，用于构建部门层级结构
     */
    @Column(name = "parent_id")
    private Long parentId;

    /**
     * 创建系统默认部门实例
     */
    public static DingDept system() {
        var dept = new DingDept();
        dept.setDeptId(SYSTEM_UDEPT_ID);
        dept.setName("<UNK>");
        return dept;
    }
}