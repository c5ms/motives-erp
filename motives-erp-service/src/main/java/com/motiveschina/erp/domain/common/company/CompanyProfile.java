package com.motiveschina.erp.domain.common.company;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


/**
 * 公司抬头
 * <li> 签订合同的时候用来描述我方是谁，因为公司可能有多个经营主体；</li>
 * <li> 记录费用的时候描述费用承担方，收款方，因为公司可能用多个经营主体来支付/收取费用</li>
 *  todo 我司的联系方式是否需要多个？
 */
@Entity
@Table(name = "company_profile")
@Getter
@Setter
public class CompanyProfile extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    @Column(name = "name_cn", nullable = false, length = 200)
    private String nameCn;

    @Column(name = "name_en", length = 200)
    private String nameEn;

    // 统一社会信用代码
    @Column(name = "unified_code", length = 100)
    private String unifiedCode;

    @Column(name = "address_cn", nullable = false, length = 500)
    private String addressCn;

    @Column(name = "address_en", length = 500)
    private String addressEn;

    // 豆包回答： 确定管辖法院，这是最核心作用，一般会在条款里写明，如果有纠纷会在签地点的法院申诉
    // 如果是我司出合同的时候，这个字段会作为默认的签约地点填充，但是用户可以修改。
    @Column(name = "signing_location", length = 200)
    private String signingLocation;

    // ======== 联系信息 ========

    // 电话
    @Column(name = "phone", nullable = false, length = 50)
    private String phone;

    // 传真
    @Column(name = "fax", length = 50)
    private String fax;

    // 联系人
    @Column(name = "contact_person", nullable = false, length = 100)
    private String contactPerson;

    // 邮箱
    @Column(name = "email", length = 100)
    private String email;

    // ======== 银行信息 ========

    @Column(name = "bank_name", length = 200)
    private String bankName;

    @Column(name = "bank_address", length = 500)
    private String bankAddress;

    // Society for Worldwide Interbank Financial Telecommunication Code，即“环球银行金融电信协会代码”
    // 相当于银行的国际身份证，是国际之间银行的通信地址编码
    @Column(name = "swift_code", length = 50)
    private String swiftCode;

    @Column(name = "bank_account", length = 100)
    private String bankAccount;

    // 是否是默认抬头
    @Column(name = "is_default")
    private Boolean isDefault;

    // 状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CompanyProfileStatus status = CompanyProfileStatus.DRAFT;

    public void asDefault() {
        this.isDefault = true;
    }

    public void asNotDefault() {
        this.isDefault = false;
    }

    public void enable() {
        AssertionUtils.must(this.status == CompanyProfileStatus.DISABLED, INVALID_STATUS);
        this.status = CompanyProfileStatus.ENABLED;
    }

    public void disable() {
        AssertionUtils.must(this.status == CompanyProfileStatus.ENABLED, INVALID_STATUS);
        this.status = CompanyProfileStatus.DISABLED;
    }

    public void submit() {
        AssertionUtils.must(this.status == CompanyProfileStatus.DRAFT, INVALID_STATUS);
        this.status = CompanyProfileStatus.ENABLED;
    }

}
