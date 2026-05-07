package com.motiveschina.erp.domain.sys.style;

import com.motiveschina.erp.domain.core.model.StyleCategory;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "sys_style", uniqueConstraints = {
    @UniqueConstraint(name = "uk_customer_style_season_year", columnNames = {"customer_id", "style_no", "style_season", "style_year"})
})
@Getter
@Setter
@FieldNameConstants
public class Style extends AbstractDomainRoot {

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no", length = 100)
    private String styleNo;

    @Column(name = "style_season", length = 50)
    private String styleSeason;

    @Column(name = "style_year")
    private Integer styleYear;

    @Column(name = "style_name", length = 200)
    private String styleName;

    @Column(name = "garment_unit", length = 20)
    private String garmentUnit;

    @Column(name = "style_description", length = 500)
    private String styleDescription;

    @Column(name = "remark", length = 2000)
    private String remark;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "style_image_file_id")
    private SysFile styleImageFile;

    @Enumerated(EnumType.STRING)
    @Column(name = "style_category", length = 20)
    private StyleCategory styleCategory = StyleCategory.SUIT;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private StyleStatus status = StyleStatus.DRAFT;

    public void enable() {
        this.status = StyleStatus.ENABLED;
    }

    public void disable() {
        this.status = StyleStatus.DISABLED;
    }

    public void submit() {
        this.status = StyleStatus.ENABLED;
    }
}
