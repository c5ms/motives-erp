package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sys_role")
@Getter
@Setter
@FieldNameConstants
public class Role extends AbstractDomainRoot {

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Convert(converter = StringListConverter.class)
    @Column(name = "permissions", columnDefinition = "TEXT")
    private List<String> permissions = new ArrayList<>();
}
