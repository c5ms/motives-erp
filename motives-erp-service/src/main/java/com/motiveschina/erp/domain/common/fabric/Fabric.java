package com.motiveschina.erp.domain.common.fabric;

import com.motiveschina.erp.domain.basic.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "common_fabric")
@Getter
@Setter
public class Fabric extends AbstractDomainRoot {


}
