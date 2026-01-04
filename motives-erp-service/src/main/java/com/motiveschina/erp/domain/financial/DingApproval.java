package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Entity
@Table(name = "ding_pproval")
@Getter
@Setter
@FieldNameConstants
public class DingApproval extends AbstractDomainRoot {



}
