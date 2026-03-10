// 简单模式：实体类模板
// 参考：Customer.java
package com.motiveschina.erp.domain.sys.partner;

import com.motiveschina.erp.framework.DomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "customer")
@Getter
@Setter
public class Customer extends AbstractDomainRoot {
    
    @Column(length = 64, unique = true)
    private String code;
    
    @Column(length = 200, nullable = false)
    private String name;
    
    @Column(length = 100)
    private String shortName;
    
    @Column(length = 50)
    private String country;
    
    @Column(length = 50)
    private String phone;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 32, nullable = false)
    private PartnerStatus status = PartnerStatus.DRAFT;
    
    // 领域方法：只做 tidy、find、remove、createXxx
    // 不写 submit/canXxx
    
    public boolean isActive() {
        return this.status == PartnerStatus.ENABLED;
    }
}
