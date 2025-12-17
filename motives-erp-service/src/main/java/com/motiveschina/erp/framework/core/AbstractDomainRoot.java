package com.motiveschina.erp.framework.core;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 领域聚合根，所有聚合根的基类
 * 注意：只有领域模型的聚合根才会继承这个类
 */
@Getter
@Setter
@FieldNameConstants
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AbstractDomainRoot implements Persistable<Long>, DomainRoot {

    private transient final @Transient List<DomainEvent> domainEvents = new ArrayList<>();

    @Id
    @Column(name = "id", unique = true, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "version")
    private Long version;

    @CreatedBy
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "create_by", updatable = false, nullable = false)
    private Long createBy;

    @CreatedDate
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "create_at", updatable = false, nullable = false)
    private LocalDateTime createAt;

    @LastModifiedBy
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "update_by")
    private Long updateBy;

    @LastModifiedDate
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "update_at")
    private LocalDateTime updateAt;

    @Override
    public boolean isNew() {
        return null == getId();
    }

    @Override
    public String bizType() {
        var clazz = this.getClass();
        var table = clazz.getAnnotation(Table.class);
        if (null == table) {
            return clazz.getSimpleName();
        }
        return StringUtils.firstNonBlank(table.name(), clazz.getSimpleName());
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        AbstractDomainRoot that = (AbstractDomainRoot) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
