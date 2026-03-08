package com.motiveschina.erp.domain.sys.user;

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

@Entity
@Table(name = "sys_role")
@Getter
@Setter
@FieldNameConstants
public class Role extends AbstractDomainRoot {

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Type(JsonType.class)
    @Column(name = "permissions", columnDefinition = "TEXT")
    private List<String> permissions = new ArrayList<>();
}
