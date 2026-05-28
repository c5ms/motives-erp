package com.motiveschina.erp.domain.sys.group;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统内组织架构实体。
 * 用于自由组合多个钉钉部门，扩展用户的数据操作权限范围。
 * 用户可在右上角切换当前身份（部门），创建数据时归属当前选择的部门。
 */
@Entity
@Table(name = "sys_group")
@Getter
@Setter
@FieldNameConstants
public class SystemGroup extends AbstractDomainRoot {

    /**
     * 组织架构编号
     */
    @Column(name = "code", length = 50, nullable = false, unique = true)
    private String code;

    /**
     * 组织架构名称
     */
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    /**
     * 包含的钉钉部门ID列表
     */
    @Type(JsonType.class)
    @Column(name = "dept_ids", columnDefinition = "TEXT")
    private List<Long> deptIds = new ArrayList<>();

    /**
     * 创建人ID
     */
    @Column(name = "created_by")
    private Long createdBy;

    /**
     * 是否自动创建
     */
    @Column(name = "auto_created")
    private Boolean autoCreated = false;

    /**
     * 是否启用
     */
    @Column(name = "active")
    private Boolean active = true;
}