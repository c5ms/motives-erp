package com.motiveschina.erp.domain.common.fabric;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.customer.CustomerContact;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "common_fabric")
@Getter
@Setter
public class Fabric extends AbstractDomainRoot {


    /**
     * 面料大分类名称
     */
    @Column(name = "fabric_classify_name",nullable = false, unique = true)
    private String fabricClassifyName;


    /**
     * 面料小类明细
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "fabric")
    private List<FabricItem> fabricItems = Lists.newArrayList();

}
