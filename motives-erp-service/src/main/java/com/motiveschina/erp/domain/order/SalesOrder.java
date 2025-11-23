package com.motiveschina.erp.domain.order;
import com.google.common.collect.Lists;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


@Table(name = "sales_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrder extends AbstractDomainRoot {

    /**
     * 订单编号
     */
    @Column(name = "order_no", unique = true, length = 50)
    private String orderNo;

    /**
     * 订单日期
     */
    @Column(nullable = false, name = "order_date")
    private LocalDate orderDate;

    /**
     * 款号
     */
    //todo 款号==PO号？目前不能唯一，如果用于po概念，因为可能下多个？ 正常款号是本公司的，根据样衣来的设定的款号，po应该再有个客户的外部订单号?
    @Column(nullable = false, length = 50)
    private String styleNo;

    /**
     * 订单类型 内外贸
     */
    @Column(nullable = false, length = 20)
    private SalesOrderType orderType;

    /**
     * 订单样图
     */
    @Column (name = "image", length = 500)
    private String image;

    /**
     * 客户信息
     */
    @Column(name = "customer_id")
    private Long customerId;

    /**
     * 品名
     */
    //todo 个人觉得手填就行
    @Column(name = "product_name", nullable = false, length = 50)
    private String productName;

    /**
     * 主品牌
     */
    //todo 附加字段，非必须，不太重要
    @Column(name = "main_brand", length = 50)
    private String mainBrand;

    /**
     * 单价
     */
    @Column(name = "unit_price",nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    /**
     * 币种 (人民币、美元等)
     */
    @Column(name = "currency", nullable = false, length = 20)
    private String currency;

    /**
     * 首件样交期日期
     */
    @Column (name = "first_sample_delivery_date", nullable = false)
    private LocalDate firstSampleDeliveryDate;

    /**
     * 船样交期日期
     */
    @Column(name = "ship_sample_delivery_date", nullable = false)
    private LocalDate shipSampleDeliveryDate;

    /**
     * 船样数量（可选）
     */
    @Column(name = "ship_sample_quantity")
    private Integer shipSampleQuantity; // 船样数量（可选）

    /**
     * 船样备注（可选）
     */
    @Column(length = 500, name = "ship_sample_remark")
    private String shipSampleRemark; // 船样备注（可选）

    /**
     * 大货交期日期
     */
    @Column(name = "bulk_delivery_date",nullable = false)
    private LocalDate bulkDeliveryDate;

    /**
     * 交货地址
     */
    @Column(name = "delivery_address", length = 500)
    private String deliveryAddress;

    /**
     * 大货尺码（分号分隔，如“S;M”）
     */
    //todo 颜色和尺码考虑字典？还是手输入
    @Convert(converter = StringListConverter.class)
    @Column(name = "bulk_sizes", columnDefinition = "JSON")
    private List<String> bulkSizes;

    /**
     * 大货件数总数（自动合计分色用量）
     */
    @Column(name = "bulk_quantity")
    private Integer bulkQuantity;

    /**
     * 单位（如 件、套）
     */
    @Column (name = "unit")
    private String unit;

    /**
     *  颜色（分号分隔，如“红色;蓝色”）--根据分色明细数据汇总内容颜色字段
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<String> colors;

    /**
     * 季节（如“春”“秋”）
     */
    //todo 枚举还是自定义填写？ 参考丁贝 季节字段，后面跟一个自定义字段再 春 - 001 夏 - 002
    @Column(name="season", length = 50)
    private String season;

    /**
     * 价格条款（如FOB、CIF）
     */
    @Column(name = "price_term", length = 50)
    private String priceTerm;

    /**
     * 结汇方式（如 电汇TT、信用证LC”）
     */
    @Column(length = 50)
    private String settlementMethod;

    /**
     * 产地国（如“中国”）
     */
    //todo 建议删除没什么用感觉
    // 该批批量生产的货物（大货）最终完成全部生产制造工序的国家 / 地区，核心是明确 “货物的生产来源地”，与原材料产地、设计地无关
    @Column(length = 50, name = "origin_country")
    private String originCountry;

    /**
     * 订单备注
     */
    @Column(length = 500)
    private String remark;

    /**
     * 订单状态
     */
    @Column(nullable = false, length = 20)
    private SalesOrderStatus status;

    /**
     * 订单分色分码明细
     */
    //List<SalesOrderColorSizeQty> salesOrderColorSizeQty = Lists.newArrayList();

    /**
     * 面料物料列表
     */
    //List<SalesOrderFabric> salesOrderFabrics = Lists.newArrayList();

    /**
     * 辅料物料列表
     */
    //List<SalesOrderAccessory> salesOrderAccessories = Lists.newArrayList();

    //todo 3.工艺说明（新贝逐条添加、衣厨 直接富文本） 4.成衣尺码说明(依赖部位，我觉得有用)* 5.特殊工艺流程（咱家用处不大感觉--分为裁前工艺、裁后工艺） 6.其他成本

    //todo 订单可能有各种附件
}
