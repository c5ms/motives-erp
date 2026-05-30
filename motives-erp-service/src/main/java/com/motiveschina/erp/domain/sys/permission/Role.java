package com.motiveschina.erp.domain.sys.user.permission;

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
 * 功能角色实体。
 * 定义一组功能权限的集合，用于RBAC权限控制。
 * 用户通过关联UserRole获得对应角色的所有权限。
 * <p>
 * 核心概念：
 * - 功能角色是权限的集合，非业务岗位概念
 * - 与PurchasePosition区分：Role管理功能权限，PurchasePosition管理业务职责
 */
@Entity
@Table(name = "sys_role")
@Getter
@Setter
@FieldNameConstants
public class Role extends AbstractDomainRoot {

    /**
     * 角色名称，如"大货订单管理员"、"财务审核员"
     */
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    /**
     * 权限列表，存储权限代码。
     * 使用JSON格式存储，便于灵活配置权限组合。
     */
    @Type(JsonType.class)
    @Column(name = "permissions", columnDefinition = "TEXT")
    private List<String> permissions = new ArrayList<>();
}
