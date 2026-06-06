package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "production_material_return")
@Getter
@Setter
@FieldNameConstants
public class ProductionMaterialReturn extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ProductionMaterialReturnStatus status = ProductionMaterialReturnStatus.PENDING;

    @OneToMany(mappedBy = "returnDoc", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialConsumption> lines = new ArrayList<>();
}
