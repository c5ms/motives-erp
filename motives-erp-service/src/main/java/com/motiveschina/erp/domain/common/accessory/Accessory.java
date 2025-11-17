package com.motiveschina.erp.domain.common.accessory;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "common_accessory")
@Getter
@Setter
public class Accessory extends AbstractDomainRoot {


}
