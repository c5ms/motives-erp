package com.motiveschina.erp.domain.sys.group;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;

/**
 * 用户系统内组织架构关联实体。
 * 用于关联用户和系统内组织架构，控制用户可访问的部门数据范围。
 */
@Entity
@Table(name = "sys_user_group")
@Getter
@Setter
@FieldNameConstants
public class UserSystemGroup extends AbstractDomainRoot {

    /**
     * 用户ID（DingUser.id）
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 系统内组织架构ID
     */
    @Column(name = "system_group_id", nullable = false)
    private Long systemGroupId;

    /**
     * 有效起始日期
     * @deprecated 此字段已废弃，将在未来版本中删除
     */
    @Deprecated
    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    /**
     * 有效结束日期（长期授权为空）
     * @deprecated 此字段已废弃，将在未来版本中删除
     */
    @Deprecated
    @Column(name = "valid_to")
    private LocalDate validTo;
}