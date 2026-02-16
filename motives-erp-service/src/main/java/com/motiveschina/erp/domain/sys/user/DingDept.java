package com.motiveschina.erp.domain.sys.user;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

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
     * 对应钉钉部门父ID
     */
    @Column(name = "parent_id")
    private Long parentId;


    public static DingDept system() {
        var dept = new DingDept();
        dept.setDeptId(SYSTEM_UDEPT_ID);
        dept.setName("<UNK>");
        return dept;
    }
}
