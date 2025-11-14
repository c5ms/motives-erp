package com.motiveschina.erp.domain.shared.values;

import com.fasterxml.jackson.annotation.JsonValue;
import com.motiveschina.erp.framework.core.DomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.format.DateTimeFormatter;

@Getter
@Setter
@Embeddable
@EqualsAndHashCode
public class BizData {

    @Column(name = "biz_type")
    private String type;

    @Column(name = "biz_id")
    private Long id;

    public BizData(String type, Long id) {
        this.type = type;
        this.id = id;
    }

    public BizData() {
    }

    public BizData copy() {
        return new BizData(type, id);
    }

    public static BizData of(String bizType, Long bizId) {
        return new BizData(bizType, bizId);
    }

    public static BizData of(DomainRoot entity) {
        return new BizData(entity.bizType(), entity.getId());
    }

    public static boolean is(DomainRoot entity, BizData bizData) {
        return BizData.of(entity).equals(bizData);
    }


    @JsonValue
    @Override
    public String toString() {
        return String.format("%s#%d", type,id);
    }
}
