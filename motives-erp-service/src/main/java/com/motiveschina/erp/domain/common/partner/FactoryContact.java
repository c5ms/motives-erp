package com.motiveschina.erp.domain.common.partner;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "basic_factory_contact")
public class FactoryContact extends AbstractContact {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id",nullable = false)
    private Factory factory;


}
