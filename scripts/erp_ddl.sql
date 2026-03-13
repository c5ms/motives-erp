create table craft_book
(
    id                       bigint auto_increment
        primary key,
    content_type             enum ('IMAGE', 'TEXT') null,
    image_content            longtext               null,
    sheet_name               varchar(255)           null,
    status                   bit                    null,
    text_content             json                   null,
    translated_image_content json                   null,
    translated_text_content  json                   null
);

create table cus_declare_head
(
    id                         bigint auto_increment
        primary key,
    create_at                  datetime(6)    not null,
    create_by                  bigint         not null,
    update_at                  datetime(6)    null,
    update_by                  bigint         null,
    version                    bigint         null,
    appr_no                    varchar(64)    null,
    bill_no                    varchar(64)    null,
    bl_no                      varchar(50)    null,
    bon_no                     varchar(50)    null,
    ciq_insp_org_code          varchar(20)    null,
    ciq_org_code               varchar(20)    null,
    ciq_purp_org_code          varchar(20)    null,
    ciq_vsa_org_code           varchar(20)    null,
    cmpl_dschrg_dt             varchar(50)    null,
    contr_no                   varchar(400)   null,
    custom_master              varchar(4)     null,
    cut_mode                   varchar(6)     null,
    dcl_etps_code              varchar(10)    null,
    dcl_etps_code_ciq          varchar(20)    null,
    dcl_etps_code_sccd         varchar(18)    null,
    dcl_etps_name              varchar(255)   null,
    dclcus_flag                varchar(10)    null,
    dclcus_typecd              varchar(10)    null,
    dec_no                     varchar(200)   null,
    declare_er_card            varchar(20)    null,
    declare_er_id              varchar(40)    null,
    declare_er_name            varchar(100)   null,
    desp_date                  varchar(16)    null,
    desp_port_code             varchar(16)    null,
    distinate_port             varchar(12)    null,
    enty_port_code             varchar(16)    null,
    fee_curr                   varchar(6)     null,
    fee_mark                   varchar(10)    null,
    fee_rate                   decimal(38, 2) null,
    goods_place                varchar(400)   null,
    gross_wet                  decimal(38, 2) null,
    ie_custom                  varchar(4)     null,
    ie_date                    varchar(16)    null,
    ie_flag                    varchar(2)     null,
    input_er_name              varchar(64)    null,
    input_etps_code            varchar(18)    null,
    input_etps_code_scc        varchar(10)    null,
    input_etps_name            varchar(255)   null,
    insur_curr                 varchar(6)     null,
    insur_mark                 varchar(2)     null,
    insur_rate                 decimal(38, 2) null,
    inv_no                     varchar(200)   null,
    license_docus_y            varchar(255)   null,
    license_no                 varchar(40)    null,
    manual_no                  varchar(64)    null,
    mark_no                    varchar(1000)  null,
    net_wt                     decimal(38, 2) null,
    orig_box_flag              varchar(50)    null,
    other_curr                 varchar(6)     null,
    other_mark                 varchar(10)    null,
    other_rate                 decimal(38, 2) null,
    other_wrap                 varchar(1000)  null,
    overseas_consignee_address varchar(200)   null,
    overseas_consignee_code    varchar(40)    null,
    overseas_consignee_name    varchar(300)   null,
    overseas_consignee_name_en varchar(800)   null,
    overseas_consignor_address varchar(200)   null,
    overseas_consignor_code    varchar(40)    null,
    overseas_consignor_name    varchar(300)   null,
    overseas_consignor_name_en varchar(200)   null,
    pack_nm                    decimal(38, 2) null,
    rcep_orig_place_code       varchar(255)   null,
    remark                     varchar(255)   null,
    request_cert               varchar(2000)  null,
    rlt_manual_no              varchar(64)    null,
    supe_mode                  varchar(6)     null,
    trade_area_code            varchar(6)     null,
    trade_code                 varchar(100)   null,
    trade_code_ciq             varchar(20)    null,
    trade_code_scc             varchar(36)    null,
    trade_country              varchar(6)     null,
    trade_name                 varchar(140)   null,
    trade_name_en              varchar(800)   null,
    traf_mode                  varchar(6)     null,
    traf_name                  varchar(400)   null,
    trans_mode                 varchar(10)    null,
    voy_no                     varchar(100)   null,
    wrap_type                  varchar(4)     null
);

create table cus_declare_container
(
    id             bigint auto_increment
        primary key,
    create_at      datetime(6)    not null,
    create_by      bigint         not null,
    update_at      datetime(6)    null,
    update_by      bigint         null,
    version        bigint         null,
    container_id   varchar(32)    null,
    container_md   varchar(32)    null,
    container_wt   decimal(19, 5) null,
    goods_conta_wt decimal(19, 5) null,
    goods_no       varchar(255)   null,
    lcl_flag       varchar(32)    null,
    seq_no         int            null,
    head_uuid      bigint         null,
    constraint FKekwj1xojrp9w96n0ohq43ctqg
        foreign key (head_uuid) references cus_declare_head (id)
);

create table cus_declare_cop_limit
(
    id                   bigint auto_increment
        primary key,
    create_at            datetime(6)  not null,
    create_by            bigint       not null,
    update_at            datetime(6)  null,
    update_by            bigint       null,
    version              bigint       null,
    ent_qualif_no        varchar(100) null,
    ent_qualif_type_code varchar(100) null,
    seq_no               int          null,
    head_uuid            bigint       null,
    constraint FK3k6b8f91dciv1k7n83933o5e1
        foreign key (head_uuid) references cus_declare_head (id)
);

create table cus_declare_good
(
    id                bigint auto_increment
        primary key,
    create_at         datetime(6)    not null,
    create_by         bigint         not null,
    update_at         datetime(6)    null,
    update_by         bigint         null,
    version           bigint         null,
    decl_curr         varchar(6)     null,
    decl_package_qty  decimal(19, 5) null,
    decl_price        decimal(19, 4) null,
    decl_price_total  decimal(19, 2) null,
    decl_qty          decimal(19, 5) null,
    decl_unit         varchar(6)     null,
    dest_code         varchar(100)   null,
    dest_country      varchar(100)   null,
    dest_place_code   varchar(100)   null,
    duty_mode         varchar(2)     null,
    eco_gno           varchar(10)    null,
    eng_man_ent_cnm   varchar(255)   null,
    gds_attr_ciq      varchar(1024)  null,
    gds_code_ciq      varchar(3)     null,
    gds_gross_wt      decimal(19, 5) null,
    gds_hs_code       varchar(20)    null,
    gds_model_desc    varchar(255)   null,
    gds_name          varchar(710)   null,
    gds_name_ciq      varchar(710)   null,
    gds_name_en       varchar(710)   null,
    gds_net_wt        decimal(19, 5) null,
    gds_no            int            null,
    goods_brand       varchar(255)   null,
    goods_model       varchar(255)   null,
    goods_spec        varchar(255)   null,
    law_first_qty     decimal(19, 5) null,
    law_first_unit    varchar(10)    null,
    law_second_qty    decimal(19, 5) null,
    law_second_unit   varchar(10)    null,
    license_docus_u   varchar(255)   null,
    material_no       varchar(30)    null,
    origin_country    varchar(6)     null,
    origin_place_code varchar(100)   null,
    prod_batch_no     varchar(255)   null,
    prod_qgp          varchar(255)   null,
    prod_valid_dt     varchar(255)   null,
    produce_date      varchar(255)   null,
    register_no       varchar(100)   not null,
    remark            varchar(255)   null,
    stuff             varchar(255)   null,
    use_to            varchar(4)     null,
    head_uuid         bigint         null,
    constraint FKdmynlhxexwyrs66wjgnief19q
        foreign key (head_uuid) references cus_declare_head (id)
);

create table cus_declare_good_limit
(
    id                  bigint auto_increment
        primary key,
    create_at           datetime(6)  not null,
    create_by           bigint       not null,
    update_at           datetime(6)  null,
    update_by           bigint       null,
    version             bigint       null,
    goods_no            int          null,
    lic_type_code       varchar(50)  null,
    lic_wrtof_detail_no varchar(100) null,
    lic_wrtof_qty       varchar(50)  null,
    lic_wrtof_qty_unit  varchar(20)  null,
    licence_no          varchar(100) null,
    seq_no              int          null,
    head_uuid           bigint       null,
    constraint FK3o2uegd6kthpql5ykb5ssqxet
        foreign key (head_uuid) references cus_declare_head (id)
);

create table cus_declare_license_docus
(
    id        bigint auto_increment
        primary key,
    create_at datetime(6) not null,
    create_by bigint      not null,
    update_at datetime(6) null,
    update_by bigint      null,
    version   bigint      null,
    cert_code varchar(32) null,
    docu_code varchar(1)  null,
    seq_no    int         null,
    head_uuid bigint      null,
    constraint FKb6nr7s0p7ack0bmdd9x9v972r
        foreign key (head_uuid) references cus_declare_head (id)
);

create table cus_declare_user
(
    id                  bigint auto_increment
        primary key,
    create_at           datetime(6) not null,
    create_by           bigint      not null,
    update_at           datetime(6) null,
    update_by           bigint      null,
    version             bigint      null,
    seq_no              int         null,
    use_org_person_code varchar(20) null,
    use_org_person_tel  varchar(20) null,
    head_uuid           bigint      null,
    constraint FK2w4deq30fu1rr6g9f1d2i8pd1
        foreign key (head_uuid) references cus_declare_head (id)
);

create table ding_approval
(
    id                     bigint auto_increment
        primary key,
    create_at              datetime(6)                                 not null,
    create_by              bigint                                      not null,
    update_at              datetime(6)                                 null,
    update_by              bigint                                      null,
    version                bigint                                      null,
    all_executed_user_ids  json                                        null,
    basic_info             json                                        null,
    biz_action             enum ('MODIFY', 'NONE', 'REVOKE')           null,
    business_id            varchar(255)                                null,
    cc_user_ids            json                                        null,
    executed_user_ids      json                                        null,
    finish_time            datetime(6)                                 null,
    originator_dept_name   varchar(255)                                null,
    originator_user_id     varchar(255)                                null,
    process_code           varchar(255)                                null,
    process_instance_id    varchar(255)                                null,
    result                 enum ('agree', 'refuse')                    null,
    status                 enum ('COMPLETED', 'RUNNING', 'TERMINATED') null,
    title                  varchar(255)                                null,
    wait_executor_user_ids json                                        null
);

create table ding_approval_field
(
    id               bigint auto_increment
        primary key,
    create_at        datetime(6)  not null,
    create_by        bigint       not null,
    update_at        datetime(6)  null,
    update_by        bigint       null,
    version          bigint       null,
    component_type   varchar(255) null,
    field_id         varchar(255) null,
    field_name       varchar(255) null,
    field_value      text         null,
    ding_approval_id bigint       null,
    constraint FKkaeslawds5j51trvpu373m9a9
        foreign key (ding_approval_id) references ding_approval (id)
);

create table ding_approval_operation
(
    id               bigint auto_increment
        primary key,
    create_at        datetime(6)                                                                                                                                                                                                                                       not null,
    create_by        bigint                                                                                                                                                                                                                                            not null,
    update_at        datetime(6)                                                                                                                                                                                                                                       null,
    update_by        bigint                                                                                                                                                                                                                                            null,
    version          bigint                                                                                                                                                                                                                                            null,
    operation_date   datetime(6)                                                                                                                                                                                                                                       null,
    remark           varchar(1000)                                                                                                                                                                                                                                     null,
    result           enum ('AGREE', 'NONE', 'REFUSE')                                                                                                                                                                                                                  null,
    type             enum ('ADD_REMARK', 'APPEND_TASK_AFTER', 'APPEND_TASK_BEFORE', 'EXECUTE_TASK_AGENT', 'EXECUTE_TASK_NORMAL', 'FINISH_PROCESS_INSTANCE', 'PROCESS_CC', 'REDIRECT_PROCESS', 'REDIRECT_TASK', 'START_PROCESS_INSTANCE', 'TERMINATE_PROCESS_INSTANCE') null,
    user_id          varchar(255)                                                                                                                                                                                                                                      null,
    ding_approval_id bigint                                                                                                                                                                                                                                            null,
    constraint FKm3sxhttlyufx9v87skyb6ihpf
        foreign key (ding_approval_id) references ding_approval (id)
);

create table ding_approval_task
(
    id               bigint auto_increment
        primary key,
    create_at        datetime(6)  not null,
    create_by        bigint       not null,
    update_at        datetime(6)  null,
    update_by        bigint       null,
    version          bigint       null,
    finish_time      datetime(6)  null,
    task_id          varchar(255) null,
    task_result      varchar(255) null,
    task_status      varchar(255) null,
    user_id          varchar(255) null,
    ding_approval_id bigint       null,
    constraint FKmqprbwkxksa75q7oey8bk468p
        foreign key (ding_approval_id) references ding_approval (id)
);

create table inventory_collate_order
(
    id              bigint auto_increment
        primary key,
    create_at       datetime(6)                                                not null,
    create_by       bigint                                                     not null,
    update_at       datetime(6)                                                null,
    update_by       bigint                                                     null,
    version         bigint                                                     null,
    actual_end_date date                                                       null,
    no              varchar(50)                                                null,
    plan_end_date   date                                                       not null,
    plan_start_date date                                                       not null,
    remark          varchar(255)                                               null,
    status          enum ('COMPLETED', 'DRAFT', 'ONGOING', 'REFUSE', 'REVIEW') null,
    constraint UKqsidjbl8y3o50vbgl5ofx1u8u
        unique (no)
);

create table inventory_collate_order_item
(
    id                         bigint auto_increment
        primary key,
    create_at                  datetime(6)    not null,
    create_by                  bigint         not null,
    update_at                  datetime(6)    null,
    update_by                  bigint         null,
    version                    bigint         null,
    inventory_id               bigint         null,
    quantity                   decimal(38, 2) null,
    inventory_collate_order_id bigint         null,
    constraint FKl9nfprj1f117c5q4cj0k6qxol
        foreign key (inventory_collate_order_id) references inventory_collate_order (id)
);

create table settlement_order_payment
(
    id                 bigint auto_increment
        primary key,
    create_at          datetime(6)                                            not null,
    create_by          bigint                                                 not null,
    update_at          datetime(6)                                            null,
    update_by          bigint                                                 null,
    version            bigint                                                 null,
    amount             decimal(18, 8)                                         null,
    bank_no            varchar(50)                                            null,
    complete_time      datetime(6)                                            null,
    currency           varchar(20)                                            null,
    no                 varchar(50)                                            null,
    payee_account      varchar(50)                                            null,
    payee_bank_address varchar(50)                                            null,
    payee_name         varchar(50)                                            null,
    payee_swift_code   varchar(50)                                            null,
    payer_account      varchar(50)                                            null,
    payer_bank_address varchar(50)                                            null,
    payer_name         varchar(50)                                            null,
    payer_swift_code   varchar(50)                                            null,
    payment_method     varchar(50)                                            null,
    remark             varchar(500)                                           null,
    status             enum ('PAID_FAIL', 'PAID_SUCCESS', 'PAYING', 'UNPAID') null,
    constraint UK17ux1201q6lp3dvyqgqktv2v8
        unique (no)
);

create table sys_biz_dict
(
    id          bigint auto_increment
        primary key,
    create_at   datetime(6)                           not null,
    create_by   bigint                                not null,
    update_at   datetime(6)                           null,
    update_by   bigint                                null,
    version     bigint                                null,
    code        varchar(100)                          null,
    description varchar(500)                          null,
    dictionary  varchar(100)                          null,
    extension   json                                  null,
    label       varchar(200)                          null,
    status      enum ('DISABLED', 'DRAFT', 'ENABLED') null,
    constraint UKhrv62x6roboq47nnqh0ejxhyi
        unique (dictionary, code),
    constraint UKovdveo775vhy6ehf0tu10yxiv
        unique (dictionary, code)
)
    row_format = DYNAMIC;

create table sys_clause
(
    id        bigint auto_increment
        primary key,
    create_at datetime(6)  not null,
    create_by bigint       not null,
    update_at datetime(6)  null,
    update_by bigint       null,
    version   bigint       null,
    content   text         null,
    name      varchar(255) not null,
    status    tinyint      not null,
    type      tinyint      not null
)
    row_format = DYNAMIC;

create table sys_comment
(
    id            bigint auto_increment
        primary key,
    create_at     datetime(6)                                            not null,
    create_by     bigint                                                 not null,
    update_at     datetime(6)                                            null,
    update_by     bigint                                                 null,
    version       bigint                                                 null,
    business_id   bigint                                                 null,
    business_type enum ('BULK_ORDER', 'DELIVERY', 'PRODUCE', 'PURCHASE') null,
    content       varchar(255)                                           null,
    is_important  int                                                    null,
    level         int                                                    null,
    parent_id     bigint                                                 null,
    order_no      varchar(64)                                            null
);

create table sys_company
(
    id               bigint auto_increment
        primary key,
    create_at        datetime(6)                           not null,
    create_by        bigint                                not null,
    update_at        datetime(6)                           null,
    update_by        bigint                                null,
    version          bigint                                null,
    address          varchar(500)                          null,
    address_en       varchar(500)                          null,
    bank_account     varchar(100)                          null,
    bank_address     varchar(500)                          null,
    bank_name        varchar(200)                          null,
    contact_person   varchar(100)                          null,
    email            varchar(100)                          null,
    fax              varchar(50)                           null,
    name             varchar(200)                          null,
    name_en          varchar(200)                          null,
    phone            varchar(50)                           null,
    signing_location varchar(200)                          null,
    status           enum ('DISABLED', 'DRAFT', 'ENABLED') null,
    swift_code       varchar(50)                           null,
    unified_code     varchar(100)                          null
)
    row_format = DYNAMIC;

create table cus_exp_request
(
    id             bigint auto_increment
        primary key,
    create_at      datetime(6)                            not null,
    create_by      bigint                                 not null,
    update_at      datetime(6)                            null,
    update_by      bigint                                 null,
    version        bigint                                 null,
    currency       varchar(20)                            null,
    cus_exp_dec_id bigint                                 null,
    exchange_rate  decimal(18, 8)                         null,
    invoice_nos    json                                   null,
    no             varchar(50)                            null,
    status         enum ('DRAFT', 'EFFECTIVE', 'REVOKED') null,
    company_id     bigint                                 null,
    constraint UK678tx4ueyox1jslxi6k8me344
        unique (no),
    constraint FKaqkp27kxivr0h97cqu3hrllxx
        foreign key (company_id) references sys_company (id)
);

create table export_request
(
    id            bigint auto_increment
        primary key,
    create_at     datetime(6)    not null,
    create_by     bigint         not null,
    update_at     datetime(6)    null,
    update_by     bigint         null,
    version       bigint         null,
    exchange_rate decimal(18, 8) null,
    invoice_no    varchar(100)   null,
    company_id    bigint         null,
    constraint FKfsec9a1ugesv16eexvc1vckrl
        foreign key (company_id) references sys_company (id)
);

create table sys_customer
(
    id                         bigint auto_increment
        primary key,
    create_at                  datetime(6)                           not null,
    create_by                  bigint                                not null,
    update_at                  datetime(6)                           null,
    update_by                  bigint                                null,
    version                    bigint                                null,
    address                    varchar(500)                          null,
    address_en                 varchar(500)                          null,
    audit_requirement          varchar(200)                          null,
    audit_requirement_detail   varchar(500)                          null,
    bank                       varchar(200)                          null,
    bank_account               varchar(100)                          null,
    bank_address               varchar(500)                          null,
    code                       varchar(64)                           null,
    company_type               varchar(100)                          null,
    contact_email              varchar(100)                          null,
    contact_name               varchar(100)                          null,
    contact_phone              varchar(100)                          null,
    country                    varchar(100)                          null,
    development_channel        varchar(100)                          null,
    development_channel_remark varchar(500)                          null,
    has_own_brand              bit                                   null,
    incoterms                  varchar(50)                           null,
    inspection_requirement     varchar(200)                          null,
    insurance_buyer_code       varchar(100)                          null,
    insurance_limit            decimal(18, 8)                        null,
    insurance_ratio            decimal(18, 8)                        null,
    is_insured                 bit                                   null,
    name                       varchar(200)                          null,
    name_en                    varchar(200)                          null,
    own_brands                 varchar(500)                          null,
    payment_method             varchar(100)                          null,
    phone                      varchar(50)                           null,
    remark                     varchar(2000)                         null,
    settlement_currency        varchar(50)                           null,
    short_name                 varchar(100)                          null,
    status                     enum ('DISABLED', 'DRAFT', 'ENABLED') null,
    swift_code                 varchar(50)                           null,
    constraint UK1x679s41g91tyivvbbl78xsau
        unique (code)
)
    row_format = DYNAMIC;

create table delivery_request
(
    id                     bigint auto_increment
        primary key,
    create_at              datetime(6)                                                                                         not null,
    create_by              bigint                                                                                              not null,
    update_at              datetime(6)                                                                                         null,
    update_by              bigint                                                                                              null,
    version                bigint                                                                                              null,
    consignee              varchar(100)                                                                                        null,
    container_quantity     int                                                                                                 null,
    container_type         varchar(100)                                                                                        null,
    delivery_booking_id    bigint                                                                                              null,
    good_type              enum ('BULK', 'MATERIAL')                                                                           null,
    invoice_nos            json                                                                                                null,
    loading_contact        varchar(100)                                                                                        null,
    no                     varchar(50)                                                                                         null,
    notifier               varchar(100)                                                                                        null,
    packing_description    varchar(100)                                                                                        null,
    port_of_destination    varchar(100)                                                                                        null,
    port_of_loading        varchar(100)                                                                                        null,
    remark                 varchar(1000)                                                                                       null,
    ship_date              date                                                                                                null,
    shipper                varchar(100)                                                                                        null,
    status                 enum ('BOOKED', 'CARGO_READY', 'DELIVERED', 'DRAFT', 'ONGOING', 'PENDING', 'SHIPPED')               null,
    total_boxes            int                                                                                                 null,
    total_gross_weight     decimal(18, 8)                                                                                      null,
    total_net_weight       decimal(18, 8)                                                                                      null,
    total_quantity         int                                                                                                 null,
    total_value            decimal(18, 8)                                                                                      null,
    total_volume           decimal(18, 8)                                                                                      null,
    transport_type         enum ('AIR_FREIGHT', 'DOMESTIC_LAND', 'INTERNATIONAL_EXPRESS', 'INTERNATIONAL_LAND', 'SEA_FREIGHT') null,
    customer_id            bigint                                                                                              null,
    total_plan_quantity    int                                                                                                 null,
    total_stocked_quantity int                                                                                                 null,
    trade_mode             enum ('EXPORT', 'IMPORT', 'NO_DECLARATION')                                                         null,
    actual_packing_no      varchar(100)                                                                                        null,
    container_mode         enum ('FCL', 'LCL')                                                                                 null,
    packing_sequence       int                                                                                                 null,
    pre_packing_no         varchar(100)                                                                                        null,
    constraint UKi7a3ndyu43bmna8y796aer0rd
        unique (no),
    constraint FKb6141o36276b629piqcgbttuj
        foreign key (customer_id) references sys_customer (id)
);

create table settlement_request
(
    id                            bigint auto_increment
        primary key,
    create_at                     datetime(6)                                                                                        not null,
    create_by                     bigint                                                                                             not null,
    update_at                     datetime(6)                                                                                        null,
    update_by                     bigint                                                                                             null,
    version                       bigint                                                                                             null,
    currency                      varchar(20)                                                                                        null,
    delivery_id                   bigint                                                                                             null,
    addition_amount               decimal(18, 8)                                                                                     null,
    contract_amount               decimal(18, 8)                                                                                     null,
    deduction_amount              decimal(18, 8)                                                                                     null,
    other_amount                  decimal(18, 8)                                                                                     null,
    paid_amount                   decimal(18, 8)                                                                                     null,
    settlement_amount             decimal(18, 8)                                                                                     null,
    total_amount                  decimal(18, 8)                                                                                     null,
    has_other_fee                 bit                                                                                                null,
    other_fee_settled             bit                                                                                                null,
    payment_method                varchar(50)                                                                                        null,
    production_contract_no        varchar(255)                                                                                       null,
    production_custom_contract_no varchar(255)                                                                                       null,
    production_id                 bigint                                                                                             null,
    purchase_contract_no          varchar(255)                                                                                       null,
    purchase_custom_contract_no   varchar(255)                                                                                       null,
    purchase_id                   bigint                                                                                             null,
    status                        enum ('CANCEL', 'COMPLETED', 'PENDING')                                                            null,
    type                          enum ('ACCESSORY_SETTLEMENT', 'DELIVERY_SETTLEMENT', 'FABRIC_SETTLEMENT', 'PRODUCTION_SETTLEMENT') null,
    customer_id                   bigint                                                                                             null,
    constraint FKqcdxned9og115ojtq9kb1yv7c
        foreign key (customer_id) references sys_customer (id)
);

create table settlement_request_item
(
    id                 bigint auto_increment
        primary key,
    create_at          datetime(6)    not null,
    create_by          bigint         not null,
    update_at          datetime(6)    null,
    update_by          bigint         null,
    version            bigint         null,
    bulk_order_id      bigint         null,
    delivery_item_id   bigint         null,
    production_item_id bigint         null,
    purchase_item_id   bigint         null,
    settled_amount     decimal(18, 8) null,
    settled_quantity   decimal(18, 8) null,
    settlement_id      bigint         null,
    constraint FKcvd5a7dad6lq9pu4w9ool59ae
        foreign key (settlement_id) references settlement_request (id)
);

create table settlement_request_order
(
    id               bigint auto_increment
        primary key,
    create_at        datetime(6)                                                                                        not null,
    create_by        bigint                                                                                             not null,
    update_at        datetime(6)                                                                                        null,
    update_by        bigint                                                                                             null,
    version          bigint                                                                                             null,
    currency         varchar(20)                                                                                        null,
    addition_amount  decimal(18, 8)                                                                                     null,
    amount           decimal(18, 8)                                                                                     null,
    deduction_amount decimal(18, 8)                                                                                     null,
    other_amount     decimal(18, 8)                                                                                     null,
    total_amount     decimal(18, 8)                                                                                     null,
    has_other_fee    bit                                                                                                null,
    no               varchar(50)                                                                                        null,
    payment_method   varchar(50)                                                                                        null,
    payment_order_id bigint                                                                                             null,
    remark           varchar(500)                                                                                       null,
    status           enum ('SETTLED', 'UNSETTLED')                                                                      null,
    type             enum ('ACCESSORY_SETTLEMENT', 'DELIVERY_SETTLEMENT', 'FABRIC_SETTLEMENT', 'PRODUCTION_SETTLEMENT') null,
    settlement_id    bigint                                                                                             null,
    constraint UKu14ohrn4lmrok4bv0260s147
        unique (no),
    constraint FKg9aogcke0otby1rgct21xshhe
        foreign key (settlement_id) references settlement_request (id)
);

create table settlement_request_order_item
(
    id                  bigint auto_increment
        primary key,
    create_at           datetime(6)    not null,
    create_by           bigint         not null,
    update_at           datetime(6)    null,
    update_by           bigint         null,
    version             bigint         null,
    bulk_order_id       bigint         null,
    delivery_item_id    bigint         null,
    price               decimal(18, 8) null,
    production_item_id  bigint         null,
    purchase_item_id    bigint         null,
    quantity            decimal(18, 8) null,
    remark              varchar(200)   null,
    total_amount        decimal(18, 8) null,
    settlement_order_id bigint         null,
    constraint FK1wcvx5fvrjbs7lrvvtu0ptksx
        foreign key (settlement_order_id) references settlement_request_order (id)
);

create table settlement_request_order_fee_detail
(
    id                       bigint auto_increment
        primary key,
    create_at                datetime(6)                    not null,
    create_by                bigint                         not null,
    update_at                datetime(6)                    null,
    update_by                bigint                         null,
    version                  bigint                         null,
    bulk_order_id            bigint                         null,
    fee                      decimal(18, 8)                 null,
    name                     varchar(50)                    null,
    remark                   varchar(500)                   null,
    settlement_order_id      bigint                         null,
    type                     enum ('ADDITION', 'DEDUCTION') null,
    settlement_order_item_id bigint                         null,
    constraint FK3shh6br1cjfgrnv3v0lcpm9v5
        foreign key (settlement_order_item_id) references settlement_request_order_item (id)
);

create table sys_ding_dept
(
    id        bigint auto_increment
        primary key,
    dept_id   bigint       null,
    name      varchar(100) null,
    parent_id bigint       null
)
    row_format = DYNAMIC;

create table sys_ding_user
(
    id              bigint auto_increment
        primary key,
    active          bit          not null,
    avatar          varchar(255) null,
    dept_id         bigint       null,
    email           varchar(100) null,
    hire_date       date         null,
    job_number      varchar(255) null,
    last_login_time datetime(6)  null,
    mobile          varchar(20)  null,
    name            varchar(100) null,
    position        varchar(100) null,
    roles           text         null,
    telephone       varchar(20)  null,
    union_id        varchar(255) null,
    user_id         varchar(255) null
)
    row_format = DYNAMIC;

create table sys_ding_user_role
(
    id           bigint auto_increment
        primary key,
    ding_user_id bigint not null,
    role_id      bigint not null,
    constraint UKpi2hfprbd7rw9py82nl613w3y
        unique (ding_user_id, role_id)
);

create table sys_factory
(
    id                              bigint auto_increment
        primary key,
    create_at                       datetime(6)                           not null,
    create_by                       bigint                                not null,
    update_at                       datetime(6)                           null,
    update_by                       bigint                                null,
    version                         bigint                                null,
    address                         varchar(500)                          null,
    address_en                      varchar(500)                          null,
    audit_qualification_expiry      varchar(200)                          null,
    bank                            varchar(200)                          null,
    bank_account                    varchar(100)                          null,
    bank_address                    varchar(500)                          null,
    can_accept_full_garment_invoice bit                                   null,
    can_process_trade_manual        bit                                   null,
    country                         varchar(100)                          null,
    employee_number                 int                                   null,
    evaluation_result               varchar(200)                          null,
    factory_area                    decimal(18, 8)                        null,
    factory_type                    varchar(50)                           null,
    full_garment_invoice_remark     varchar(500)                          null,
    has_import_export_right         bit                                   null,
    is_oversea                      bit                                   null,
    is_sample_factory               bit                                   null,
    legal_representative            varchar(100)                          null,
    legal_representative_phone      varchar(50)                           null,
    main_product_types              varchar(500)                          null,
    major_customers                 varchar(500)                          null,
    monthly_capacity                varchar(100)                          null,
    name                            varchar(200)                          null,
    name_en                         varchar(200)                          null,
    payment_method                  varchar(100)                          null,
    payment_term                    varchar(100)                          null,
    phone                           varchar(50)                           null,
    production_contact              varchar(100)                          null,
    production_contact_email        varchar(100)                          null,
    production_contact_phone        varchar(50)                           null,
    remark                          varchar(2000)                         null,
    settlement_currency             varchar(50)                           null,
    short_name                      varchar(100)                          null,
    status                          enum ('DISABLED', 'DRAFT', 'ENABLED') null,
    swift_code                      varchar(50)                           null,
    tax_number                      varchar(100)                          null,
    warehouse_contact               varchar(100)                          null,
    warehouse_contact_email         varchar(100)                          null,
    warehouse_contact_phone         varchar(50)                           null,
    code                            varchar(50)                           null
)
    row_format = DYNAMIC;

create table cus_exp_request_good
(
    id                    bigint auto_increment
        primary key,
    create_at             datetime(6)    not null,
    create_by             bigint         not null,
    update_at             datetime(6)    null,
    update_by             bigint         null,
    version               bigint         null,
    box_count             int            null,
    bulk_shipment_id      bigint         null,
    customs_company       varchar(200)   null,
    customs_product_name  varchar(500)   null,
    customs_quantity      decimal(18, 8) null,
    domestic_source       varchar(200)   null,
    element_seq           int            null,
    english_product_name  varchar(500)   null,
    english_unit          varchar(50)    null,
    export_rebate_rate    decimal(18, 8) null,
    export_total_amount   decimal(18, 8) null,
    export_unit_price     decimal(18, 8) null,
    export_usd_amount     decimal(18, 8) null,
    export_usd_unit_price decimal(18, 8) null,
    gross_weight          decimal(18, 8) null,
    hs_code               varchar(100)   null,
    net_weight            decimal(18, 8) null,
    packing_method        varchar(200)   null,
    payment_method        varchar(100)   null,
    purchase_method       varchar(100)   null,
    remark                text           null,
    roll_or_box_no        varchar(200)   null,
    total_volume          decimal(18, 8) null,
    unit                  varchar(50)    null,
    warehouse_no          varchar(100)   null,
    cus_exp_request_id    bigint         null,
    customer_id           bigint         null,
    factory_id            bigint         null,
    constraint FKc9kjawdujnx9bc7rdbkr4s0ks
        foreign key (customer_id) references sys_customer (id),
    constraint FKtfjgq2gaoc6ruxvjqd98k71og
        foreign key (factory_id) references sys_factory (id),
    constraint FKtrbgrqbfqs0eriq1ji3hrhdne
        foreign key (cus_exp_request_id) references cus_exp_request (id)
);

create table production_material_return
(
    id                     bigint auto_increment
        primary key,
    create_at              datetime(6)                               not null,
    create_by              bigint                                    not null,
    update_at              datetime(6)                               null,
    update_by              bigint                                    null,
    version                bigint                                    null,
    bulk_order_id          bigint                                    null,
    no                     varchar(50)                               null,
    production_schedule_id bigint                                    null,
    status                 enum ('CANCELED', 'COMPLETED', 'PENDING') null,
    customer_id            bigint                                    null,
    factory_id             bigint                                    null,
    constraint UKetlsgq5cay3ockr54ya8uj677
        unique (no),
    constraint FKckbu9vbm9toajn72s1lanfbaw
        foreign key (customer_id) references sys_customer (id),
    constraint FKd998vff8s51gtmtgflreti4jx
        foreign key (factory_id) references sys_factory (id)
);

create table sas_npts_eml_head
(
    id                bigint auto_increment
        primary key,
    create_at         datetime(6)                 not null,
    create_by         bigint                      not null,
    update_at         datetime(6)                 null,
    update_by         bigint                      null,
    version           bigint                      null,
    apcret_no         varchar(255)                null,
    bizop_etps_nm     varchar(200)                null,
    bizop_etps_sccd   varchar(255)                null,
    bizop_etpsno      varchar(255)                null,
    col1              varchar(255)                null,
    dcl_etps_nm       varchar(200)                null,
    dcl_etps_sccd     varchar(255)                null,
    dcl_etps_type     varchar(255)                null,
    dcl_etpsno        varchar(255)                null,
    dcl_time          date                        null,
    dcl_type          varchar(255)                null,
    dcl_type_mark     varchar(255)                null,
    eml_no            varchar(255)                null,
    eml_type          varchar(255)                null,
    etps_preent_no    varchar(255)                null,
    exp_ctrt_no       varchar(255)                null,
    exp_curr          varchar(255)                null,
    imp_ctrt_no       varchar(255)                null,
    imp_curr          varchar(255)                null,
    impexp_port       varchar(255)                null,
    input_etps_nm     varchar(200)                null,
    input_etps_sccd   varchar(255)                null,
    input_etps_typecd varchar(255)                null,
    input_time        date                        null,
    link_man          varchar(255)                null,
    link_man_tel      varchar(255)                null,
    master_cus        varchar(255)                null,
    pause_impexp_mark varchar(255)                null,
    produce_type      varchar(255)                null,
    product_ratio     decimal(38, 2)              null,
    rcvgd_etps_dt     varchar(255)                null,
    rcvgd_etps_nm     varchar(200)                null,
    rcvgd_etpsno      varchar(255)                null,
    redu_natr         varchar(255)                null,
    rmk               varchar(4000)               null,
    rvsngd_etps_sccd  varchar(255)                null,
    seq_no            varchar(255)                null,
    status            enum ('DRAFT', 'EFFECTIVE') null,
    stnder_bank       varchar(255)                null,
    supv_mode         varchar(255)                null,
    ucns_dcl_seg      varchar(255)                null,
    valid_date        date                        null,
    factory_id        bigint                      null,
    constraint FKaoiib2wymvql8vwn11ukh6y7v
        foreign key (factory_id) references sys_factory (id)
);

create table sas_invt_head
(
    id                         bigint auto_increment
        primary key,
    create_at                  datetime(6)               not null,
    create_by                  bigint                    not null,
    update_at                  datetime(6)               null,
    update_by                  bigint                    null,
    version                    bigint                    null,
    apply_no                   varchar(255)              null,
    bizop_etps_nm              varchar(255)              null,
    bizop_etps_sccd            varchar(255)              null,
    bizop_etpsno               varchar(255)              null,
    bond_invt_no               varchar(255)              null,
    chg_tms_cnt                bigint                    null,
    corr_entry_dcl_etps_nm     varchar(255)              null,
    corr_entry_dcl_etps_no     varchar(255)              null,
    corr_entry_dcl_etps_sccd   varchar(255)              null,
    dcl_etps_nm                varchar(255)              null,
    dcl_etps_sccd              varchar(255)              null,
    dcl_etpsno                 varchar(255)              null,
    dcl_plc_cus                varchar(255)              null,
    dcl_type                   varchar(255)              null,
    dclcus_flag                varchar(255)              null,
    dclcus_type                varchar(255)              null,
    dec_type                   varchar(255)              null,
    entry_dcl_time             date                      null,
    entry_no                   varchar(255)              null,
    entry_stu                  varchar(255)              null,
    etps_inner_invt_no         varchar(255)              null,
    formal_vrfded_time         date                      null,
    gen_dec_flag               varchar(255)              null,
    ic_card_no                 varchar(255)              null,
    impexp_mark                enum ('EXPORT', 'IMPORT') null,
    impexp_port                varchar(255)              null,
    input_code                 varchar(255)              null,
    input_credit_code          varchar(255)              null,
    input_name                 varchar(255)              null,
    input_time                 varchar(255)              null,
    invt_dcl_time              varchar(255)              null,
    invt_iochkpt_stu           varchar(255)              null,
    invt_type                  varchar(255)              null,
    levy_bl_amt                varchar(255)              null,
    list_stat                  varchar(255)              null,
    list_type                  varchar(255)              null,
    mtpck_endprd_mark          enum ('BULK', 'MATERIAL') null,
    need_entry_modified        varchar(255)              null,
    param1                     varchar(255)              null,
    passport_used_type         varchar(255)              null,
    prevd_time                 date                      null,
    putrec_no                  varchar(255)              null,
    rcvgd_etps_nm              varchar(255)              null,
    rcvgd_etpsno               varchar(255)              null,
    rlt_entry_bizop_etps_nm    varchar(255)              null,
    rlt_entry_bizop_etps_sccd  varchar(255)              null,
    rlt_entry_bizop_etpsno     varchar(255)              null,
    rlt_entry_dcl_etps_nm      varchar(255)              null,
    rlt_entry_dcl_etps_sccd    varchar(255)              null,
    rlt_entry_dcl_etpsno       varchar(255)              null,
    rlt_entry_no               varchar(255)              null,
    rlt_entry_rcvgd_etps_nm    varchar(255)              null,
    rlt_entry_rcvgd_etpsno     varchar(255)              null,
    rlt_entry_rvsngd_etps_sccd varchar(255)              null,
    rlt_invt_no                varchar(255)              null,
    rlt_putrec_no              varchar(255)              null,
    rmk                        varchar(255)              null,
    rvsngd_etps_sccd           varchar(255)              null,
    seq_no                     varchar(255)              null,
    stship_trsarv_nat          varchar(255)              null,
    supv_mode                  varchar(255)              null,
    trsp_mode                  varchar(255)              null,
    vrfded_mark                varchar(255)              null,
    sas_npts_eml_head_id       bigint                    null,
    constraint FK1qc0du05iacupnfb0bjgcuq4h
        foreign key (sas_npts_eml_head_id) references sas_npts_eml_head (id)
);

create table sas_invt_list
(
    id                  bigint auto_increment
        primary key,
    create_at           datetime(6)    not null,
    create_by           bigint         not null,
    update_at           datetime(6)    null,
    update_by           bigint         null,
    version             bigint         null,
    apply_tb_seq_no     int            null,
    cly_mark            varchar(255)   null,
    dcl_curr            varchar(255)   null,
    dcl_qty             decimal(19, 5) null,
    dcl_total_amt       decimal(19, 2) null,
    dcl_unit            varchar(255)   null,
    dcl_uprc_amt        decimal(19, 4) null,
    destination_nat     varchar(255)   null,
    entry_gds_seq_no    int            null,
    fst_sf_val          decimal(19, 5) null,
    gde_cd              varchar(255)   null,
    gds_mtno            varchar(255)   null,
    gds_nm              varchar(255)   null,
    gds_seq_no          int            null,
    gds_spcf_model_desc varchar(255)   null,
    gross_wt            decimal(19, 5) null,
    lawf_qty            decimal(19, 5) null,
    lawf_unit           varchar(255)   null,
    lvrylf_mode         varchar(255)   null,
    modf_mark           varchar(255)   null,
    nat                 varchar(255)   null,
    net_wt              decimal(19, 5) null,
    param1              varchar(255)   null,
    putrec_seq_no       int            null,
    rmk                 varchar(255)   null,
    secd_lawf_qty       decimal(19, 5) null,
    secd_lawf_unit      varchar(255)   null,
    secd_sf_val         decimal(19, 5) null,
    seq_no              varchar(255)   null,
    ucns_verno          varchar(255)   null,
    usd_stat_total_amt  decimal(25, 5) null,
    wt_sf_val           decimal(19, 5) null,
    invt_head_type_id   bigint         null,
    constraint FKny6697fun72ccx16c0ua7loh6
        foreign key (invt_head_type_id) references sas_invt_head (id)
);

create table sas_npts_eml_consume
(
    id                   bigint auto_increment
        primary key,
    create_at            datetime(6)    not null,
    create_by            bigint         not null,
    update_at            datetime(6)    null,
    update_by            bigint         null,
    version              bigint         null,
    bond_mtpck_prpr      decimal(19, 9) null,
    endprd_gde_cd        varchar(255)   null,
    endprd_gds_mtno      varchar(255)   null,
    endprd_gds_nm        varchar(255)   null,
    endprd_seq_no        int            null,
    etps_exe_mark        varchar(255)   null,
    gseq_no              int            null,
    intgb_loss_rate      decimal(19, 9) null,
    modf_mark            varchar(255)   null,
    mtpck_gde_cd         varchar(255)   null,
    mtpck_gds_mtno       varchar(255)   null,
    mtpck_gds_nm         varchar(255)   null,
    mtpck_seq_no         int            null,
    mtpck_ucns_qty       decimal(19, 9) null,
    net_useup_qty        decimal(19, 9) null,
    rmk                  varchar(4000)  null,
    seq_no               varchar(255)   null,
    tgbl_loss_rate       decimal(19, 9) null,
    ucns_dcl_stu         varchar(255)   null,
    ucns_qty             decimal(19, 9) null,
    ucns_verno           varchar(255)   null,
    sas_npts_eml_head_id bigint         null,
    constraint FKpq6opvsmrw41xrm5772gs6pko
        foreign key (sas_npts_eml_head_id) references sas_npts_eml_head (id)
);

create table sas_npts_eml_exg
(
    id                         bigint auto_increment
        primary key,
    create_at                  datetime(6)    not null,
    create_by                  bigint         not null,
    update_at                  datetime(6)    null,
    update_by                  bigint         null,
    version                    bigint         null,
    dcl_curr                   varchar(255)   null,
    dcl_qty                    decimal(19, 5) null,
    dcl_total_amt              decimal(19, 5) null,
    dcl_unit                   varchar(255)   null,
    dcl_uprc_amt               decimal(19, 5) null,
    endprd_gds_spcf_model_desc varchar(255)   null,
    exp_qty                    decimal(19, 5) null,
    gde_cd                     varchar(255)   null,
    gds_atr                    varchar(255)   null,
    gds_mtno                   varchar(255)   null,
    gds_nm                     varchar(255)   null,
    gds_seq_no                 int            null,
    lawf_unit                  varchar(255)   null,
    lvyrlf_mode                varchar(255)   null,
    modf_mark                  varchar(255)   null,
    mtpck_endprd_type          varchar(255)   null,
    nat                        varchar(255)   null,
    rmk                        varchar(255)   null,
    secd_lawf_unit             varchar(255)   null,
    seq_no                     varchar(255)   null,
    theor_remain_exp_qty       decimal(19, 5) null,
    sas_npts_eml_head_id       bigint         null,
    constraint FKbktg1l6j94metyvl1c46ofc06
        foreign key (sas_npts_eml_head_id) references sas_npts_eml_head (id)
);

create table sas_npts_eml_img
(
    id                           bigint auto_increment
        primary key,
    create_at                    datetime(6)    not null,
    create_by                    bigint         not null,
    update_at                    datetime(6)    null,
    update_by                    bigint         null,
    version                      bigint         null,
    adjmtr_mark                  varchar(255)   null,
    dcl_curr                     varchar(255)   null,
    dcl_qty                      decimal(19, 5) null,
    dcl_total_amt                decimal(19, 5) null,
    dcl_unit                     varchar(255)   null,
    dcl_uprc_amt                 decimal(19, 5) null,
    endprd_gds_spcf_model_desc   varchar(255)   null,
    exp_consume_qty              decimal(19, 5) null,
    gde_cd                       varchar(255)   null,
    gds_atrcd                    varchar(255)   null,
    gds_mtno                     varchar(255)   null,
    gds_nm                       varchar(255)   null,
    gds_seq_no                   int            null,
    imp_qty                      decimal(19, 5) null,
    lawf_unit                    varchar(255)   null,
    lvyrlf_mode                  varchar(255)   null,
    modf_mark                    varchar(255)   null,
    mtpck_endprd_type            varchar(255)   null,
    natcd                        varchar(255)   null,
    rmk                          varchar(255)   null,
    secd_lawf_unit               varchar(255)   null,
    seq_no                       varchar(255)   null,
    source_mark                  varchar(255)   null,
    theor_remain_exp_consume_qty decimal(19, 5) null,
    theor_remain_imp_qty         decimal(19, 5) null,
    sas_npts_eml_head_id         bigint         null,
    constraint FKfcr8nq4kk90360xwtc4fw4n3t
        foreign key (sas_npts_eml_head_id) references sas_npts_eml_head (id)
);

create table sys_file
(
    id            bigint auto_increment
        primary key,
    create_at     datetime(6)   not null,
    create_by     bigint        not null,
    update_at     datetime(6)   null,
    update_by     bigint        null,
    version       bigint        null,
    content_type  varchar(500)  null,
    directory     varchar(500)  null,
    extension     varchar(50)   null,
    hash          varchar(64)   null,
    name          varchar(500)  null,
    original_name varchar(500)  null,
    root          varchar(100)  null,
    size          bigint        null,
    store_path    varchar(1024) null,
    type          varchar(500)  null
)
    row_format = DYNAMIC;

create table cus_exp_dec
(
    id                   bigint auto_increment
        primary key,
    create_at            datetime(6)                 not null,
    create_by            bigint                      not null,
    update_at            datetime(6)                 null,
    update_by            bigint                      null,
    version              bigint                      null,
    currency             varchar(20)                 null,
    exchange_rate        decimal(18, 8)              null,
    invoice_nos          json                        null,
    no                   varchar(50)                 null,
    remark               varchar(1000)               null,
    status               enum ('DRAFT', 'EFFECTIVE') null,
    total_amount         decimal(18, 8)              null,
    total_boxes          int                         null,
    total_gross_weight   decimal(18, 8)              null,
    total_net_weight     decimal(18, 8)              null,
    total_quantity       int                         null,
    total_value          decimal(18, 8)              null,
    company_id           bigint                      null,
    contract_file_id     bigint                      null,
    customs_form_file_id bigint                      null,
    invoice_file_id      bigint                      null,
    packing_list_file_id bigint                      null,
    constraint UKryy5fupt1rdkjc2lt34m5qd8w
        unique (no),
    constraint FK32a66gq486jqrwii0aia79tnq
        foreign key (packing_list_file_id) references sys_file (id),
    constraint FKbk14f42qq2pqb7gm1wtj0xjwc
        foreign key (company_id) references sys_company (id),
    constraint FKdbx4sgioi43iwovidg6p8020o
        foreign key (contract_file_id) references sys_file (id),
    constraint FKnlxxjwgr2c46rtaeqyomm7pp8
        foreign key (customs_form_file_id) references sys_file (id),
    constraint FKrykum5am6ju3ai6urpjdgdr0b
        foreign key (invoice_file_id) references sys_file (id)
);

create table cus_exp_dec_fee
(
    id              bigint auto_increment
        primary key,
    create_at       datetime(6)    not null,
    create_by       bigint         not null,
    update_at       datetime(6)    null,
    update_by       bigint         null,
    version         bigint         null,
    actual_amount   decimal(18, 8) null,
    expected_amount decimal(18, 8) null,
    fee_type        varchar(255)   null,
    remark          varchar(255)   null,
    cus_exp_dec_id  bigint         null,
    constraint FK5lg1h1atq7cl1l84k0naxtamj
        foreign key (cus_exp_dec_id) references cus_exp_dec (id)
);

create table production_contract
(
    id                    bigint auto_increment
        primary key,
    create_at             datetime(6)                            not null,
    create_by             bigint                                 not null,
    update_at             datetime(6)                            null,
    update_by             bigint                                 null,
    version               bigint                                 null,
    tax_amount            decimal(18, 8)                         null,
    total_amount          decimal(18, 8)                         null,
    total_amount_with_tax decimal(18, 8)                         null,
    clause_content        text                                   null,
    extra_amount          decimal(18, 8)                         null,
    no                    varchar(50)                            null,
    payment_currency      varchar(50)                            null,
    payment_method        varchar(50)                            null,
    payment_term          varchar(100)                           null,
    product_amount        decimal(18, 8)                         null,
    signing_date          date                                   null,
    signing_place         varchar(50)                            null,
    status                enum ('DRAFT', 'EFFECTIVE', 'REVOKED') null,
    tax_rate              decimal(18, 8)                         null,
    total_quantity        int                                    null,
    clause_id             bigint                                 null,
    company_id            bigint                                 null,
    contract_file_id      bigint                                 null,
    customer_id           bigint                                 null,
    factory_id            bigint                                 null,
    receiving_factory_id  bigint                                 null,
    payment_factory_id    bigint                                 null,
    production_factory_id bigint                                 null,
    constraint UKt0kdeuyixiro5edsbxuefjnk4
        unique (no),
    constraint FK1c1ylcjdd6swt2fr35gu54nrt
        foreign key (clause_id) references sys_clause (id),
    constraint FK36es6oqvsdmyxdftc1aq4po1x
        foreign key (receiving_factory_id) references sys_factory (id),
    constraint FK3nru3cqiscn41d8ajh2yvfnv8
        foreign key (contract_file_id) references sys_file (id),
    constraint FK824mq76vcqukkm36juh46mb0h
        foreign key (customer_id) references sys_customer (id),
    constraint FK8uxkk7tu56nrpuh0g6uuo9i8x
        foreign key (payment_factory_id) references sys_factory (id),
    constraint FK9v4j3y0q7k19iq52ekou2t3bg
        foreign key (factory_id) references sys_factory (id),
    constraint FKfbk2xa1oi64incqdgsy4h0aj1
        foreign key (company_id) references sys_company (id),
    constraint FKp3iwjtyy268ipla63scgw68h3
        foreign key (production_factory_id) references sys_factory (id)
);

create table sas_invt_head_file_history
(
    id                   bigint auto_increment
        primary key,
    create_at            datetime(6) not null,
    create_by            bigint      not null,
    update_at            datetime(6) null,
    update_by            bigint      null,
    version              bigint      null,
    sas_npts_eml_head_id bigint      null,
    sys_file_id          bigint      null,
    constraint FK5eip5c7l58upsjh4popbiwhmt
        foreign key (sys_file_id) references sys_file (id),
    constraint FK88h3v1shn9f9ip2scjjhjnm2b
        foreign key (sas_npts_eml_head_id) references sas_npts_eml_head (id)
);

create table sys_forwarder
(
    id                   bigint auto_increment
        primary key,
    create_at            datetime(6)                           not null,
    create_by            bigint                                not null,
    update_at            datetime(6)                           null,
    update_by            bigint                                null,
    version              bigint                                null,
    address              varchar(500)                          null,
    address_en           varchar(500)                          null,
    bank                 varchar(200)                          null,
    bank_account         varchar(100)                          null,
    bank_address         varchar(500)                          null,
    contact_email        varchar(100)                          null,
    contact_name         varchar(100)                          null,
    contact_phone        varchar(100)                          null,
    country              varchar(100)                          null,
    email                varchar(100)                          null,
    fax                  varchar(50)                           null,
    legal_representative varchar(100)                          null,
    name                 varchar(200)                          null,
    name_en              varchar(200)                          null,
    payment_method       varchar(100)                          null,
    payment_term         varchar(100)                          null,
    phone                varchar(50)                           null,
    region               varchar(100)                          null,
    registered_capital   varchar(20)                           null,
    remark               varchar(2000)                         null,
    settlement_currency  varchar(50)                           null,
    short_name           varchar(100)                          null,
    status               enum ('DISABLED', 'DRAFT', 'ENABLED') null,
    swift_code           varchar(50)                           null,
    unified_code         varchar(100)                          null
);

create table delivery_booking
(
    id                       bigint auto_increment
        primary key,
    create_at                datetime(6)                                                                  not null,
    create_by                bigint                                                                       not null,
    update_at                datetime(6)                                                                  null,
    update_by                bigint                                                                       null,
    version                  bigint                                                                       null,
    booked_at                date                                                                         null,
    booking_no               varchar(100)                                                                 null,
    booking_remark           varchar(500)                                                                 null,
    cargo_ready_at           date                                                                         null,
    cargo_ready_remark       varchar(500)                                                                 null,
    currency                 varchar(20)                                                                  null,
    delivered_at             date                                                                         null,
    delivered_remark         varchar(500)                                                                 null,
    fee_allocation_method    enum ('GROSS_WEIGHT', 'NET_WEIGHT', 'QUANTITY', 'VALUE', 'VOLUME')           null,
    good_type                enum ('BULK', 'MATERIAL')                                                    null,
    invoice_nos              json                                                                         null,
    no                       varchar(50)                                                                  null,
    remark                   varchar(1000)                                                                null,
    shipped_at               date                                                                         null,
    shipped_remark           varchar(500)                                                                 null,
    status                   enum ('BOOKED', 'CARGO_READY', 'DELIVERED', 'DRAFT', 'EFFECTIVE', 'SHIPPED') null,
    total_amount             decimal(18, 8)                                                               null,
    total_boxes              int                                                                          null,
    total_container_quantity int                                                                          null,
    total_gross_weight       decimal(18, 8)                                                               null,
    total_net_weight         decimal(18, 8)                                                               null,
    total_quantity           int                                                                          null,
    total_value              decimal(18, 8)                                                               null,
    total_volume             decimal(18, 8)                                                               null,
    customer_id              bigint                                                                       null,
    forwarder_id             bigint                                                                       null,
    total_plan_quantity      int                                                                          null,
    total_stocked_quantity   int                                                                          null,
    trade_mode               enum ('EXPORT', 'IMPORT', 'NO_DECLARATION')                                  null,
    constraint UK526gaysoq58gsjkn2p34v0fp2
        unique (no),
    constraint FKkpw96rt6fhybbwgmim5g2u67w
        foreign key (customer_id) references sys_customer (id),
    constraint FKpp308n2o8ddkfboxd9evukgpk
        foreign key (forwarder_id) references sys_forwarder (id)
);

create table delivery_booking_fee
(
    id                  bigint auto_increment
        primary key,
    create_at           datetime(6)    not null,
    create_by           bigint         not null,
    update_at           datetime(6)    null,
    update_by           bigint         null,
    version             bigint         null,
    actual_amount       decimal(18, 8) null,
    expected_amount     decimal(18, 8) null,
    fee_type            varchar(255)   null,
    remark              varchar(255)   null,
    delivery_booking_id bigint         null,
    currency            varchar(255)   null,
    forwarder_id        bigint         null,
    constraint FK7fxsjswtyr41keme2fkp6iqxj
        foreign key (forwarder_id) references sys_forwarder (id),
    constraint FKo8jboeqh9vbi0wys2jcusnpf8
        foreign key (delivery_booking_id) references delivery_booking (id)
);

create table share_bill_request
(
    id              bigint auto_increment
        primary key,
    create_at       datetime(6)                                                   not null,
    create_by       bigint                                                        not null,
    update_at       datetime(6)                                                   null,
    update_by       bigint                                                        null,
    version         bigint                                                        null,
    advance_payment bit                                                           null,
    fee_type        enum ('DOMESTIC_EXPRESS', 'EXPORT_EXPRESS', 'IMPORT_EXPRESS') null,
    no              varchar(50)                                                   null,
    payee_type      enum ('FORWARDER', 'THIRD_COMPANY')                           null,
    remark          varchar(500)                                                  null,
    status          enum ('DRAFT', 'SUBMITTED')                                   null,
    total_amount    decimal(38, 2)                                                null,
    company_id      bigint                                                        null,
    forwarder_id    bigint                                                        null,
    constraint UKcrpl19uusjl9u003mc0wyn63f
        unique (no),
    constraint FK1u90tys035w4wja3cjg7u93pu
        foreign key (company_id) references sys_company (id),
    constraint FK8mysxnpj5f3tg46f003s30mx9
        foreign key (forwarder_id) references sys_forwarder (id)
);

create table share_logistics_bill
(
    id                    bigint auto_increment
        primary key,
    create_at             datetime(6)                       not null,
    create_by             bigint                            not null,
    update_at             datetime(6)                       null,
    update_by             bigint                            null,
    version               bigint                            null,
    actual_weight         varchar(32)                       null,
    business_date         varchar(32)                       null,
    charge_weight         varchar(32)                       null,
    dept_id               bigint                            null,
    destination           varchar(128)                      null,
    discount_amount       decimal(38, 2)                    null,
    fee_type              varchar(64)                       null,
    origin                varchar(128)                      null,
    original_amount       decimal(38, 2)                    null,
    quantity              int                               null,
    receiver              varchar(64)                       null,
    sender                varchar(64)                       null,
    settle_amount         decimal(38, 2)                    null,
    status                enum ('CONFIRMED', 'UNCONFIRMED') null,
    volume                varchar(32)                       null,
    waybill_no            varchar(64)                       null,
    customer_id           bigint                            null,
    forwarder_id          bigint                            null,
    share_bill_request_id bigint                            null,
    constraint FK40b332h25ub9cpwsry4qifu7o
        foreign key (customer_id) references sys_customer (id),
    constraint FKb24g753xd9xl3mnigdb759yii
        foreign key (forwarder_id) references sys_forwarder (id),
    constraint FKhkdqbn30cc31plu4pdenwa93y
        foreign key (share_bill_request_id) references share_bill_request (id)
);

create table sys_material_type
(
    id          bigint auto_increment
        primary key,
    create_at   datetime(6)                                 not null,
    create_by   bigint                                      not null,
    update_at   datetime(6)                                 null,
    update_by   bigint                                      null,
    version     bigint                                      null,
    category    enum ('ACCESSORY', 'FABRIC')                null,
    code        varchar(500)                                null,
    description varchar(500)                                null,
    name        varchar(200)                                null,
    nature      enum ('CUTTING', 'PACKAGING', 'PRODUCTION') null,
    parent_id   bigint                                      null,
    path        varchar(500)                                null
)
    row_format = DYNAMIC;

create table sys_role
(
    id          bigint auto_increment
        primary key,
    create_at   datetime(6)                                              not null,
    create_by   bigint                                                   not null,
    update_at   datetime(6)                                              null,
    update_by   bigint                                                   null,
    version     bigint                                                   null,
    data_scope  enum ('ALL', 'CUSTOM', 'DEPT', 'DEPT_AND_CHILD', 'SELF') null,
    menu_ids    json                                                     null,
    name        varchar(100)                                             not null,
    remark      varchar(500)                                             null,
    status      enum ('DISABLED', 'DRAFT', 'ENABLED')                    null,
    permissions text                                                     null
)
    row_format = DYNAMIC;

create table sys_serial
(
    id                  bigint auto_increment
        primary key,
    current_sequence    int         not null,
    date                date        not null,
    last_generated_time datetime(6) null,
    order_type          varchar(50) null
)
    row_format = DYNAMIC;

create table sys_style
(
    id                bigint auto_increment
        primary key,
    create_at         datetime(6)                           not null,
    create_by         bigint                                not null,
    update_at         datetime(6)                           null,
    update_by         bigint                                null,
    version           bigint                                null,
    customer_style_no varchar(100)                          null,
    internal_style_no varchar(100)                          null,
    remark            varchar(2000)                         null,
    style_description varchar(500)                          null,
    style_name        varchar(200)                          null,
    style_season      varchar(50)                           null,
    style_year        int                                   null,
    customer_id       bigint                                null,
    status            enum ('DISABLED', 'DRAFT', 'ENABLED') null,
    style_image_url   varchar(500)                          null,
    style_no          varchar(100)                          null,
    garment_unit      varchar(20)                           null,
    constraint uk_customer_style_season_year
        unique (customer_id, style_no, style_season, style_year),
    constraint FKqk20rue2y8y4gixf0p1lp9k2j
        foreign key (customer_id) references sys_customer (id)
);

create table bulk_bom
(
    id            bigint auto_increment
        primary key,
    create_at     datetime(6)                           not null,
    create_by     bigint                                not null,
    update_at     datetime(6)                           null,
    update_by     bigint                                null,
    version       bigint                                null,
    colors        json                                  null,
    completed_qty decimal(18, 8)                        null,
    demand_qty    decimal(18, 8)                        null,
    no            varchar(50)                           null,
    pos           json                                  null,
    remark        varchar(255)                          null,
    sizes         json                                  null,
    status        enum ('CLOSED', 'DRAFT', 'EFFECTIVE') null,
    customer_id   bigint                                null,
    style_id      bigint                                null,
    constraint UK5h3lt22cwty8hq2gscfbp5ts9
        unique (no),
    constraint FK6c4d7dfqpj8qi2ej9y4lblb92
        foreign key (style_id) references sys_style (id),
    constraint FKbt1w8jvcj8pd7vqpxy08wn0gg
        foreign key (customer_id) references sys_customer (id)
);

create table bulk_bom_group
(
    id                       bigint auto_increment
        primary key,
    create_at                datetime(6) not null,
    create_by                bigint      not null,
    update_at                datetime(6) null,
    update_by                bigint      null,
    version                  bigint      null,
    config_by_color          bit         null,
    config_by_order          bit         null,
    config_by_size           bit         null,
    is_consumption_separated bit         null,
    is_default               bit         null,
    skus                     json        null,
    bom_id                   bigint      null,
    customer_id              bigint      null,
    style_id                 bigint      null,
    constraint FKflkfptlt4te840mses47b1j2u
        foreign key (customer_id) references sys_customer (id),
    constraint FKrhf2eyeh4qkfh3s16prquocnf
        foreign key (bom_id) references bulk_bom (id),
    constraint FKsh479bwrtuo3nfab2nmsfurlr
        foreign key (style_id) references sys_style (id)
);

create table bulk_budget
(
    id            bigint auto_increment
        primary key,
    create_at     datetime(6)                            not null,
    create_by     bigint                                 not null,
    update_at     datetime(6)                            null,
    update_by     bigint                                 null,
    version       bigint                                 null,
    accessory_fee decimal(18, 8)                         null,
    exchange_rate decimal(18, 8)                         null,
    fabric_fee    decimal(18, 8)                         null,
    no            varchar(50)                            null,
    remark        varchar(255)                           null,
    status        enum ('DRAFT', 'EFFECTIVE', 'REVOKED') null,
    tax_rate      decimal(18, 8)                         null,
    customer_id   bigint                                 null,
    style_id      bigint                                 null,
    constraint UK93slmx1r9oplty7os6mmkb1vm
        unique (no),
    constraint FKdv6edo7gpplwloms4n7v2msis
        foreign key (style_id) references sys_style (id),
    constraint FKs1wmk79m1ddjb52b5hf84r9nr
        foreign key (customer_id) references sys_customer (id)
);

create table bulk_budget_item
(
    id             bigint auto_increment
        primary key,
    create_at      datetime(6)    not null,
    create_by      bigint         not null,
    update_at      datetime(6)    null,
    update_by      bigint         null,
    version        bigint         null,
    accessory_fee  decimal(18, 8) null,
    commission     decimal(18, 8) null,
    fabric_fee     decimal(18, 8) null,
    fob_cost       decimal(18, 8) null,
    gp             decimal(18, 8) null,
    management_fee decimal(18, 8) null,
    other_fee      decimal(18, 8) null,
    processing_fee decimal(18, 8) null,
    shipping_fee   decimal(18, 8) null,
    tax            decimal(18, 8) null,
    total_fee      decimal(18, 8) null,
    unit_price     decimal(18, 8) null,
    unit_profit    decimal(18, 8) null,
    bulk_budget_id bigint         null,
    bulk_order_id  bigint         null,
    constraint UKl894c2gx1na5xvfw8ymu9ibqn
        unique (bulk_order_id),
    constraint FKgvykn5wsw4mm7o3um2k27xbn9
        foreign key (bulk_budget_id) references bulk_budget (id)
);

create table bulk_quotation
(
    id              bigint auto_increment
        primary key,
    create_at       datetime(6)                 not null,
    create_by       bigint                      not null,
    update_at       datetime(6)                 null,
    update_by       bigint                      null,
    version         bigint                      null,
    attachment      varchar(500)                null,
    color           varchar(100)                null,
    currency        varchar(50)                 null,
    gp              decimal(20, 2)              null,
    incoterms       varchar(50)                 null,
    is_return       bit                         null,
    no              varchar(50)                 null,
    product_name    varchar(100)                null,
    qty             int                         null,
    quotation_round int                         null,
    remark          varchar(500)                null,
    season          varchar(50)                 null,
    status          enum ('DRAFT', 'EFFECTIVE') null,
    unit_cost       decimal(20, 2)              null,
    unit_price      decimal(20, 2)              null,
    customer_id     bigint                      null,
    style_id        bigint                      null,
    constraint UKh4u9u3f3yyrsugorygpu33cv3
        unique (no),
    constraint FK2ejxxpe64xtugvm0jfr6o8prl
        foreign key (style_id) references sys_style (id),
    constraint FKh38prabvkav0wm4d1g23yhetp
        foreign key (customer_id) references sys_customer (id)
);

create table bulk_order
(
    id                     bigint auto_increment
        primary key,
    create_at              datetime(6)                              not null,
    create_by              bigint                                   not null,
    update_at              datetime(6)                              null,
    update_by              bigint                                   null,
    version                bigint                                   null,
    budget_status          enum ('COMPLETED', 'ONGOING', 'PENDING') null,
    color                  varchar(100)                             null,
    currency               varchar(20)                              null,
    delivery_address       varchar(255)                             null,
    delivery_date          date                                     null,
    image                  varchar(500)                             null,
    incoterms              varchar(50)                              null,
    main_composition       varchar(200)                             null,
    main_fabric            varchar(200)                             null,
    no                     varchar(50)                              null,
    order_date             date                                     null,
    payment_method         varchar(50)                              null,
    po                     varchar(50)                              null,
    po_item                varchar(50)                              null,
    product_name           varchar(50)                              null,
    quotation_status       enum ('COMPLETED', 'ONGOING', 'PENDING') null,
    remark                 varchar(500)                             null,
    schedule_status        enum ('COMPLETED', 'ONGOING', 'PENDING') null,
    sizes                  json                                     null,
    status                 enum ('DRAFT', 'EFFECTIVE', 'REVOKED')   null,
    style_description      varchar(500)                             null,
    technic_id             bigint                                   null,
    total_quantity         int                                      null,
    unit                   varchar(255)                             null,
    unit_price             decimal(18, 8)                           null,
    bom_id                 bigint                                   null,
    budget_id              bigint                                   null,
    budget_item_id         bigint                                   null,
    customer_id            bigint                                   null,
    factory_id             bigint                                   null,
    quotation_id           bigint                                   null,
    style_id               bigint                                   null,
    produced_quantity      int                                      null,
    production_status      enum ('COMPLETED', 'ONGOING', 'PENDING') null,
    scheduled_amount       decimal(18, 8)                           null,
    scheduled_quantity     int                                      null,
    total_amount           decimal(18, 8)                           null,
    dept_id                bigint                                   null,
    production_schedule_id bigint                                   null,
    constraint UK31tu054g8bhwehc41x6i4aw9n
        unique (no),
    constraint UK6dx1gam3k82id7w3kl8j7no2k
        unique (budget_item_id),
    constraint FK1k3c0k5vnd96x7030ag6aid7i
        foreign key (budget_item_id) references bulk_budget_item (id),
    constraint FK1tkyhun2lx0avpynucapmevcd
        foreign key (quotation_id) references bulk_quotation (id),
    constraint FK2q8dbar34rtes4al6b7ww819m
        foreign key (customer_id) references sys_customer (id),
    constraint FKdngbp0o5uhb91ftmlj9vcm451
        foreign key (style_id) references sys_style (id),
    constraint FKg7v1k0j4hq8p5unhl9j0i3bah
        foreign key (budget_id) references bulk_budget (id),
    constraint FKjsscq93esd5ei4bv2ad4oiyu1
        foreign key (factory_id) references sys_factory (id),
    constraint FKn0micxgpr3dlkmj5lppfgkxnf
        foreign key (bom_id) references bulk_bom (id)
);

alter table bulk_budget_item
    add constraint FK4ixmex3cdxhyn8vadqpfp3yvq
        foreign key (bulk_order_id) references bulk_order (id);

create table bulk_order_item
(
    id                  bigint auto_increment
        primary key,
    create_at           datetime(6)    not null,
    create_by           bigint         not null,
    update_at           datetime(6)    null,
    update_by           bigint         null,
    version             bigint         null,
    additional_quantity int            null,
    additional_rate     decimal(18, 8) null,
    color               varchar(100)   null,
    delivery_date       date           null,
    is_charge           bit            null,
    is_sample           bit            null,
    original_quantity   int            null,
    remark              varchar(100)   null,
    sample_type         varchar(50)    null,
    size                varchar(50)    null,
    total_quantity      int            null,
    bulk_order_id       bigint         null,
    constraint FKrcep5f4wscw7s9e5wjhq34t4y
        foreign key (bulk_order_id) references bulk_order (id)
);

create table bulk_shipment
(
    id                     bigint auto_increment
        primary key,
    create_at              datetime(6)                                                                                         not null,
    create_by              bigint                                                                                              not null,
    update_at              datetime(6)                                                                                         null,
    update_by              bigint                                                                                              null,
    version                bigint                                                                                              null,
    carton_quantity        int                                                                                                 null,
    carton_type            varchar(100)                                                                                        null,
    cus_exp_dec_id         bigint                                                                                              null,
    cus_exp_request_id     bigint                                                                                              null,
    delivering_status      enum ('BOOKED', 'CARGO_READY', 'COMPLETED', 'DRAFT', 'REQUESTED', 'SHIPPED')                        null,
    delivery_booking_id    bigint                                                                                              null,
    delivery_request_id    bigint                                                                                              null,
    gross_weight           decimal(18, 8)                                                                                      null,
    hanging_method         varchar(100)                                                                                        null,
    incoterms              varchar(50)                                                                                         null,
    invoice_no             varchar(50)                                                                                         null,
    is_final               tinyint(1) default 0                                                                                null,
    is_stocked             tinyint(1) default 0                                                                                null,
    net_weight             decimal(18, 8)                                                                                      null,
    no                     varchar(50)                                                                                         null,
    packing_packing        varchar(100)                                                                                        null,
    payment_method         varchar(20)                                                                                         null,
    production_schedule_id bigint                                                                                              null,
    quantity               int                                                                                                 null,
    remark                 varchar(1000)                                                                                       null,
    ship_date              date                                                                                                null,
    total_amount           decimal(18, 8)                                                                                      null,
    total_gross_weight     decimal(18, 8)                                                                                      null,
    total_net_weight       decimal(18, 8)                                                                                      null,
    total_volume           decimal(18, 8)                                                                                      null,
    transport_type         enum ('AIR_FREIGHT', 'DOMESTIC_LAND', 'INTERNATIONAL_EXPRESS', 'INTERNATIONAL_LAND', 'SEA_FREIGHT') null,
    bulk_order_id          bigint                                                                                              null,
    customer_id            bigint                                                                                              null,
    factory_id             bigint                                                                                              null,
    style_id               bigint                                                                                              null,
    plan_quantity          int                                                                                                 null,
    status                 enum ('ACCEPTED', 'BOOKED', 'CARGO_READY', 'COMPLETED', 'DRAFT', 'REQUESTED', 'SHIPPED')            null,
    stocked_quantity       int                                                                                                 null,
    outbound_factory_id    bigint                                                                                              null,
    taking_factory_id      bigint                                                                                              null,
    ship_quantity          int                                                                                                 null,
    eml_head_id            bigint                                                                                              null,
    constraint UKjax4r564c7sdx66u5s92jl1yo
        unique (no),
    constraint FK64reyexjobx6usrkwny85u8wj
        foreign key (customer_id) references sys_customer (id),
    constraint FK69bd0fwa6814obijpo5cjlvt9
        foreign key (outbound_factory_id) references sys_factory (id),
    constraint FK8kq3m8p7vo8b8xtoy3xg4vcb5
        foreign key (bulk_order_id) references bulk_order (id),
    constraint FKddik88kyuhln4ivsuys2223x4
        foreign key (style_id) references sys_style (id),
    constraint FKerti1kj2j7qcv5atl5cjdabvd
        foreign key (taking_factory_id) references sys_factory (id),
    constraint FKf8u4a1n8xeb647h892me6v3vg
        foreign key (factory_id) references sys_factory (id),
    constraint FKkw1st13d474883ebhsdegku4h
        foreign key (eml_head_id) references sas_npts_eml_head (id)
);

create table bulk_final_account
(
    id               bigint auto_increment
        primary key,
    create_at        datetime(6) not null,
    create_by        bigint      not null,
    update_at        datetime(6) null,
    update_by        bigint      null,
    version          bigint      null,
    no               varchar(50) null,
    bulk_shipment_id bigint      null,
    customer_id      bigint      null,
    constraint UK7pv9lp2f7d0tiqu2gkx6d7q2q
        unique (no),
    constraint FK830hxhg9p9eds2e9visw1mnot
        foreign key (bulk_shipment_id) references bulk_shipment (id),
    constraint FKmoeo8a1696gtp4r8pu207uofi
        foreign key (customer_id) references sys_customer (id)
);

create table bulk_technic
(
    id          bigint auto_increment
        primary key,
    create_at   datetime(6)                 not null,
    create_by   bigint                      not null,
    update_at   datetime(6)                 null,
    update_by   bigint                      null,
    version     bigint                      null,
    description tinytext                    null,
    files       json                        null,
    no          varchar(50)                 null,
    remark      varchar(500)                null,
    status      enum ('DRAFT', 'EFFECTIVE') null,
    customer_id bigint                      null,
    style_id    bigint                      null,
    constraint UK317ihnwipw5e089n8uo67svu
        unique (no),
    constraint FK1n62ycd3vfadvwp8pixad3w4j
        foreign key (customer_id) references sys_customer (id),
    constraint FK9lvy6q9djqcffem71dvpnu96w
        foreign key (style_id) references sys_style (id)
);

create table inventory_transfer_order
(
    id                         bigint auto_increment
        primary key,
    create_at                  datetime(6)                                                      not null,
    create_by                  bigint                                                           not null,
    update_at                  datetime(6)                                                      null,
    update_by                  bigint                                                           null,
    version                    bigint                                                           null,
    no                         varchar(50)                                                      null,
    remark                     varchar(500)                                                     null,
    location_type              enum ('FACTORY', 'WAREHOUSE')                                    null,
    status                     enum ('COMPLETED', 'DRAFT', 'ONGOING', 'REFUSE', 'REVIEW')       null,
    target_location_type       enum ('FACTORY', 'WAREHOUSE')                                    null,
    biz_type                   enum ('FACTORY_CHANGE', 'GARMENT_ALLOCATE', 'PURCHASE_ALLOCATE') null,
    location_factory_id        bigint                                                           null,
    style_id                   bigint                                                           null,
    target_location_factory_id bigint                                                           null,
    constraint UKc743gul9macwc7femmjj4lx9h
        unique (no),
    constraint FKdtt6poiigj64ie7do4fjshitp
        foreign key (target_location_factory_id) references sys_factory (id),
    constraint FKlsydoc4t0073x58jfnivnhwuf
        foreign key (style_id) references sys_style (id),
    constraint FKtgq0rrgbdkcekcnsf7wyerwej
        foreign key (location_factory_id) references sys_factory (id)
);

create table material_dev_order
(
    id           bigint auto_increment
        primary key,
    create_at    datetime(6)                                       not null,
    create_by    bigint                                            not null,
    update_at    datetime(6)                                       null,
    update_by    bigint                                            null,
    version      bigint                                            null,
    accepted_at  datetime(6)                                       null,
    category     enum ('ACCESSORY', 'FABRIC')                      null,
    completed_at datetime(6)                                       null,
    no           varchar(50)                                       null,
    remark       varchar(1000)                                     null,
    season       varchar(50)                                       null,
    status       enum ('COMPLETED', 'DRAFT', 'ONGOING', 'PENDING') null,
    customer_id  bigint                                            null,
    style_id     bigint                                            null,
    constraint UKfwr9aope4d85x9rge5qqgjo61
        unique (no),
    constraint FKhmbmbg3qfw5cp0d0rggwxk1xp
        foreign key (style_id) references sys_style (id),
    constraint FKqi8qeht3yjqnfugnr5v6iiu9b
        foreign key (customer_id) references sys_customer (id)
);

create table material_dev_requirement
(
    id                     bigint auto_increment
        primary key,
    create_at              datetime(6)    not null,
    create_by              bigint         not null,
    update_at              datetime(6)    null,
    update_by              bigint         null,
    version                bigint         null,
    color_requirement      varchar(500)   null,
    delivery_requirement   varchar(500)   null,
    factory_country_region varchar(200)   null,
    garment_post_process   varchar(500)   null,
    garment_style          varchar(200)   null,
    inspection_requirement varchar(1000)  null,
    other_requirement      varchar(1000)  null,
    price_requirement      varchar(500)   null,
    quality_requirement    varchar(1000)  null,
    quantity_requirement   decimal(18, 8) null,
    unit                   varchar(50)    null,
    use_part               varchar(200)   null,
    material_dev_order_id  bigint         null,
    constraint FK4wql199nls6oxobtetckt16bp
        foreign key (material_dev_order_id) references material_dev_order (id)
);

create table material_purchase_order
(
    id          bigint auto_increment
        primary key,
    create_at   datetime(6)                                           not null,
    create_by   bigint                                                not null,
    update_at   datetime(6)                                           null,
    update_by   bigint                                                null,
    version     bigint                                                null,
    category    enum ('ACCESSORY', 'FABRIC')                          null,
    no          varchar(50)                                           null,
    purpose     enum ('PREPARE_FOR_CUSTOMER', 'PREPARE_FOR_INTERNAL') null,
    remark      varchar(500)                                          null,
    season      varchar(50)                                           null,
    status      enum ('DRAFT', 'EFFECTIVE')                           null,
    customer_id bigint                                                null,
    style_id    bigint                                                null,
    constraint UKhsnkfg2fhoxl91ov5nqxgt5hy
        unique (no),
    constraint FK4tb198xpnm0yv636k7n66gvc8
        foreign key (style_id) references sys_style (id),
    constraint FKd3ca5oep8ml9usn8m32h7p5rb
        foreign key (customer_id) references sys_customer (id)
);

create table material_sample_order
(
    id                           bigint auto_increment
        primary key,
    create_at                    datetime(6)                                       not null,
    create_by                    bigint                                            not null,
    update_at                    datetime(6)                                       null,
    update_by                    bigint                                            null,
    version                      bigint                                            null,
    amount                       decimal(18, 8)                                    null,
    apply_category               varchar(50)                                       null,
    business_remark              varchar(1000)                                     null,
    category                     enum ('ACCESSORY', 'FABRIC')                      null,
    currency                     varchar(50)                                       null,
    customer_designated_material bit                                               null,
    dev_remark                   varchar(1000)                                     null,
    expected_delivery_date       date                                              null,
    no                           varchar(50)                                       null,
    quantity                     decimal(18, 8)                                    null,
    sample_bom_id                bigint                                            null,
    sample_order_id              bigint                                            null,
    status                       enum ('COMPLETED', 'DRAFT', 'ONGOING', 'PENDING') null,
    customer_id                  bigint                                            null,
    style_id                     bigint                                            null,
    constraint UKdyvemtxfrp1snfchdusu8q5t3
        unique (no),
    constraint FK5accl4aomygompyosckynakbd
        foreign key (style_id) references sys_style (id),
    constraint FKbsla5maiy4qa8x5h7a42eaa5i
        foreign key (customer_id) references sys_customer (id)
);

create table production_request
(
    id                   bigint auto_increment
        primary key,
    create_at            datetime(6)    not null,
    create_by            bigint         not null,
    update_at            datetime(6)    null,
    update_by            bigint         null,
    version              bigint         null,
    bulk_order_id        bigint         null,
    production_completed bit            null,
    demand_qty           int            null,
    produced_qty         int            null,
    scheduled_qty        int            null,
    schedule_completed   bit            null,
    total_amount         decimal(18, 8) null,
    customer_id          bigint         null,
    style_id             bigint         null,
    constraint FKh9pwc2n9oqwtogd8iobu1it8n
        foreign key (style_id) references sys_style (id),
    constraint FKre23w6f1p4kb46qr10rykmhvt
        foreign key (customer_id) references sys_customer (id)
);

create table production_schedule
(
    id                    bigint auto_increment
        primary key,
    create_at             datetime(6)                              not null,
    create_by             bigint                                   not null,
    update_at             datetime(6)                              null,
    update_by             bigint                                   null,
    version               bigint                                   null,
    actual_cutting_date   date                                     null,
    bulk_order_id         bigint                                   null,
    tax_amount            decimal(18, 8)                           null,
    total_amount          decimal(18, 8)                           null,
    total_amount_with_tax decimal(18, 8)                           null,
    currency              varchar(20)                              null,
    delivered_qty         int                                      null,
    delivery_date         date                                     null,
    extra_amount          decimal(18, 8)                           null,
    first_week_capacity   int                                      null,
    material_ready_date   date                                     null,
    material_release_date date                                     null,
    production_amount     decimal(18, 8)                           null,
    production_start_date date                                     null,
    schedule_qty          int                                      null,
    second_week_capacity  int                                      null,
    status                varchar(222)                             null,
    stock_status          enum ('COMPLETED', 'ONGOING', 'PENDING') null,
    unit_price            decimal(18, 8)                           null,
    contract_id           bigint                                   null,
    customer_id           bigint                                   null,
    factory_id            bigint                                   null,
    request_id            bigint                                   null,
    style_id              bigint                                   null,
    delivery_status       enum ('COMPLETED', 'ONGOING', 'PENDING') null,
    produced_qty          int                                      null,
    eml_head_id           bigint                                   null,
    sas_npts_eml_head_id  bigint                                   null,
    constraint FK33h50kwpktgeim2ij2fxnx8v4
        foreign key (request_id) references production_request (id),
    constraint FK6ndfgplhqogcsexbvv43rg9w3
        foreign key (bulk_order_id) references bulk_order (id),
    constraint FKba5bep61o83gcfo9952aokxnj
        foreign key (contract_id) references production_contract (id),
    constraint FKbvy9lvpy0aitpfbf4yi98ly8b
        foreign key (customer_id) references sys_customer (id),
    constraint FKjihjjtp9oy69uw93o1rj7y0c0
        foreign key (style_id) references sys_style (id),
    constraint FKq0fvithrcr4cp3qitjyo1omjw
        foreign key (eml_head_id) references sas_npts_eml_head (id),
    constraint FKr6sw5uavd3x9b1ci4p4ukk28u
        foreign key (factory_id) references sys_factory (id)
);

create table production_contract_fee
(
    id            bigint auto_increment
        primary key,
    create_at     datetime(6)    not null,
    create_by     bigint         not null,
    update_at     datetime(6)    null,
    update_by     bigint         null,
    version       bigint         null,
    amount        decimal(18, 8) null,
    bulk_order_id bigint         null,
    fee_type      varchar(50)    null,
    remark        varchar(500)   null,
    schedule_id   bigint         null,
    constraint FK5p818x4ir6fxytjtmfg9x74q5
        foreign key (schedule_id) references production_schedule (id)
);

create table production_report
(
    id                    bigint auto_increment
        primary key,
    create_at             datetime(6)  not null,
    create_by             bigint       not null,
    update_at             datetime(6)  null,
    update_by             bigint       null,
    version               bigint       null,
    attendance_count      int          null,
    bulk_order_id         bigint       null,
    color                 varchar(50)  null,
    contract_id           bigint       null,
    cutting_quantity      int          null,
    ironing_quantity      int          null,
    material_release_date date         null,
    offline_quantity      int          null,
    online_quantity       int          null,
    packaging_quantity    int          null,
    production_start_date date         null,
    production_team       varchar(50)  null,
    registered_count      int          null,
    remark                varchar(500) null,
    report_date           date         null,
    customer_id           bigint       null,
    factory_id            bigint       null,
    plan_id               bigint       null,
    schedule_id           bigint       null,
    style_id              bigint       null,
    constraint FK1x9asuohgu3krrb9g3brdjdfx
        foreign key (bulk_order_id) references bulk_order (id),
    constraint FK2gu4mq2uwtvrwtggtwnxqcfby
        foreign key (plan_id) references production_request (id),
    constraint FKcnolpaa1r5aem63hrrwocct0v
        foreign key (customer_id) references sys_customer (id),
    constraint FKe2ne1g3ql72s5u91c7oltshiq
        foreign key (schedule_id) references production_schedule (id),
    constraint FKoc6v7mwcs3gcslv99h5jpgf7u
        foreign key (style_id) references sys_style (id),
    constraint FKr9wseilyfiq5bo2f1e6ch1akg
        foreign key (factory_id) references sys_factory (id)
);

create table sample_order
(
    id                  bigint auto_increment
        primary key,
    create_at           datetime(6)                                                             not null,
    create_by           bigint                                                                  not null,
    update_at           datetime(6)                                                             null,
    update_by           bigint                                                                  null,
    version             bigint                                                                  null,
    charge_currency     varchar(20)                                                             null,
    delivered_quantity  int                                                                     null,
    delivery_date       date                                                                    null,
    no                  varchar(50)                                                             null,
    produced_quantity   int                                                                     null,
    received_quantity   int                                                                     null,
    remark              varchar(2000)                                                           null,
    requirement         varchar(2000)                                                           null,
    result              enum ('ABANDONED', 'CONFIRMING', 'PENDING', 'SATISFIED', 'UNSATISFIED') null,
    round_no            varchar(50)                                                             null,
    status              enum ('CANCELED', 'COMPLETED', 'DRAFT', 'ONGOING')                      null,
    total_charge_amount decimal(18, 8)                                                          null,
    total_quantity      int                                                                     null,
    type                enum ('INITIAL', 'REVISION', 'REWORK')                                  null,
    customer_id         bigint                                                                  null,
    style_id            bigint                                                                  null,
    constraint UKrgwh1fu2xheut7noq4sxudq0j
        unique (no),
    constraint FKerivs1cfxjtlyuc50pe33hjnf
        foreign key (customer_id) references sys_customer (id),
    constraint FKh12p1px4eom9vnq3kdfyiu3sh
        foreign key (style_id) references sys_style (id)
);

create table sample_order_charge
(
    id              bigint auto_increment
        primary key,
    create_at       datetime(6)    not null,
    create_by       bigint         not null,
    update_at       datetime(6)    null,
    update_by       bigint         null,
    version         bigint         null,
    amount          decimal(18, 8) null,
    fee_type        varchar(100)   null,
    remark          varchar(500)   null,
    sample_order_id bigint         null,
    constraint FKn7kra8t7pjjexv3tm8p8dq72f
        foreign key (sample_order_id) references sample_order (id)
);

create table sample_order_delivery
(
    id              bigint auto_increment
        primary key,
    create_at       datetime(6)                 not null,
    create_by       bigint                      not null,
    update_at       datetime(6)                 null,
    update_by       bigint                      null,
    version         bigint                      null,
    delivery_date   date                        null,
    express_no      varchar(100)                null,
    no              varchar(50)                 null,
    quantity        int                         null,
    remark          varchar(2000)               null,
    status          enum ('DELIVERED', 'DRAFT') null,
    sample_order_id bigint                      not null,
    constraint UKdc4yegwbqsx5n0qp15xedt8kf
        unique (no),
    constraint FKp73hk6ipr1k3d5i92ltlva04k
        foreign key (sample_order_id) references sample_order (id)
);

create table sample_order_item
(
    id              bigint auto_increment
        primary key,
    create_at       datetime(6)  not null,
    create_by       bigint       not null,
    update_at       datetime(6)  null,
    update_by       bigint       null,
    version         bigint       null,
    color           varchar(100) null,
    description     varchar(500) null,
    quantity        int          null,
    size            varchar(50)  null,
    sample_order_id bigint       null,
    constraint FK8eo03oyo9exyubu6vi3onlbs2
        foreign key (sample_order_id) references sample_order (id)
);

create table sample_order_receipt
(
    id              bigint auto_increment
        primary key,
    create_at       datetime(6)                 not null,
    create_by       bigint                      not null,
    update_at       datetime(6)                 null,
    update_by       bigint                      null,
    version         bigint                      null,
    no              varchar(50)                 null,
    quantity        int                         null,
    receipt_date    date                        null,
    remark          varchar(2000)               null,
    status          enum ('DRAFT', 'EFFECTIVE') null,
    warehouse       varchar(100)                null,
    sample_order_id bigint                      not null,
    constraint UK4pxeiw48lmecownfvkfoof2h3
        unique (no),
    constraint FKld0pdr1glwmu473v4qynkr5ii
        foreign key (sample_order_id) references sample_order (id)
);

create table sample_production_schedule
(
    id                     bigint auto_increment
        primary key,
    create_at              datetime(6)                                not null,
    create_by              bigint                                     not null,
    update_at              datetime(6)                                null,
    update_by              bigint                                     null,
    version                bigint                                     null,
    produced_quantity      int                                        null,
    required_delivery_date date                                       null,
    status                 enum ('COMPLETED', 'PENDING', 'SCHEDULED') null,
    factory_id             bigint                                     null,
    sample_order_id        bigint                                     null,
    constraint UKflqtu0uay86gy6q4h6mw07shi
        unique (sample_order_id),
    constraint FK5fmj4fs3q2mnpqpfkbuxivmq8
        foreign key (factory_id) references sys_factory (id),
    constraint FKaylhrb2fyag1nd3nr2i19jxku
        foreign key (sample_order_id) references sample_order (id)
);

create table sample_production_report
(
    id                            bigint auto_increment
        primary key,
    create_at                     datetime(6)   not null,
    create_by                     bigint        not null,
    update_at                     datetime(6)   null,
    update_by                     bigint        null,
    version                       bigint        null,
    quantity                      int           null,
    remark                        varchar(2000) null,
    report_date                   date          null,
    sample_production_schedule_id bigint        not null,
    constraint FKooad90l3shs5x1cxerww06lbf
        foreign key (sample_production_schedule_id) references sample_production_schedule (id)
);

create table sample_usage
(
    id              bigint auto_increment
        primary key,
    create_at       datetime(6)                                         not null,
    create_by       bigint                                              not null,
    update_at       datetime(6)                                         null,
    update_by       bigint                                              null,
    version         bigint                                              null,
    destination     varchar(500)                                        null,
    issue_date      date                                                null,
    no              varchar(50)                                         null,
    purpose         enum ('CUSTOMER', 'DISCARD', 'INTERNAL', 'TESTING') null,
    quantity        int                                                 null,
    remark          varchar(2000)                                       null,
    status          enum ('CANCELED', 'DRAFT', 'EFFECTIVE')             null,
    style_name      varchar(200)                                        null,
    customer_id     bigint                                              null,
    sample_order_id bigint                                              null,
    style_id        bigint                                              null,
    constraint UKg8mnrkf9sr9h4mjicxyh6gegn
        unique (no),
    constraint FK9ugp2sfkshtq1k940qxpyxfyq
        foreign key (customer_id) references sys_customer (id),
    constraint FKodpe6qe9qsanr9kmdj59iboy2
        foreign key (sample_order_id) references sample_order (id),
    constraint FKrvi29joqhvdct8qc2c9tl7dam
        foreign key (style_id) references sys_style (id)
);

create table sys_supplier
(
    id                       bigint auto_increment
        primary key,
    create_at                datetime(6)                           not null,
    create_by                bigint                                not null,
    update_at                datetime(6)                           null,
    update_by                bigint                                null,
    version                  bigint                                null,
    address                  varchar(500)                          null,
    address_en               varchar(500)                          null,
    annual_sales             decimal(18, 8)                        null,
    bank                     varchar(200)                          null,
    bank_account             varchar(100)                          null,
    bank_address             varchar(500)                          null,
    company_profile          varchar(2000)                         null,
    contact_email            varchar(100)                          null,
    contact_name             varchar(100)                          null,
    contact_phone            varchar(100)                          null,
    country                  varchar(100)                          null,
    development_channel      varchar(500)                          null,
    employee_number          int                                   null,
    is_accessory             bit                                   null,
    is_bulk                  bit                                   null,
    is_fabric                bit                                   null,
    is_grs_certification     bit                                   null,
    is_oversea               bit                                   null,
    is_sample                bit                                   null,
    legal_representative     varchar(100)                          null,
    major_customers          varchar(500)                          null,
    name                     varchar(200)                          null,
    name_en                  varchar(200)                          null,
    nature                   varchar(100)                          null,
    payment_method           varchar(100)                          null,
    payment_term             varchar(100)                          null,
    phone                    varchar(50)                           null,
    register_date            date                                  null,
    registered_capital       decimal(18, 8)                        null,
    remark                   varchar(2000)                         null,
    requires_advance_payment bit                                   null,
    settlement_currency      varchar(50)                           null,
    short_name               varchar(100)                          null,
    status                   enum ('DISABLED', 'DRAFT', 'ENABLED') null,
    swift_code               varchar(50)                           null,
    tax_number               varchar(100)                          null,
    code                     varchar(50)                           null
)
    row_format = DYNAMIC;

create table export_request_good
(
    id                           bigint auto_increment
        primary key,
    create_at                    datetime(6)    not null,
    create_by                    bigint         not null,
    update_at                    datetime(6)    null,
    update_by                    bigint         null,
    version                      bigint         null,
    bleached_or_unbleached       varchar(100)   null,
    box_count                    int            null,
    brand                        varchar(200)   null,
    color                        varchar(200)   null,
    composition                  varchar(500)   null,
    customs_company              varchar(200)   null,
    customs_product_name         varchar(500)   null,
    customs_quantity             decimal(18, 8) null,
    domestic_source              varchar(200)   null,
    element_seq                  int            null,
    english_product_name         varchar(500)   null,
    english_unit                 varchar(50)    null,
    export_rebate_rate           decimal(18, 8) null,
    export_total_amount          decimal(18, 8) null,
    export_unit_price            decimal(18, 8) null,
    export_usd_amount            decimal(18, 8) null,
    export_usd_unit_price        decimal(18, 8) null,
    filament_or_staple           varchar(100)   null,
    gram_weight                  decimal(18, 8) null,
    gross_weight_kg              decimal(18, 8) null,
    hs_code                      varchar(50)    null,
    hywl_id                      bigint         null,
    material_width               varchar(200)   null,
    net_weight_kg                decimal(18, 8) null,
    nonwoven_liner_manufacturer  varchar(200)   null,
    packing_method               varchar(200)   null,
    payment_method               varchar(100)   null,
    person_in_charge             varchar(100)   null,
    po_no                        varchar(100)   null,
    poids                        varchar(100)   null,
    processing_method            varchar(200)   null,
    product_code                 varchar(100)   null,
    product_name                 varchar(500)   null,
    product_spec                 varchar(500)   null,
    purchase_method              varchar(100)   null,
    purchase_unit_price_with_tax decimal(18, 8) null,
    remark                       text           null,
    roll_or_box_no               varchar(200)   null,
    sea_shipment_detail_id       bigint         null,
    tax_rate                     decimal(18, 8) null,
    total_volume                 decimal(18, 8) null,
    unit                         varchar(50)    null,
    unit_price_excluding_tax     decimal(18, 8) null,
    warehouse_no                 varchar(100)   null,
    woven_or_nonwoven            varchar(100)   null,
    customer_id                  bigint         null,
    export_request_id            bigint         null,
    supplier_id                  bigint         null,
    constraint FK3pac9anodl6mb9nymtabe5pbk
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKiovjakb60lh5932k2tuwu5aes
        foreign key (customer_id) references sys_customer (id),
    constraint FKl1140vrjgd7tfcghghj5i9obk
        foreign key (export_request_id) references export_request (id)
);

create table material_dev_record
(
    id                    bigint auto_increment
        primary key,
    create_at             datetime(6)   not null,
    create_by             bigint        not null,
    update_at             datetime(6)   null,
    update_by             bigint        null,
    version               bigint        null,
    dev_category          varchar(100)  null,
    situation_remark      varchar(1000) null,
    material_dev_order_id bigint        null,
    supplier_id           bigint        null,
    constraint FKa4yd9ohbvvh7stga98d36630e
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKpy222khdhf8ig5fq5y9yykbp5
        foreign key (material_dev_order_id) references material_dev_order (id)
);

create table material_purchase_contract
(
    id                    bigint auto_increment
        primary key,
    create_at             datetime(6)                                                                                     not null,
    create_by             bigint                                                                                          not null,
    update_at             datetime(6)                                                                                     null,
    update_by             bigint                                                                                          null,
    version               bigint                                                                                          null,
    tax_amount            decimal(18, 8)                                                                                  null,
    total_amount          decimal(18, 8)                                                                                  null,
    total_amount_with_tax decimal(18, 8)                                                                                  null,
    clause_content        text                                                                                            null,
    currency              varchar(50)                                                                                     null,
    extra_amount          decimal(18, 8)                                                                                  null,
    incoterms             varchar(50)                                                                                     null,
    light_source          varchar(50)                                                                                     null,
    material_category     enum ('ACCESSORY', 'FABRIC')                                                                    null,
    material_source       enum ('CUSTOMER', 'SELF')                                                                       null,
    no                    varchar(50)                                                                                     null,
    payment_method        varchar(50)                                                                                     null,
    payment_term          varchar(50)                                                                                     null,
    purchase_amount       decimal(18, 8)                                                                                  null,
    purpose               enum ('PREPARE_FOR_CUSTOMER', 'PREPARE_FOR_INTERNAL', 'PURCHASE_FOR_BULK', 'PURCHASE_FOR_SALE') null,
    receivers             json                                                                                            null,
    settlement_status     enum ('COMPLETED', 'ONGOING', 'PENDING')                                                        null,
    signing_place         varchar(50)                                                                                     null,
    status                enum ('DRAFT', 'EFFECTIVE', 'REFUSE', 'REVIEW', 'REVOKED')                                      null,
    tax_rate              decimal(18, 8)                                                                                  null,
    clause_id             bigint                                                                                          null,
    company_id            bigint                                                                                          null,
    contract_file_id      bigint                                                                                          null,
    customer_id           bigint                                                                                          null,
    supplier_id           bigint                                                                                          null,
    is_customer_specified tinyint(1) default 0                                                                            null,
    constraint UKa0e0y9g82qtge6plurqvraosc
        unique (no),
    constraint FK4d3dtrvp76v14gkuur9vaw8yr
        foreign key (company_id) references sys_company (id),
    constraint FKbfo5lug7l0r05dm1j6smr406x
        foreign key (clause_id) references sys_clause (id),
    constraint FKbtx6y6htq8eyx5ys8jcc53hpk
        foreign key (customer_id) references sys_customer (id),
    constraint FKfw6wo783x455rpyhds7kc4y34
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKmeupnqyaslhyg2owjqlr0xf4s
        foreign key (contract_file_id) references sys_file (id)
);

create table material_purchase_receipt
(
    id                bigint auto_increment
        primary key,
    create_at         datetime(6)                             not null,
    create_by         bigint                                  not null,
    update_at         datetime(6)                             null,
    update_by         bigint                                  null,
    version           bigint                                  null,
    contract_id       bigint                                  null,
    material_category enum ('ACCESSORY', 'FABRIC')            null,
    no                varchar(50)                             null,
    receive_date      date                                    null,
    receiver          varchar(100)                            null,
    remark            varchar(500)                            null,
    status            enum ('CANCELED', 'DRAFT', 'EFFECTIVE') null,
    supplier_id       bigint                                  null,
    constraint UK3btvrspr4ja857fix10flfs6s
        unique (no),
    constraint FKlthd1ixccb2u2ch9ft22je4hi
        foreign key (supplier_id) references sys_supplier (id)
);

create table material_purchase_return
(
    id                bigint auto_increment
        primary key,
    create_at         datetime(6)                             not null,
    create_by         bigint                                  not null,
    update_at         datetime(6)                             null,
    update_by         bigint                                  null,
    version           bigint                                  null,
    contract_id       bigint                                  null,
    material_category enum ('ACCESSORY', 'FABRIC')            null,
    no                varchar(50)                             null,
    reason            varchar(500)                            not null,
    receipt_id        bigint                                  null,
    remark            varchar(500)                            null,
    return_date       date                                    null,
    status            enum ('CANCELED', 'DRAFT', 'EFFECTIVE') null,
    supplier_id       bigint                                  null,
    constraint UKka3djmboc7tb37318klskfqfh
        unique (no),
    constraint FKmxm4teas3txjwfk4rikb102cl
        foreign key (supplier_id) references sys_supplier (id)
);

create table material_register_order
(
    id                     bigint auto_increment
        primary key,
    create_at              datetime(6)                                 not null,
    create_by              bigint                                      not null,
    update_at              datetime(6)                                 null,
    update_by              bigint                                      null,
    version                bigint                                      null,
    base_unit              varchar(50)                                 null,
    category               enum ('ACCESSORY', 'FABRIC')                null,
    composition            varchar(100)                                null,
    composition_en         varchar(200)                                null,
    construction           varchar(100)                                null,
    conversion_rate        decimal(18, 8)                              null,
    customer_article       varchar(100)                                null,
    density                varchar(100)                                null,
    invoice_name           varchar(200)                                null,
    invoice_name_en        varchar(300)                                null,
    minimum_order_quantity decimal(18, 8)                              null,
    nature                 enum ('CUTTING', 'PACKAGING', 'PRODUCTION') null,
    no                     varchar(50)                                 null,
    path                   varchar(500)                                null,
    production_cycle_days  int                                         null,
    purchase_currency      varchar(20)                                 null,
    purchase_unit          varchar(50)                                 null,
    remark                 varchar(255)                                null,
    source                 enum ('CUSTOMER', 'SELF')                   null,
    status                 enum ('DRAFT', 'EFFECTIVE')                 null,
    supplier_article       varchar(100)                                null,
    technique              varchar(200)                                null,
    type                   varchar(500)                                null,
    weight                 decimal(18, 8)                              null,
    customer_id            bigint                                      null,
    supplier_id            bigint                                      null,
    is_customer_specified  tinyint(1) default 0                        null,
    constraint UKiufh60py1uioqsfadu56hrd7y
        unique (no),
    constraint FKdxsk2553n7ok6lgenl2io4it0
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKlnjenfgtcxssps7b7cfhe0wff
        foreign key (customer_id) references sys_customer (id)
);

create table material_register_order_item
(
    id               bigint auto_increment
        primary key,
    create_at        datetime(6)    not null,
    create_by        bigint         not null,
    update_at        datetime(6)    null,
    update_by        bigint         null,
    version          bigint         null,
    color            varchar(100)   null,
    color_en         varchar(100)   null,
    exclusive_price  bit            null,
    internal_article varchar(100)   null,
    material_id      bigint         null,
    price            decimal(18, 8) null,
    special_price    bit            null,
    specification    varchar(100)   null,
    order_id         bigint         null,
    constraint FK20ydb7vjj1dqm7l0yeff4noy6
        foreign key (order_id) references material_register_order (id)
);

create table material_sample_order_item
(
    id                      bigint auto_increment
        primary key,
    create_at               datetime(6)                       not null,
    create_by               bigint                            not null,
    update_at               datetime(6)                       null,
    update_by               bigint                            null,
    version                 bigint                            null,
    apply_qty               decimal(18, 8)                    null,
    bulk_unit_price         decimal(18, 8)                    null,
    color                   varchar(100)                      null,
    currency                varchar(50)                       null,
    delivery_date           date                              null,
    demand_qty              decimal(18, 8)                    null,
    dev_requirement         varchar(1000)                     null,
    invoice_type            enum ('NONE', 'NORMAL', 'VAT')    null,
    material_code           varchar(100)                      null,
    other_fee               decimal(18, 8)                    null,
    pilot_run_fee           decimal(18, 8)                    null,
    plate_fee               decimal(18, 8)                    null,
    remark                  varchar(500)                      null,
    sample_category         varchar(50)                       null,
    sample_fee              decimal(18, 8)                    null,
    sample_fee_apply_amount decimal(18, 8)                    null,
    sample_fee_total        decimal(18, 8)                    null,
    sample_qty              int                               null,
    sample_unit_price       decimal(18, 8)                    null,
    saved_amount            decimal(18, 8)                    null,
    settlement_method       enum ('CASH', 'FREE', 'TRANSFER') null,
    unit_consumption        decimal(18, 8)                    null,
    use_unit                varchar(20)                       null,
    order_id                bigint                            null,
    supplier_id             bigint                            null,
    constraint FKmfk3ua3xi9q8jhx78likj1k6f
        foreign key (order_id) references material_sample_order (id),
    constraint FKoyitvbncfogopi0c2446pgbrq
        foreign key (supplier_id) references sys_supplier (id)
);

create table sys_material
(
    id                     bigint auto_increment
        primary key,
    create_at              datetime(6)                                 not null,
    create_by              bigint                                      not null,
    update_at              datetime(6)                                 null,
    update_by              bigint                                      null,
    version                bigint                                      null,
    base_unit              varchar(50)                                 null,
    category               enum ('ACCESSORY', 'FABRIC')                null,
    code                   varchar(200)                                null,
    color                  varchar(100)                                null,
    composition            varchar(100)                                null,
    conversion_rate        decimal(18, 8)                              null,
    customs_name           varchar(200)                                null,
    internal_material_no   varchar(100)                                null,
    invoice_name           varchar(200)                                null,
    nature                 enum ('CUTTING', 'PACKAGING', 'PRODUCTION') null,
    path                   varchar(500)                                null,
    purchase_currency      varchar(20)                                 null,
    purchase_unit          varchar(50)                                 null,
    remark                 varchar(255)                                null,
    schema_version         int                                         null,
    source                 enum ('CUSTOMER', 'SELF')                   null,
    specification          varchar(100)                                null,
    status                 enum ('DISABLED', 'DRAFT', 'ENABLED')       null,
    supplier_material_no   varchar(100)                                null,
    type                   varchar(500)                                null,
    weight                 decimal(18, 8)                              null,
    width                  varchar(100)                                null,
    supplier_id            bigint                                      null,
    construction           varchar(100)                                null,
    customer_article       varchar(100)                                null,
    density                varchar(100)                                null,
    internal_article       varchar(100)                                null,
    minimum_order_quantity decimal(18, 8)                              null,
    production_cycle_days  int                                         null,
    supplier_article       varchar(100)                                null,
    technique              varchar(200)                                null,
    customer_id            bigint                                      null,
    color_en               varchar(100)                                null,
    composition_en         varchar(200)                                null,
    exclusive_price        bit                                         null,
    invoice_name_en        varchar(300)                                null,
    price                  decimal(18, 8)                              null,
    special_price          bit                                         null,
    material_type_id       bigint                                      null,
    type_id                bigint                                      null,
    is_customer_specified  tinyint(1) default 0                        null,
    constraint UKlpnbydg2g9m2egjev9b5g5fj3
        unique (code),
    constraint FK96ofgxlkjr54viihr8ilqked9
        foreign key (customer_id) references sys_customer (id),
    constraint FK9o6r1nknibuqkqba9a9m7ceqv
        foreign key (material_type_id) references sys_material_type (id),
    constraint FKbldb7nnhpkkxo50cj5u454bb8
        foreign key (type_id) references sys_material_type (id),
    constraint FKthn309oq4pmdusv569sqf6p4h
        foreign key (supplier_id) references sys_supplier (id)
)
    row_format = DYNAMIC;

create table bulk_bom_material
(
    id                       bigint auto_increment
        primary key,
    create_at                datetime(6)                                        not null,
    create_by                bigint                                             not null,
    update_at                datetime(6)                                        null,
    update_by                bigint                                             null,
    version                  bigint                                             null,
    purchase_type            tinyint                                            null,
    category                 enum ('ACCESSORY', 'FABRIC')                       null,
    consumptions             json                                               null,
    customer_material_code   varchar(100)                                       null,
    is_consumption_separated bit                                                null,
    is_customer_specified    bit                                                null,
    is_sku_based             bit                                                null,
    name                     varchar(200)                                       null,
    order_consumption        decimal(18, 8)                                     null,
    part                     varchar(255)                                       null,
    progress                 enum ('COMPLETED', 'EXEMPT', 'ONGOING', 'PENDING') null,
    quotation_consumption    decimal(18, 8)                                     null,
    remark                   varchar(500)                                       null,
    sku_configs              json                                               null,
    sort_num                 int                                                null,
    status                   enum ('CANCELED', 'CONFIRMED', 'DRAFT')            null,
    type                     varchar(255)                                       null,
    bom_id                   bigint                                             null,
    group_id                 bigint                                             null,
    material_id              bigint                                             null,
    constraint FKccbi2exce68vyeqfumav31by8
        foreign key (group_id) references bulk_bom_group (id),
    constraint FKq4shtfhsxtm2rj06ujhqnhc9r
        foreign key (material_id) references sys_material (id),
    constraint FKssxk910d9xtytanfj6p05d613
        foreign key (bom_id) references bulk_bom (id),
    check (`purchase_type` between 0 and 2)
);

create table bulk_budget_material
(
    id                       bigint auto_increment
        primary key,
    create_at                datetime(6)                  not null,
    create_by                bigint                       not null,
    update_at                datetime(6)                  null,
    update_by                bigint                       null,
    version                  bigint                       null,
    amount_excluding_tax     decimal(18, 8)               null,
    amount_including_tax     decimal(18, 8)               null,
    category                 enum ('ACCESSORY', 'FABRIC') null,
    consumption              decimal(18, 8)               null,
    conversion_rate          decimal(18, 8)               null,
    exchange_rate            decimal(18, 8)               null,
    material_code            varchar(200)                 null,
    material_color           varchar(100)                 null,
    material_name            varchar(200)                 null,
    material_specification   varchar(200)                 null,
    name                     varchar(200)                 null,
    part                     varchar(255)                 null,
    purchase_currency        varchar(20)                  null,
    purchase_price           decimal(18, 8)               null,
    remark                   varchar(500)                 null,
    tax_rate                 decimal(18, 8)               null,
    usd_amount_excluding_tax decimal(18, 8)               null,
    usd_amount_including_tax decimal(18, 8)               null,
    use_unit                 varchar(50)                  null,
    budget_id                bigint                       null,
    material_id              bigint                       null,
    constraint FK59ygv4bxfg2c8bxxdcf7891fg
        foreign key (budget_id) references bulk_budget (id),
    constraint FKo8oc49ua0u2w5xg857hx1aiih
        foreign key (material_id) references sys_material (id)
);

create table inventory
(
    id                          bigint auto_increment
        primary key,
    rel_bulk_order_id           bigint                                         null,
    rel_material_purchase_id    bigint                                         null,
    rel_purchase_order_id       bigint                                         null,
    rel_sample_order_id         bigint                                         null,
    rel_sample_order_receipt_id bigint                                         null,
    rel_sample_receipt_id       bigint                                         null,
    rel_sample_receipt_item_id  bigint                                         null,
    source                      tinyint                                        null,
    rel_transfer_id             bigint                                         null,
    type                        tinyint                                        null,
    is_empty                    bit                                            null,
    location_type               enum ('FACTORY', 'WAREHOUSE')                  null,
    is_locked                   bit                                            null,
    available_qty               decimal(38, 2)                                 null,
    locked_qty                  decimal(38, 2)                                 null,
    total_qty                   decimal(38, 2)                                 null,
    is_shared                   bit                                            null,
    status                      enum ('EMPTY', 'NORMAL')                       null,
    stock_in_time               datetime(6)                                    null,
    stock_out_time              datetime(6)                                    null,
    total_value                 decimal(38, 2)                                 null,
    unit_color                  varchar(100)                                   null,
    unit_size                   varchar(50)                                    null,
    unit_type                   enum ('GARMENT', 'MATERIAL', 'SAMPLE_GARMENT') null,
    unit_price                  decimal(38, 2)                                 null,
    version                     bigint                                         null,
    rel_customer_id             bigint                                         null,
    style_id                    bigint                                         null,
    location_factory_id         bigint                                         null,
    unit_material_id            bigint                                         null,
    unit_style_id               bigint                                         null,
    unit_supplier_id            bigint                                         null,
    constraint FK88e36kotf6axvmugd702kbxfb
        foreign key (location_factory_id) references sys_factory (id),
    constraint FKgyvysq53cmr927k6cpljbvbi9
        foreign key (style_id) references sys_style (id),
    constraint FKj125qiepre41lpb7tlhqgjf78
        foreign key (unit_supplier_id) references sys_supplier (id),
    constraint FKo05n0kc555byn175w2p4c1dtl
        foreign key (unit_material_id) references sys_material (id),
    constraint FKq261f9viqg7spi6yn1cpxd1jq
        foreign key (rel_customer_id) references sys_customer (id),
    constraint FKsusrkbmx3jek0dgqgemt6kdjf
        foreign key (unit_style_id) references sys_style (id),
    check (`source` between 0 and 4),
    check (`type` between 0 and 3)
);

create table inventory_lock
(
    id           bigint auto_increment
        primary key,
    date         date           null,
    no           bigint         null,
    sub          bigint         null,
    type         varchar(255)   null,
    lock_time    datetime(6)    null,
    qty          decimal(38, 2) null,
    release_time datetime(6)    null,
    version      bigint         null,
    inventory_id bigint         null,
    constraint FK3wt8sygmbhjtkw5qj4si6ys8m
        foreign key (inventory_id) references inventory (id)
);

create table inventory_log
(
    id                                 bigint auto_increment
        primary key,
    change_qty                         decimal(38, 2)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             null,
    inventory_collate_order_id         bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    inventory_collate_order_item_id    bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    inventory_transfer_order_id        bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    inventory_transfer_order_item_id   bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    log_time                           datetime(6)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                null,
    rel_material_purchase_id           bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    material_purchase_receipt_id       bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    material_purchase_receipt_item_id  bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    material_purchase_return_id        bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    material_purchase_return_item_id   bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    material_transfer_id               bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    operation                          enum ('ADJUSTMENT', 'COLLATE', 'FACTORY_MATERIAL_REMAIN', 'FACTORY_MATERIAL_REMAIN_CANCEL', 'IN_FACTORY_MATERIAL_FORWARD', 'IN_PURCHASE_TRANSFER', 'MATERIAL_PURCHASE_RECEIPT', 'MATERIAL_PURCHASE_RECEIPT_CANCEL', 'MATERIAL_PURCHASE_RETURN', 'MATERIAL_PURCHASE_RETURN_CANCEL', 'OUT_FACTORY_MATERIAL_FORWARD', 'OUT_PURCHASE_TRANSFER', 'OUT_PURCHASE_TRANSFER_CANCEL', 'SAMPLE_GARMENT_DELIVERY', 'SAMPLE_GARMENT_DELIVERY_CANCEL', 'SAMPLE_GARMENT_RECEIPT', 'SAMPLE_GARMENT_RECEIPT_CANCEL', 'SAMPLE_GARMENT_USAGE', 'SAMPLE_GARMENT_USAGE_CANCEL') null,
    production_material_return_id      bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    production_material_return_item_id bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    production_schedule_id             bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    sample_order_delivery_id           bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    sample_order_id                    bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    sample_order_receipt_id            bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    sample_receipt_id                  bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    sample_receipt_item_id             bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    sample_usage_id                    bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    sample_usage_item_id               bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    way                                enum ('IN', 'OUT')                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         null,
    inventory_id                       bigint                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     null,
    constraint FK94wwwrqv68p9ihbut7ntw6807
        foreign key (inventory_id) references inventory (id)
);

create table inventory_transfer_order_item
(
    id                   bigint auto_increment
        primary key,
    create_at            datetime(6)    not null,
    create_by            bigint         not null,
    update_at            datetime(6)    null,
    update_by            bigint         null,
    version              bigint         null,
    bulk_material_id     bigint         null,
    bulk_order_id        bigint         null,
    material_transfer_id bigint         null,
    purchase_order_id    bigint         null,
    quantity             decimal(18, 8) null,
    source_inventory_id  bigint         null,
    unit_price           decimal(18, 8) null,
    customer_id          bigint         null,
    material_id          bigint         null,
    style_id             bigint         null,
    supplier_id          bigint         null,
    transfer_id          bigint         null,
    constraint FKc2i1ravulrqvivrnd5ihq9ruv
        foreign key (style_id) references sys_style (id),
    constraint FKh9hewne48gpbe9cmxpwnjkjw4
        foreign key (transfer_id) references inventory_transfer_order (id),
    constraint FKhicr6aof2sce5xnis57hx4v2c
        foreign key (material_id) references sys_material (id),
    constraint FKjh2bd2gispyuyerjwoupbk9j8
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKk4cjriqhvpu4lfajieyfknobx
        foreign key (customer_id) references sys_customer (id)
);

create table material_purchase_order_item
(
    id          bigint auto_increment
        primary key,
    create_at   datetime(6)                  not null,
    create_by   bigint                       not null,
    update_at   datetime(6)                  null,
    update_by   bigint                       null,
    version     bigint                       null,
    category    enum ('ACCESSORY', 'FABRIC') null,
    quantity    decimal(18, 8)               null,
    remark      varchar(500)                 null,
    material_id bigint                       null,
    order_id    bigint                       null,
    supplier_id bigint                       null,
    constraint FKgeqtdnt5homb0hii4py4havvw
        foreign key (material_id) references sys_material (id),
    constraint FKm6sacbo6u4rmos1r98vq9ds9g
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKnx2ah3fqx8t534qt13fgnfm1c
        foreign key (order_id) references material_purchase_order (id)
);

create table material_purchase_receipt_item
(
    id                 bigint auto_increment
        primary key,
    create_at          datetime(6)          not null,
    create_by          bigint               not null,
    update_at          datetime(6)          null,
    update_by          bigint               null,
    version            bigint               null,
    bulk_material_id   bigint               null,
    bulk_order_id      bigint               null,
    is_final           tinyint(1) default 0 null,
    purchase_id        bigint               null,
    purchase_order_id  bigint               null,
    receive_qty        decimal(18, 8)       null,
    remark             varchar(500)         null,
    returned_qty       decimal(18, 8)       null,
    material_id        bigint               null,
    receipt_id         bigint               null,
    receive_factory_id bigint               null,
    supplier_id        bigint               null,
    constraint FK333fuxvg72eygmax7f3a17gkx
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKb05ktnluwihblukfgcwf3vhi7
        foreign key (receive_factory_id) references sys_factory (id),
    constraint FKc0m3ttm4mv803fangn4q0wjed
        foreign key (receipt_id) references material_purchase_receipt (id),
    constraint FKd27k65nim6c6gsxt6byneqv3l
        foreign key (material_id) references sys_material (id)
);

create table material_purchase_return_item
(
    id                          bigint auto_increment
        primary key,
    create_at                   datetime(6)    not null,
    create_by                   bigint         not null,
    update_at                   datetime(6)    null,
    update_by                   bigint         null,
    version                     bigint         null,
    bulk_material_id            bigint         null,
    bulk_order_id               bigint         null,
    purchase_id                 bigint         null,
    receipt_item_id             bigint         null,
    return_qty                  decimal(18, 8) null,
    material_id                 bigint         null,
    material_purchase_return_id bigint         null,
    receive_factory_id          bigint         null,
    supplier_id                 bigint         null,
    constraint FK3ohr8w90ckmjvheoi10d495b0
        foreign key (material_id) references sys_material (id),
    constraint FKfk1l6wg62qc81mckhcbwrjwyf
        foreign key (material_purchase_return_id) references material_purchase_return (id),
    constraint FKijhx407y6g7kgpq92h4j0e897
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKrauf9bsv9812erxqws9mluea1
        foreign key (receive_factory_id) references sys_factory (id)
);

create table material_request
(
    id                    bigint auto_increment
        primary key,
    create_at             datetime(6)                                                                                     not null,
    create_by             bigint                                                                                          not null,
    update_at             datetime(6)                                                                                     null,
    update_by             bigint                                                                                          null,
    version               bigint                                                                                          null,
    bulk_bom_id           bigint                                                                                          null,
    bulk_material_id      bigint                                                                                          null,
    bulk_order_id         bigint                                                                                          null,
    is_completable        tinyint(1) default 0                                                                            null,
    is_completed          tinyint(1) default 0                                                                            null,
    purchase_order_id     bigint                                                                                          null,
    purpose               enum ('PREPARE_FOR_CUSTOMER', 'PREPARE_FOR_INTERNAL', 'PURCHASE_FOR_BULK', 'PURCHASE_FOR_SALE') null,
    demand_qty            decimal(18, 8)                                                                                  null,
    pending_qty           decimal(18, 8)                                                                                  null,
    purchase_qty          decimal(18, 8)                                                                                  null,
    transfer_qty          decimal(18, 8)                                                                                  null,
    status                enum ('EFFECTIVE', 'INVALID')                                                                   null,
    customer_id           bigint                                                                                          null,
    material_id           bigint                                                                                          null,
    style_id              bigint                                                                                          null,
    supplier_id           bigint                                                                                          null,
    is_customer_specified tinyint(1) default 0                                                                            null,
    constraint FK3583lgpb1mca0inxwi9c95mf
        foreign key (material_id) references sys_material (id),
    constraint FKcide59bxpw8w58n6po8tkg6go
        foreign key (style_id) references sys_style (id),
    constraint FKioo4h10jt4mfqs0stysnvkjbs
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKpmmwyldceqpw68x06wof2vn6y
        foreign key (customer_id) references sys_customer (id)
);

create table material_purchase_contract_entry
(
    id                    bigint auto_increment
        primary key,
    create_at             datetime(6)    not null,
    create_by             bigint         not null,
    update_at             datetime(6)    null,
    update_by             bigint         null,
    version               bigint         null,
    bulk_order_id         bigint         null,
    tax_amount            decimal(18, 8) null,
    total_amount          decimal(18, 8) null,
    total_amount_with_tax decimal(18, 8) null,
    currency              varchar(10)    null,
    delivery_date         date           null,
    extra_amount          decimal(18, 8) null,
    purchase_amount       decimal(18, 8) null,
    purchase_order_id     bigint         null,
    purchase_qty          decimal(18, 8) null,
    received_qty          decimal(18, 8) null,
    returned_qty          decimal(18, 8) null,
    unit_price            decimal(18, 8) null,
    contract_id           bigint         null,
    customer_id           bigint         null,
    material_id           bigint         null,
    receive_factory_id    bigint         null,
    request_id            bigint         null,
    style_id              bigint         null,
    supplier_id           bigint         null,
    constraint FK3s94xpil29n7m8ddm6bnfpuaq
        foreign key (customer_id) references sys_customer (id),
    constraint FK9d270n2bxwqphp5h05hiuou6l
        foreign key (receive_factory_id) references sys_factory (id),
    constraint FKexaq61but0i98lr1ocvjvlqpk
        foreign key (style_id) references sys_style (id),
    constraint FKgn2t60armt95g62ys2xm8x1ov
        foreign key (contract_id) references material_purchase_contract (id),
    constraint FKi85yeje9xj20lctknrcmxjhgb
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKixd39ib9xe80dntm4ujbf9m2d
        foreign key (material_id) references sys_material (id),
    constraint FKq5btkn61aywf4yxxjg1wftcdb
        foreign key (request_id) references material_request (id)
);

create table material_purchase_schedule
(
    id                    bigint auto_increment
        primary key,
    create_at             datetime(6)                                                                                     not null,
    create_by             bigint                                                                                          not null,
    update_at             datetime(6)                                                                                     null,
    update_by             bigint                                                                                          null,
    version               bigint                                                                                          null,
    bulk_material_id      bigint                                                                                          null,
    bulk_order_id         bigint                                                                                          null,
    tax_amount            decimal(18, 8)                                                                                  null,
    total_amount          decimal(18, 8)                                                                                  null,
    total_amount_with_tax decimal(18, 8)                                                                                  null,
    currency              varchar(10)                                                                                     null,
    delivery_date         date                                                                                            null,
    effective_qty         decimal(18, 8)                                                                                  null,
    extra_amount          decimal(18, 8)                                                                                  null,
    is_received           tinyint(1) default 0                                                                            null,
    material_source       enum ('CUSTOMER', 'SELF')                                                                       null,
    purchase_amount       decimal(18, 8)                                                                                  null,
    purchase_order_id     bigint                                                                                          null,
    purpose               enum ('PREPARE_FOR_CUSTOMER', 'PREPARE_FOR_INTERNAL', 'PURCHASE_FOR_BULK', 'PURCHASE_FOR_SALE') null,
    purchase_quantity     decimal(18, 8)                                                                                  null,
    received_qty          decimal(18, 8)                                                                                  null,
    remark                varchar(500)                                                                                    null,
    returned_qty          decimal(18, 8)                                                                                  null,
    status                enum ('CONTRACT_DRAFT', 'CONTRACT_EFFECTIVE', 'CONTRACT_PENDING')                               null,
    unit_price            decimal(18, 8)                                                                                  null,
    contract_id           bigint                                                                                          null,
    customer_id           bigint                                                                                          null,
    material_id           bigint                                                                                          null,
    receive_factory_id    bigint                                                                                          null,
    request_id            bigint                                                                                          null,
    style_id              bigint                                                                                          null,
    supplier_id           bigint                                                                                          null,
    is_customer_specified tinyint(1) default 0                                                                            null,
    is_shipped            tinyint(1) default 0                                                                            null,
    shipped_qty           decimal(18, 8)                                                                                  null,
    constraint FK3yas1jrrt7epjnqt1uoakhndn
        foreign key (request_id) references material_request (id),
    constraint FK7wo6parbirgqn98v5o272jwvc
        foreign key (material_id) references sys_material (id),
    constraint FKknywjeifxtrsjlhbjb6f3w9f7
        foreign key (customer_id) references sys_customer (id),
    constraint FKkuopoub2dcvhhgxmf3fhr6et5
        foreign key (receive_factory_id) references sys_factory (id),
    constraint FKodalaq2v3i744cxwgjebfmkt
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKskp8pp1819lengjiqmaggo4ib
        foreign key (contract_id) references material_purchase_contract (id),
    constraint FKsyxdyqye328luvfkhtf6iqqmq
        foreign key (style_id) references sys_style (id)
);

create table material_purchase_fee
(
    id            bigint auto_increment
        primary key,
    create_at     datetime(6)    not null,
    create_by     bigint         not null,
    update_at     datetime(6)    null,
    update_by     bigint         null,
    version       bigint         null,
    amount        decimal(18, 8) null,
    bulk_order_id bigint         null,
    fee_type      varchar(50)    null,
    remark        varchar(500)   null,
    purchase_id   bigint         null,
    constraint FKbuw8hiwm2qxpqsd4a9x1oxgf0
        foreign key (purchase_id) references material_purchase_schedule (id)
);

create table material_purchase_shipment
(
    id                   bigint auto_increment
        primary key,
    create_at            datetime(6)    not null,
    create_by            bigint         not null,
    update_at            datetime(6)    null,
    update_by            bigint         null,
    version              bigint         null,
    delivery_request_id  bigint         not null,
    ship_quantity        decimal(18, 8) null,
    total_amount         decimal(18, 8) null,
    total_gross_weight   decimal(18, 8) null,
    total_net_weight     decimal(18, 8) null,
    total_volume         decimal(18, 8) null,
    purchase_schedule_id bigint         not null,
    contract_id          bigint         null,
    bulk_order_id        bigint         null,
    customer_id          bigint         null,
    material_id          bigint         null,
    style_id             bigint         null,
    supplier_id          bigint         null,
    hs_code              varchar(30)    null,
    warehouse_no         varchar(32)    null,
    is_stocked           bit            not null,
    supplier_customs     bit            not null,
    constraint UKsecjw8bo8jx6vuwm1bsmimfgr
        unique (delivery_request_id, purchase_schedule_id),
    constraint FK5jtdihi6myqpqgl7fr0w3xesp
        foreign key (contract_id) references material_purchase_contract (id),
    constraint FKctiu6ewsvpakhqbn2gpl5o92c
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKm76g4xvc0oanu5ncofu2e16qo
        foreign key (material_id) references sys_material (id),
    constraint FKnj0kkuqrfobsvcnrhqajx6jsj
        foreign key (customer_id) references sys_customer (id),
    constraint FKpm6n8h1rsqrllvsjrcruhxxu2
        foreign key (purchase_schedule_id) references material_purchase_schedule (id),
    constraint FKpmlgrl2gjr2n3jirohyv4nwpv
        foreign key (style_id) references sys_style (id)
);

create table material_request_item
(
    id                   bigint auto_increment
        primary key,
    bulk_material_id     bigint         null,
    bulk_order_id        bigint         null,
    bulk_order_item_id   bigint         null,
    demand_qty           decimal(18, 8) null,
    material_consumption decimal(38, 2) null,
    customer_id          bigint         null,
    material_id          bigint         null,
    plan_id              bigint         null,
    style_id             bigint         null,
    supplier_id          bigint         null,
    constraint FK4dft6174dmrwgui1rapm16osa
        foreign key (customer_id) references sys_customer (id),
    constraint FKda82tgdg1nphs7si9a0xl7lgd
        foreign key (style_id) references sys_style (id),
    constraint FKjke1svwyl9ra4te2wv5g7xkhm
        foreign key (plan_id) references material_request (id),
    constraint FKk8irn6qrk6gwv9rrrn49hbfkm
        foreign key (material_id) references sys_material (id),
    constraint FKkeaaamthiduw2fpnxx5tof71t
        foreign key (supplier_id) references sys_supplier (id)
);

create table material_transfer
(
    id                          bigint auto_increment
        primary key,
    create_at                   datetime(6)                                                                                     not null,
    create_by                   bigint                                                                                          not null,
    update_at                   datetime(6)                                                                                     null,
    update_by                   bigint                                                                                          null,
    version                     bigint                                                                                          null,
    bulk_material_id            bigint                                                                                          null,
    bulk_order_id               bigint                                                                                          null,
    currency                    varchar(20)                                                                                     null,
    delivery_date               date                                                                                            null,
    effective_qty               decimal(18, 8)                                                                                  null,
    inventory_id                bigint                                                                                          null,
    inventory_transfer_order_id bigint                                                                                          null,
    material_category           tinyint                                                                                         null,
    material_source             tinyint                                                                                         null,
    purchase_order_id           bigint                                                                                          null,
    purpose                     enum ('PREPARE_FOR_CUSTOMER', 'PREPARE_FOR_INTERNAL', 'PURCHASE_FOR_BULK', 'PURCHASE_FOR_SALE') null,
    received_qty                decimal(18, 8)                                                                                  null,
    remark                      varchar(500)                                                                                    null,
    total_amount                decimal(18, 8)                                                                                  null,
    transfer_qty                decimal(18, 8)                                                                                  null,
    unit_price                  decimal(18, 8)                                                                                  null,
    customer_id                 bigint                                                                                          null,
    material_id                 bigint                                                                                          null,
    original_factory_id         bigint                                                                                          null,
    receive_factory_id          bigint                                                                                          null,
    request_id                  bigint                                                                                          null,
    style_id                    bigint                                                                                          null,
    supplier_id                 bigint                                                                                          null,
    is_customer_specified       tinyint(1) default 0                                                                            null,
    constraint FK1kthmvnu789v5ssial7bg7m0q
        foreign key (request_id) references material_request (id),
    constraint FK1v0mvmucvaxosxiwqx2cpp2u
        foreign key (material_id) references sys_material (id),
    constraint FK577702eqa79n82mtxcjbgt0fj
        foreign key (customer_id) references sys_customer (id),
    constraint FK5myyt2f7ktlmnbl8nb23bvype
        foreign key (supplier_id) references sys_supplier (id),
    constraint FKgh7hwyg7dcpoor27mth71ibm6
        foreign key (receive_factory_id) references sys_factory (id),
    constraint FKk5lagby2q7tku8jgi0g6hbl93
        foreign key (style_id) references sys_style (id),
    constraint FKtnoq5w8gp4f20kdfmwcmva7ki
        foreign key (original_factory_id) references sys_factory (id),
    check (`material_category` between 0 and 1),
    check (`material_source` between 0 and 1)
);

create table production_material_return_item
(
    id                            bigint auto_increment
        primary key,
    create_at                     datetime(6)    not null,
    create_by                     bigint         not null,
    update_at                     datetime(6)    null,
    update_by                     bigint         null,
    version                       bigint         null,
    actual_consumed_qty           decimal(18, 8) null,
    actual_remain_qty             decimal(18, 8) null,
    business_remark               varchar(500)   null,
    expected_consumed_qty         decimal(18, 8) null,
    expected_remain_qty           decimal(18, 8) null,
    factory_remark                varchar(500)   null,
    inventory_id                  bigint         null,
    received_qty                  decimal(18, 8) null,
    material_id                   bigint         null,
    production_material_return_id bigint         null,
    constraint FK849wc4bcq99sfaowyyvjkrgxy
        foreign key (production_material_return_id) references production_material_return (id),
    constraint FKcg4rhkutgg49svmgcqodmf9i8
        foreign key (material_id) references sys_material (id)
);

create table sys_third_company
(
    id                   bigint auto_increment
        primary key,
    create_at            datetime(6)                           not null,
    create_by            bigint                                not null,
    update_at            datetime(6)                           null,
    update_by            bigint                                null,
    version              bigint                                null,
    address              varchar(500)                          null,
    address_en           varchar(500)                          null,
    bank                 varchar(200)                          null,
    bank_account         varchar(100)                          null,
    bank_address         varchar(500)                          null,
    contact_email        varchar(100)                          null,
    contact_name         varchar(100)                          null,
    contact_phone        varchar(100)                          null,
    country              varchar(100)                          null,
    email                varchar(100)                          null,
    fax                  varchar(50)                           null,
    legal_representative varchar(100)                          null,
    name                 varchar(200)                          null,
    name_en              varchar(200)                          null,
    payment_method       varchar(100)                          null,
    payment_term         varchar(100)                          null,
    phone                varchar(50)                           null,
    region               varchar(100)                          null,
    remark               varchar(2000)                         null,
    settlement_currency  varchar(50)                           null,
    short_name           varchar(100)                          null,
    status               enum ('DISABLED', 'DRAFT', 'ENABLED') null,
    swift_code           varchar(50)                           null,
    unified_code         varchar(100)                          null
)
    row_format = DYNAMIC;

create table sys_warehouse
(
    id            bigint auto_increment
        primary key,
    create_at     datetime(6)                                       not null,
    create_by     bigint                                            not null,
    update_at     datetime(6)                                       null,
    update_by     bigint                                            null,
    version       bigint                                            null,
    address       varchar(500)                                      null,
    address_en    varchar(500)                                      null,
    contact_name  varchar(100)                                      null,
    contact_phone varchar(50)                                       null,
    name          varchar(200)                                      null,
    name_en       varchar(200)                                      null,
    remark        varchar(2000)                                     null,
    short_name    varchar(100)                                      null,
    status        enum ('DISABLED', 'DRAFT', 'ENABLED')             null,
    type          enum ('FACTORY', 'FORWARDER', 'OTHER', 'PRIVATE') null,
    factory_id    bigint                                            null,
    forwarder_id  bigint                                            null,
    constraint FK352dcgrh7owh5jk7805e4u4ul
        foreign key (forwarder_id) references sys_forwarder (id),
    constraint FKeq5k6i12mdp0oxpi4uljd9puj
        foreign key (factory_id) references sys_factory (id)
);

create table t_finance_cost_detail
(
    id                                  bigint auto_increment
        primary key,
    business_dept                       varchar(20)    null,
    cif_freight_usd                     decimal(16, 6) null,
    commission1                         decimal(16, 6) null,
    commission2                         decimal(16, 6) null,
    customer                            varchar(50)    null,
    destination_port_fee_usd            decimal(16, 6) null,
    domestic_freight_rmb                decimal(16, 6) null,
    fabric_accessory_export_freight_usd decimal(16, 6) null,
    fabric_info                         varchar(100)   null,
    intl_accessory_cost                 decimal(16, 6) null,
    intl_fabric_cost                    decimal(16, 6) null,
    intl_processing_fee                 decimal(16, 6) null,
    jingtailan_accessory_cost           decimal(16, 6) null,
    jingtailan_fabric_cost              decimal(16, 6) null,
    jingtailan_processing_fee           decimal(16, 6) null,
    origin_port_fee_rmb                 decimal(16, 6) null,
    origin_port_fee_usd                 decimal(16, 6) null,
    other_fee_remark                    varchar(255)   null,
    other_fee_usd                       decimal(16, 6) null,
    overseas_freight_usd                decimal(16, 6) null,
    profit                              decimal(16, 6) null,
    profit_margin                       decimal(10, 6) null,
    remark                              varchar(255)   null,
    rmb_accessory_cost                  decimal(16, 6) null,
    rmb_fabric_cost                     decimal(16, 6) null,
    rmb_processing_fee                  decimal(16, 6) null,
    rmb_tax_incl_processing_fee         decimal(16, 6) null,
    ruizhong_accessory_cost             decimal(16, 6) null,
    ruizhong_fabric_cost                decimal(16, 6) null,
    ruizhong_processing_fee             decimal(16, 6) null,
    sg_accessory_cost                   decimal(16, 6) null,
    sg_fabric_cost                      decimal(16, 6) null,
    sg_processing_fee                   decimal(16, 6) null,
    shipping_account                    varchar(100)   null,
    style_no                            varchar(50)    null,
    tax_amount                          decimal(16, 6) null,
    total_cost                          decimal(16, 6) not null,
    total_foreign_exchange              decimal(16, 6) not null,
    total_rmb_cost                      decimal(16, 6) null,
    total_usd_cost                      decimal(16, 6) null,
    usd_accessory_cost                  decimal(16, 6) null,
    usd_fabric_cost                     decimal(16, 6) null
);

