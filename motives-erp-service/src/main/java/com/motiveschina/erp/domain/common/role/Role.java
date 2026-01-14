package com.motiveschina.erp.domain.common.role;

import com.google.common.collect.Lists;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.core.jpa.LongListConverter;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

@Entity
@Table(name = "sys_role")
@Getter
@Setter
@FieldNameConstants
public class Role extends AbstractDomainRoot {


    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "code", nullable = false, unique = true, length = 100)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RoleStatus status = RoleStatus.DRAFT;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "menu_ids", columnDefinition = "json")
    @Convert(converter = LongListConverter.class)
    private List<Long> menuIds = Lists.newArrayList();

    @Enumerated(EnumType.STRING)
    @Column(name = "data_scope", nullable = false, length = 20)
    private DataScopeType dataScope = DataScopeType.ALL;

}
