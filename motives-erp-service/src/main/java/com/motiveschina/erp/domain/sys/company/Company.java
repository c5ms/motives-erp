package com.motiveschina.erp.domain.sys.company;

import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


/**
 * 公司抬头
 * <li> 签订合同的时候用来描述我方是谁，因为公司可能有多个经营主体；</li>
 * <li> 记录费用的时候描述费用承担方，收款方，因为公司可能用多个经营主体来支付/收取费用</li>
 *
 * <p>一个经营主体必然对应一套唯一的公司抬头（交易场景中），管理多个公司抬头，本质就是为每个经营主体维护其专属的对外交易信息</p>
 */
@Entity
@Table(name = "sys_company")
@Getter
@Setter
public class Company extends AbstractDomainRoot {

    @Column(name = "name", length = 200)
    private String name;

    @Column(name = "short_name", length = 100)
    private String shortName;

    @Column(name = "name_en", length = 200)
    private String nameEn;

    // 统一社会信用代码
    @Column(name = "unified_code", length = 100)
    private String unifiedCode;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "address_en", length = 500)
    private String addressEn;

    // 豆包回答： 确定管辖法院，这是最核心作用，一般会在条款里写明，如果有纠纷会在签地点的法院申诉
    // 如果是我司出合同的时候，这个字段会作为默认的签约地点填充，但是用户可以修改。
    @Column(name = "signing_location", length = 200)
    private String signingLocation;

    // ======== 联系信息 ========

    // 电话
    @Column(name = "phone", length = 50)
    private String phone;

    // 传真
    @Column(name = "fax", length = 50)
    private String fax;

    // 联系人
    @Column(name = "contact_person", length = 100)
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

    /**
     * 地域
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "region", length = 20)
    private Region region = Region.DOMESTIC;

    @Column(name = "display_order")
    private Integer displayOrder = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private CompanyStatus status = CompanyStatus.DRAFT;

    public boolean isDomestic() {
        return this.region == Region.DOMESTIC;
    }

    public boolean isOverseas() {
        return this.region == Region.OVERSEAS;
    }

    public Boolean getIsOverseas() {
        return this.region == Region.OVERSEAS;
    }

    public void enable() {
        AssertionUtils.must(this.status == CompanyStatus.DISABLED, "公司状态无效");
        this.status = CompanyStatus.ENABLED;
    }

    public void disable() {
        AssertionUtils.must(this.status == CompanyStatus.ENABLED, "公司状态无效");
        this.status = CompanyStatus.DISABLED;
    }

    public void submit() {
        AssertionUtils.must(this.status == CompanyStatus.DRAFT, "公司状态无效");
        this.status = CompanyStatus.ENABLED;
    }

}
