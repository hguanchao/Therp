-- Therp ERP 表结构（PostgreSQL 16）
-- 仅包含 ERP 业务表结构，不包含初始化数据
-- 16 张核心表按《开发设计文档》4.3 定义；其余表按 4.2 表清单和需求字段补齐
-- ep_* 为 ERP 平台支撑表，归 therp-erp 所有；sys_* 表归 therp-system，不在本脚本中创建

BEGIN;

DROP TABLE IF EXISTS ep_audit_log;
DROP TABLE IF EXISTS ep_idempotency;
DROP TABLE IF EXISTS ep_sequence;
DROP TABLE IF EXISTS ep_store;
DROP TABLE IF EXISTS ep_company;
DROP TABLE IF EXISTS ai_feedback;
DROP TABLE IF EXISTS ai_suggestion;
DROP TABLE IF EXISTS ai_call_log;
DROP TABLE IF EXISTS ai_prompt_template;
DROP TABLE IF EXISTS ai_model_config;
DROP TABLE IF EXISTS rpt_export_task;
DROP TABLE IF EXISTS fin_voucher_line;
DROP TABLE IF EXISTS fin_voucher;
DROP TABLE IF EXISTS fin_period;
DROP TABLE IF EXISTS fin_rule;
DROP TABLE IF EXISTS fin_account;
DROP TABLE IF EXISTS set_daily_diff;
DROP TABLE IF EXISTS set_payment_statement;
DROP TABLE IF EXISTS set_daily_payment;
DROP TABLE IF EXISTS set_daily;
DROP TABLE IF EXISTS pos_payment;
DROP TABLE IF EXISTS pos_sale_line;
DROP TABLE IF EXISTS pos_sale;
DROP TABLE IF EXISTS pos_shift;
DROP TABLE IF EXISTS inv_txn;
DROP TABLE IF EXISTS inv_balance;
DROP TABLE IF EXISTS inv_batch;
DROP TABLE IF EXISTS rpl_receipt_line;
DROP TABLE IF EXISTS rpl_receipt;
DROP TABLE IF EXISTS inv_transfer_line;
DROP TABLE IF EXISTS inv_transfer;
DROP TABLE IF EXISTS rpl_request_line;
DROP TABLE IF EXISTS rpl_request;
DROP TABLE IF EXISTS pur_receipt_line;
DROP TABLE IF EXISTS pur_receipt;
DROP TABLE IF EXISTS pur_order_line;
DROP TABLE IF EXISTS pur_order;
DROP TABLE IF EXISTS md_store_product;
DROP TABLE IF EXISTS md_price_change;
DROP TABLE IF EXISTS md_warehouse;
DROP TABLE IF EXISTS md_supplier;
DROP TABLE IF EXISTS md_product_barcode;
DROP TABLE IF EXISTS md_product;

-- ERP 平台支撑
CREATE TABLE ep_company (
    id          bigint       NOT NULL,
    code        varchar(32)  NOT NULL,
    name        varchar(150) NOT NULL,
    tax_no      varchar(32),
    status      smallint     NOT NULL DEFAULT 1,
    address     varchar(255),
    remark      varchar(255),
    create_user bigint,
    create_time timestamptz(0) DEFAULT now(),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_ep_company PRIMARY KEY (id),
    CONSTRAINT uk_ep_company_code UNIQUE (code)
);
CREATE INDEX idx_ep_company_status ON ep_company (status);

CREATE TABLE ep_store (
    id            bigint       NOT NULL,
    company_id    bigint       NOT NULL,
    region_id     bigint,
    code          varchar(32)  NOT NULL,
    name          varchar(100) NOT NULL,
    price_group   varchar(32),
    status        smallint     NOT NULL DEFAULT 1,
    address       varchar(255),
    contact_name  varchar(50),
    contact_phone varchar(20),
    remark        varchar(255),
    create_user   bigint,
    create_time   timestamptz(0) DEFAULT now(),
    update_user   bigint,
    update_time   timestamptz(0),
    is_deleted    smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_ep_store PRIMARY KEY (id),
    CONSTRAINT uk_ep_store_company_code UNIQUE (company_id, code)
);
CREATE INDEX idx_ep_store_region_id ON ep_store (region_id);
CREATE INDEX idx_ep_store_company_status ON ep_store (company_id, status);

CREATE TABLE ep_audit_log (
    id          bigint       NOT NULL,
    company_id  bigint,
    store_id    bigint,
    user_id     bigint,
    biz_type    smallint     NOT NULL,
    biz_id      bigint,
    action      smallint     NOT NULL,
    before_json jsonb,
    after_json  jsonb,
    ip          varchar(45),
    user_agent  varchar(500),
    request_id  varchar(64),
    trace_id    varchar(64),
    create_user bigint,
    create_time timestamptz(0) DEFAULT now(),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_ep_audit_log PRIMARY KEY (id)
);
CREATE INDEX idx_ep_audit_log_biz ON ep_audit_log (biz_type, biz_id);
CREATE INDEX idx_ep_audit_log_user_time ON ep_audit_log (user_id, create_time);
CREATE INDEX idx_ep_audit_log_company_time ON ep_audit_log (company_id, create_time);

CREATE TABLE ep_idempotency (
    id            bigint       NOT NULL,
    company_id    bigint       NOT NULL DEFAULT 0,
    idem_key      varchar(128) NOT NULL,
    biz_type      smallint     NOT NULL,
    request_hash  varchar(64)  NOT NULL,
    response_json jsonb,
    status        smallint     NOT NULL,
    expires_at    timestamptz  NOT NULL,
    create_user   bigint,
    create_time   timestamptz(0) DEFAULT now(),
    update_user   bigint,
    update_time   timestamptz(0),
    is_deleted    smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_ep_idempotency PRIMARY KEY (id),
    CONSTRAINT uk_ep_idempotency_company_key UNIQUE (company_id, idem_key)
);
CREATE INDEX idx_ep_idempotency_expires_at ON ep_idempotency (expires_at);

CREATE TABLE ep_sequence (
    id            bigint      NOT NULL,
    company_id    bigint      NOT NULL,
    seq_type      smallint    NOT NULL,
    period        varchar(8)  NOT NULL,
    current_value bigint      NOT NULL DEFAULT 0,
    create_user   bigint,
    create_time   timestamptz(0) DEFAULT now(),
    update_user   bigint,
    update_time   timestamptz(0),
    is_deleted    smallint    NOT NULL DEFAULT 0,
    CONSTRAINT pk_ep_sequence PRIMARY KEY (id),
    CONSTRAINT uk_ep_sequence_company_type_period UNIQUE (company_id, seq_type, period),
    CONSTRAINT ck_ep_sequence_current_value CHECK (current_value >= 0)
);

-- 主数据
CREATE TABLE md_product (
    id                bigint       NOT NULL,
    code              varchar(32)  NOT NULL,
    name              varchar(100) NOT NULL,
    generic_name      varchar(100),
    spec              varchar(100),
    dosage_form       varchar(50),
    manufacturer      varchar(150),
    approval_no       varchar(64),
    prescription_type smallint     NOT NULL DEFAULT 0,
    storage_condition varchar(100),
    unit              varchar(20)  NOT NULL,
    tax_rate          numeric(6,2) NOT NULL DEFAULT 0,
    batch_managed     smallint     NOT NULL DEFAULT 0,
    expiry_warn_days  integer      NOT NULL DEFAULT 0,
    status            smallint     NOT NULL DEFAULT 1,
    remark            varchar(255),
    create_user       bigint,
    create_time       timestamptz(0) DEFAULT now(),
    update_user       bigint,
    update_time       timestamptz(0),
    is_deleted        smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_md_product PRIMARY KEY (id),
    CONSTRAINT uk_md_product_code UNIQUE (code),
    CONSTRAINT ck_md_product_tax_rate CHECK (tax_rate >= 0 AND tax_rate <= 100),
    CONSTRAINT ck_md_product_warn_days CHECK (expiry_warn_days >= 0)
);
CREATE INDEX idx_md_product_name ON md_product (name);

CREATE TABLE md_product_barcode (
    id              bigint       NOT NULL,
    product_id      bigint       NOT NULL,
    barcode         varchar(64)  NOT NULL,
    unit            varchar(20)  NOT NULL,
    conversion_rate numeric(18,4) NOT NULL DEFAULT 1,
    status          smallint     NOT NULL DEFAULT 1,
    create_user     bigint,
    create_time     timestamptz(0) DEFAULT now(),
    update_user     bigint,
    update_time     timestamptz(0),
    is_deleted      smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_md_product_barcode PRIMARY KEY (id),
    CONSTRAINT uk_md_product_barcode_barcode UNIQUE (barcode),
    CONSTRAINT ck_md_product_barcode_rate CHECK (conversion_rate > 0)
);
CREATE INDEX idx_md_product_barcode_product_id ON md_product_barcode (product_id);

CREATE TABLE md_supplier (
    id                       bigint       NOT NULL,
    code                     varchar(32)  NOT NULL,
    name                     varchar(150) NOT NULL,
    tax_no                   varchar(32),
    contact_name             varchar(50),
    contact_phone            varchar(20),
    payment_days             integer      NOT NULL DEFAULT 0,
    qualification_expiry_date date,
    status                   smallint     NOT NULL DEFAULT 1,
    address                  varchar(255),
    remark                   varchar(255),
    create_user              bigint,
    create_time              timestamptz(0) DEFAULT now(),
    update_user              bigint,
    update_time              timestamptz(0),
    is_deleted               smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_md_supplier PRIMARY KEY (id),
    CONSTRAINT uk_md_supplier_code UNIQUE (code),
    CONSTRAINT ck_md_supplier_payment_days CHECK (payment_days >= 0)
);
CREATE INDEX idx_md_supplier_name ON md_supplier (name);

CREATE TABLE md_warehouse (
    id                  bigint       NOT NULL,
    company_id          bigint       NOT NULL,
    code                varchar(32)  NOT NULL,
    name                varchar(100) NOT NULL,
    warehouse_type      smallint     NOT NULL,
    store_id            bigint,
    allow_negative_stock smallint    NOT NULL DEFAULT 0,
    status              smallint     NOT NULL DEFAULT 1,
    address             varchar(255),
    create_user         bigint,
    create_time         timestamptz(0) DEFAULT now(),
    update_user         bigint,
    update_time         timestamptz(0),
    is_deleted          smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_md_warehouse PRIMARY KEY (id),
    CONSTRAINT uk_md_warehouse_company_code UNIQUE (company_id, code)
);
CREATE INDEX idx_md_warehouse_store_id ON md_warehouse (store_id);
CREATE INDEX idx_md_warehouse_company_status ON md_warehouse (company_id, status);

CREATE TABLE md_store_product (
    id              bigint       NOT NULL,
    company_id      bigint       NOT NULL,
    store_id        bigint       NOT NULL,
    product_id      bigint       NOT NULL,
    retail_price    numeric(18,4) NOT NULL,
    effective_start timestamptz(0) NOT NULL DEFAULT now(),
    effective_end   timestamptz(0),
    status          smallint     NOT NULL DEFAULT 1,
    create_user     bigint,
    create_time     timestamptz(0) DEFAULT now(),
    update_user     bigint,
    update_time     timestamptz(0),
    is_deleted      smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_md_store_product PRIMARY KEY (id),
    CONSTRAINT uk_md_store_product_store_product UNIQUE (store_id, product_id),
    CONSTRAINT ck_md_store_product_price CHECK (retail_price >= 0),
    CONSTRAINT ck_md_store_product_effective CHECK (effective_end IS NULL OR effective_end > effective_start)
);
CREATE INDEX idx_md_store_product_product_id ON md_store_product (product_id);
CREATE INDEX idx_md_store_product_store_status ON md_store_product (store_id, status);

CREATE TABLE md_price_change (
    id                bigint        NOT NULL,
    company_id        bigint        NOT NULL,
    store_id          bigint        NOT NULL,
    store_product_id  bigint        NOT NULL,
    product_id        bigint        NOT NULL,
    old_price         numeric(18,4) NOT NULL,
    new_price         numeric(18,4) NOT NULL,
    effective_time    timestamptz   NOT NULL DEFAULT now(),
    status            smallint      NOT NULL DEFAULT 1,
    reason            varchar(255),
    applied_by        bigint        NOT NULL,
    approved_by       bigint,
    approved_at       timestamptz,
    create_user       bigint,
    create_time       timestamptz(0) DEFAULT now(),
    update_user       bigint,
    update_time       timestamptz(0),
    is_deleted        smallint      NOT NULL DEFAULT 0,
    CONSTRAINT pk_md_price_change PRIMARY KEY (id),
    CONSTRAINT ck_md_price_change_price CHECK (old_price >= 0 AND new_price >= 0)
);
CREATE INDEX idx_md_price_change_store_product ON md_price_change (store_id, product_id, status);
CREATE INDEX idx_md_price_change_status_time ON md_price_change (status, create_time);

-- 采购
CREATE TABLE pur_order (
    id            bigint       NOT NULL,
    company_id    bigint       NOT NULL,
    order_no      varchar(40)  NOT NULL,
    supplier_id   bigint       NOT NULL,
    warehouse_id  bigint       NOT NULL,
    status        smallint     NOT NULL,
    order_date    date         NOT NULL,
    expected_date date,
    remark        varchar(255),
    submitted_by  bigint,
    submitted_at  timestamptz(0),
    approved_by   bigint,
    approved_at   timestamptz(0),
    version       integer      NOT NULL DEFAULT 0,
    create_user   bigint,
    create_time   timestamptz(0) DEFAULT now(),
    update_user   bigint,
    update_time   timestamptz(0),
    is_deleted    smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_pur_order PRIMARY KEY (id),
    CONSTRAINT uk_pur_order_order_no UNIQUE (order_no)
);
CREATE INDEX idx_pur_order_supplier_id ON pur_order (supplier_id);
CREATE INDEX idx_pur_order_warehouse_id ON pur_order (warehouse_id);
CREATE INDEX idx_pur_order_company_status_date ON pur_order (company_id, status, order_date);

CREATE TABLE pur_order_line (
    id           bigint       NOT NULL,
    order_id     bigint       NOT NULL,
    line_no      integer      NOT NULL,
    product_id   bigint       NOT NULL,
    qty          numeric(18,4) NOT NULL,
    received_qty numeric(18,4) NOT NULL DEFAULT 0,
    price        numeric(18,4) NOT NULL,
    tax_rate     numeric(6,2) NOT NULL,
    amount       numeric(18,4) NOT NULL,
    tax_amount   numeric(18,4) NOT NULL,
    net_amount   numeric(18,4) NOT NULL,
    create_user  bigint,
    create_time  timestamptz(0) DEFAULT now(),
    update_user  bigint,
    update_time  timestamptz(0),
    is_deleted   smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_pur_order_line PRIMARY KEY (id),
    CONSTRAINT uk_pur_order_line_order_line UNIQUE (order_id, line_no),
    CONSTRAINT ck_pur_order_line_qty CHECK (qty > 0 AND received_qty >= 0),
    CONSTRAINT ck_pur_order_line_tax_rate CHECK (tax_rate >= 0 AND tax_rate <= 100)
);
CREATE INDEX idx_pur_order_line_order_id ON pur_order_line (order_id);
CREATE INDEX idx_pur_order_line_product_id ON pur_order_line (product_id);

CREATE TABLE pur_receipt (
    id           bigint       NOT NULL,
    company_id   bigint       NOT NULL,
    receipt_no   varchar(40)  NOT NULL,
    order_id     bigint       NOT NULL,
    supplier_id  bigint       NOT NULL,
    warehouse_id bigint       NOT NULL,
    status       smallint     NOT NULL,
    receipt_date date         NOT NULL,
    remark       varchar(255),
    posted_by    bigint,
    posted_at    timestamptz(0),
    version      integer      NOT NULL DEFAULT 0,
    create_user  bigint,
    create_time  timestamptz(0) DEFAULT now(),
    update_user  bigint,
    update_time  timestamptz(0),
    is_deleted   smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_pur_receipt PRIMARY KEY (id),
    CONSTRAINT uk_pur_receipt_receipt_no UNIQUE (receipt_no)
);
CREATE INDEX idx_pur_receipt_order_id ON pur_receipt (order_id);
CREATE INDEX idx_pur_receipt_warehouse_status_date ON pur_receipt (warehouse_id, status, receipt_date);

CREATE TABLE pur_receipt_line (
    id                bigint       NOT NULL,
    receipt_id        bigint       NOT NULL,
    line_no           integer      NOT NULL,
    order_line_id     bigint       NOT NULL,
    product_id        bigint       NOT NULL,
    qty               numeric(18,4) NOT NULL,
    batch_no          varchar(64),
    production_date   date,
    expiry_date       date,
    acceptance_result smallint     NOT NULL DEFAULT 1,
    price             numeric(18,4) NOT NULL,
    tax_rate          numeric(6,2) NOT NULL,
    amount            numeric(18,4) NOT NULL,
    tax_amount        numeric(18,4) NOT NULL,
    net_amount        numeric(18,4) NOT NULL,
    create_user       bigint,
    create_time       timestamptz(0) DEFAULT now(),
    update_user       bigint,
    update_time       timestamptz(0),
    is_deleted        smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_pur_receipt_line PRIMARY KEY (id),
    CONSTRAINT uk_pur_receipt_line_receipt_line UNIQUE (receipt_id, line_no),
    CONSTRAINT ck_pur_receipt_line_qty CHECK (qty >= 0),
    CONSTRAINT ck_pur_receipt_line_expiry CHECK (expiry_date IS NULL OR production_date IS NULL OR expiry_date >= production_date),
    CONSTRAINT ck_pur_receipt_line_tax_rate CHECK (tax_rate >= 0 AND tax_rate <= 100)
);
CREATE INDEX idx_pur_receipt_line_receipt_id ON pur_receipt_line (receipt_id);
CREATE INDEX idx_pur_receipt_line_product_id ON pur_receipt_line (product_id);
CREATE INDEX idx_pur_receipt_line_order_line_id ON pur_receipt_line (order_line_id);

-- 补货与门店收货
CREATE TABLE rpl_request (
    id             bigint       NOT NULL,
    company_id     bigint       NOT NULL,
    store_id       bigint       NOT NULL,
    request_no     varchar(40)  NOT NULL,
    status         smallint     NOT NULL,
    request_date   date         NOT NULL,
    remark         varchar(255),
    submitted_by   bigint,
    submitted_at   timestamptz(0),
    approved_by    bigint,
    approved_at    timestamptz(0),
    approve_remark varchar(255),
    version        integer      NOT NULL DEFAULT 0,
    create_user    bigint,
    create_time    timestamptz(0) DEFAULT now(),
    update_user    bigint,
    update_time    timestamptz(0),
    is_deleted     smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_rpl_request PRIMARY KEY (id),
    CONSTRAINT uk_rpl_request_request_no UNIQUE (request_no)
);
CREATE INDEX idx_rpl_request_store_status_date ON rpl_request (store_id, status, request_date);

CREATE TABLE rpl_request_line (
    id              bigint       NOT NULL,
    request_id      bigint       NOT NULL,
    line_no         integer      NOT NULL,
    product_id      bigint       NOT NULL,
    current_qty     numeric(18,4) NOT NULL DEFAULT 0,
    in_transit_qty  numeric(18,4) NOT NULL DEFAULT 0,
    suggested_qty   numeric(18,4) NOT NULL DEFAULT 0,
    request_qty     numeric(18,4) NOT NULL,
    approved_qty    numeric(18,4),
    create_user     bigint,
    create_time     timestamptz(0) DEFAULT now(),
    update_user     bigint,
    update_time     timestamptz(0),
    is_deleted      smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_rpl_request_line PRIMARY KEY (id),
    CONSTRAINT uk_rpl_request_line_request_line UNIQUE (request_id, line_no),
    CONSTRAINT ck_rpl_request_line_qty CHECK (
        current_qty >= 0 AND in_transit_qty >= 0 AND suggested_qty >= 0
        AND request_qty > 0 AND (approved_qty IS NULL OR (approved_qty > 0 AND approved_qty <= request_qty))
    )
);
CREATE INDEX idx_rpl_request_line_request_id ON rpl_request_line (request_id);
CREATE INDEX idx_rpl_request_line_product_id ON rpl_request_line (product_id);

CREATE TABLE inv_transfer (
    id                bigint       NOT NULL,
    company_id        bigint       NOT NULL,
    transfer_no       varchar(40)  NOT NULL,
    request_id        bigint       NOT NULL,
    from_warehouse_id bigint       NOT NULL,
    to_store_id       bigint       NOT NULL,
    to_warehouse_id   bigint       NOT NULL,
    status            smallint     NOT NULL,
    ship_date         date,
    shipped_by        bigint,
    shipped_at        timestamptz(0),
    remark            varchar(255),
    version           integer      NOT NULL DEFAULT 0,
    create_user       bigint,
    create_time       timestamptz(0) DEFAULT now(),
    update_user       bigint,
    update_time       timestamptz(0),
    is_deleted        smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_inv_transfer PRIMARY KEY (id),
    CONSTRAINT uk_inv_transfer_transfer_no UNIQUE (transfer_no)
);
CREATE INDEX idx_inv_transfer_request_id ON inv_transfer (request_id);
CREATE INDEX idx_inv_transfer_to_store_status ON inv_transfer (to_store_id, status, ship_date);

CREATE TABLE inv_transfer_line (
    id           bigint       NOT NULL,
    transfer_id  bigint       NOT NULL,
    line_no      integer      NOT NULL,
    product_id   bigint       NOT NULL,
    batch_id     bigint       NOT NULL DEFAULT 0,
    qty          numeric(18,4) NOT NULL,
    received_qty numeric(18,4) NOT NULL DEFAULT 0,
    unit_cost    numeric(18,4) NOT NULL DEFAULT 0,
    amount       numeric(18,4) NOT NULL DEFAULT 0,
    create_user  bigint,
    create_time  timestamptz(0) DEFAULT now(),
    update_user  bigint,
    update_time  timestamptz(0),
    is_deleted   smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_inv_transfer_line PRIMARY KEY (id),
    CONSTRAINT uk_inv_transfer_line_transfer_line UNIQUE (transfer_id, line_no),
    CONSTRAINT ck_inv_transfer_line_qty CHECK (qty > 0 AND received_qty >= 0 AND received_qty <= qty)
);
CREATE INDEX idx_inv_transfer_line_transfer_id ON inv_transfer_line (transfer_id);
CREATE INDEX idx_inv_transfer_line_product_id ON inv_transfer_line (product_id);

CREATE TABLE rpl_receipt (
    id           bigint       NOT NULL,
    company_id   bigint       NOT NULL,
    receipt_no   varchar(40)  NOT NULL,
    transfer_id  bigint       NOT NULL,
    store_id     bigint       NOT NULL,
    status       smallint     NOT NULL,
    receipt_date date         NOT NULL,
    remark       varchar(255),
    confirmed_by bigint,
    confirmed_at timestamptz(0),
    version      integer      NOT NULL DEFAULT 0,
    create_user  bigint,
    create_time  timestamptz(0) DEFAULT now(),
    update_user  bigint,
    update_time  timestamptz(0),
    is_deleted   smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_rpl_receipt PRIMARY KEY (id),
    CONSTRAINT uk_rpl_receipt_receipt_no UNIQUE (receipt_no)
);
CREATE INDEX idx_rpl_receipt_transfer_id ON rpl_receipt (transfer_id);
CREATE INDEX idx_rpl_receipt_store_date ON rpl_receipt (store_id, receipt_date);

CREATE TABLE rpl_receipt_line (
    id               bigint       NOT NULL,
    receipt_id       bigint       NOT NULL,
    line_no          integer      NOT NULL,
    transfer_line_id bigint       NOT NULL,
    product_id       bigint       NOT NULL,
    batch_id         bigint       NOT NULL DEFAULT 0,
    qty              numeric(18,4) NOT NULL,
    diff_qty         numeric(18,4) NOT NULL DEFAULT 0,
    diff_reason      smallint,
    create_user      bigint,
    create_time      timestamptz(0) DEFAULT now(),
    update_user      bigint,
    update_time      timestamptz(0),
    is_deleted       smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_rpl_receipt_line PRIMARY KEY (id),
    CONSTRAINT uk_rpl_receipt_line_receipt_line UNIQUE (receipt_id, line_no),
    CONSTRAINT ck_rpl_receipt_line_qty CHECK (qty >= 0 AND diff_qty >= 0)
);
CREATE INDEX idx_rpl_receipt_line_receipt_id ON rpl_receipt_line (receipt_id);
CREATE INDEX idx_rpl_receipt_line_transfer_line_id ON rpl_receipt_line (transfer_line_id);

-- 库存
CREATE TABLE inv_batch (
    id              bigint       NOT NULL,
    company_id      bigint       NOT NULL,
    warehouse_id    bigint       NOT NULL,
    product_id      bigint       NOT NULL,
    batch_no        varchar(64)  NOT NULL DEFAULT '',
    production_date date,
    expiry_date     date,
    status          smallint     NOT NULL DEFAULT 1,
    create_user     bigint,
    create_time     timestamptz(0) DEFAULT now(),
    update_user     bigint,
    update_time     timestamptz(0),
    is_deleted      smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_inv_batch PRIMARY KEY (id),
    CONSTRAINT uk_inv_batch_warehouse_product_batch UNIQUE (warehouse_id, product_id, batch_no),
    CONSTRAINT ck_inv_batch_expiry CHECK (expiry_date IS NULL OR production_date IS NULL OR expiry_date >= production_date)
);
CREATE INDEX idx_inv_batch_product_id ON inv_batch (product_id);
CREATE INDEX idx_inv_batch_expiry_date ON inv_batch (expiry_date);

CREATE TABLE inv_balance (
    id            bigint       NOT NULL,
    company_id    bigint       NOT NULL,
    warehouse_id  bigint       NOT NULL,
    product_id    bigint       NOT NULL,
    batch_id      bigint       NOT NULL DEFAULT 0,
    stock_status  smallint     NOT NULL DEFAULT 1,
    qty           numeric(18,4) NOT NULL DEFAULT 0,
    locked_qty    numeric(18,4) NOT NULL DEFAULT 0,
    unit_cost     numeric(18,4) NOT NULL DEFAULT 0,
    amount        numeric(18,4) NOT NULL DEFAULT 0,
    version       integer      NOT NULL DEFAULT 0,
    create_user   bigint,
    create_time   timestamptz(0) DEFAULT now(),
    update_user   bigint,
    update_time   timestamptz(0),
    is_deleted    smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_inv_balance PRIMARY KEY (id),
    CONSTRAINT uk_inv_balance_warehouse_product_batch_status UNIQUE (warehouse_id, product_id, batch_id, stock_status),
    CONSTRAINT ck_inv_balance_qty CHECK (qty >= 0 AND locked_qty >= 0 AND amount >= 0)
);
CREATE INDEX idx_inv_balance_product_warehouse ON inv_balance (product_id, warehouse_id);

CREATE TABLE inv_txn (
    id           bigint       NOT NULL,
    company_id   bigint       NOT NULL,
    txn_no       varchar(40)  NOT NULL,
    txn_type     smallint     NOT NULL,
    biz_type     smallint     NOT NULL,
    biz_id       bigint       NOT NULL,
    biz_line_id  bigint,
    warehouse_id bigint       NOT NULL,
    product_id   bigint       NOT NULL,
    batch_id     bigint       NOT NULL DEFAULT 0,
    qty          numeric(18,4) NOT NULL,
    unit_cost    numeric(18,4) NOT NULL DEFAULT 0,
    amount       numeric(18,4) NOT NULL DEFAULT 0,
    occurred_at  timestamptz  NOT NULL,
    create_user  bigint,
    create_time  timestamptz(0) DEFAULT now(),
    update_user  bigint,
    update_time  timestamptz(0),
    is_deleted   smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_inv_txn PRIMARY KEY (id),
    CONSTRAINT uk_inv_txn_txn_no UNIQUE (txn_no)
);
CREATE INDEX idx_inv_txn_biz_type_biz_id ON inv_txn (biz_type, biz_id);
CREATE INDEX idx_inv_txn_warehouse_product_time ON inv_txn (warehouse_id, product_id, occurred_at);

-- POS
CREATE TABLE pos_shift (
    id            bigint       NOT NULL,
    company_id    bigint       NOT NULL,
    store_id      bigint       NOT NULL,
    shift_no      varchar(40)  NOT NULL,
    user_id       bigint       NOT NULL,
    status        smallint     NOT NULL,
    opening_cash  numeric(18,4) NOT NULL DEFAULT 0,
    expected_cash numeric(18,4) NOT NULL DEFAULT 0,
    actual_cash   numeric(18,4) NOT NULL DEFAULT 0,
    cash_diff     numeric(18,4) NOT NULL DEFAULT 0,
    opened_at     timestamptz  NOT NULL DEFAULT now(),
    closed_at     timestamptz,
    create_user   bigint,
    create_time   timestamptz(0) DEFAULT now(),
    update_user   bigint,
    update_time   timestamptz(0),
    is_deleted    smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_pos_shift PRIMARY KEY (id),
    CONSTRAINT uk_pos_shift_store_shift_no UNIQUE (store_id, shift_no)
);
CREATE INDEX idx_pos_shift_store_status_opened ON pos_shift (store_id, status, opened_at);
CREATE INDEX idx_pos_shift_user_id ON pos_shift (user_id);

CREATE TABLE pos_sale (
    id               bigint       NOT NULL,
    company_id       bigint       NOT NULL,
    store_id         bigint       NOT NULL,
    shift_id         bigint       NOT NULL,
    sale_no          varchar(40)  NOT NULL,
    client_sale_id   varchar(64)  NOT NULL,
    sale_type        smallint     NOT NULL,
    original_sale_id bigint,
    biz_date         date         NOT NULL,
    status           smallint     NOT NULL,
    gross_amount     numeric(18,4) NOT NULL DEFAULT 0,
    discount_amount  numeric(18,4) NOT NULL DEFAULT 0,
    net_amount       numeric(18,4) NOT NULL DEFAULT 0,
    tax_amount       numeric(18,4) NOT NULL DEFAULT 0,
    cost_amount      numeric(18,4) NOT NULL DEFAULT 0,
    offline_flag     smallint     NOT NULL DEFAULT 0,
    sync_status      smallint     NOT NULL DEFAULT 1,
    daily_id         bigint,
    version          integer      NOT NULL DEFAULT 0,
    create_user      bigint,
    create_time      timestamptz(0) DEFAULT now(),
    update_user      bigint,
    update_time      timestamptz(0),
    is_deleted       smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_pos_sale PRIMARY KEY (id),
    CONSTRAINT uk_pos_sale_sale_no UNIQUE (sale_no)
);
CREATE INDEX idx_pos_sale_store_date_status ON pos_sale (store_id, biz_date, status);
CREATE INDEX idx_pos_sale_shift_id ON pos_sale (shift_id);
CREATE INDEX idx_pos_sale_daily_id ON pos_sale (daily_id);
CREATE UNIQUE INDEX uk_pos_sale_store_client
    ON pos_sale (store_id, client_sale_id)
    WHERE is_deleted = 0;

CREATE TABLE pos_sale_line (
    id           bigint       NOT NULL,
    sale_id      bigint       NOT NULL,
    line_no      integer      NOT NULL,
    product_id   bigint       NOT NULL,
    batch_id     bigint       NOT NULL DEFAULT 0,
    qty          numeric(18,4) NOT NULL,
    retail_price numeric(18,4) NOT NULL,
    net_amount   numeric(18,4) NOT NULL,
    tax_rate     numeric(6,2) NOT NULL,
    tax_amount   numeric(18,4) NOT NULL,
    cost_unit    numeric(18,4) NOT NULL,
    cost_amount  numeric(18,4) NOT NULL,
    create_user  bigint,
    create_time  timestamptz(0) DEFAULT now(),
    update_user  bigint,
    update_time  timestamptz(0),
    is_deleted   smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_pos_sale_line PRIMARY KEY (id),
    CONSTRAINT uk_pos_sale_line_sale_line UNIQUE (sale_id, line_no)
);

CREATE TABLE pos_payment (
    id             bigint       NOT NULL,
    sale_id        bigint       NOT NULL,
    payment_method smallint     NOT NULL,
    amount         numeric(18,4) NOT NULL,
    transaction_no varchar(64),
    status         smallint     NOT NULL DEFAULT 1,
    create_user    bigint,
    create_time    timestamptz(0) DEFAULT now(),
    update_user    bigint,
    update_time    timestamptz(0),
    is_deleted     smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_pos_payment PRIMARY KEY (id)
);
CREATE INDEX idx_pos_payment_sale_id ON pos_payment (sale_id);

-- 日结
CREATE TABLE set_daily (
    id            bigint       NOT NULL,
    company_id    bigint       NOT NULL,
    store_id      bigint       NOT NULL,
    biz_date      date         NOT NULL,
    status        smallint     NOT NULL,
    gross_sales   numeric(18,4) NOT NULL DEFAULT 0,
    return_amount numeric(18,4) NOT NULL DEFAULT 0,
    net_sales     numeric(18,4) NOT NULL DEFAULT 0,
    tax_amount    numeric(18,4) NOT NULL DEFAULT 0,
    cost_amount   numeric(18,4) NOT NULL DEFAULT 0,
    expected_cash numeric(18,4) NOT NULL DEFAULT 0,
    actual_cash   numeric(18,4) NOT NULL DEFAULT 0,
    cash_diff     numeric(18,4) NOT NULL DEFAULT 0,
    total_diff    numeric(18,4) NOT NULL DEFAULT 0,
    voucher_id    bigint,
    confirmed_by  bigint,
    confirmed_at  timestamptz,
    version       integer      NOT NULL DEFAULT 0,
    create_user   bigint,
    create_time   timestamptz(0) DEFAULT now(),
    update_user   bigint,
    update_time   timestamptz(0),
    is_deleted    smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_set_daily PRIMARY KEY (id),
    CONSTRAINT uk_set_daily_store_date UNIQUE (store_id, biz_date)
);
CREATE INDEX idx_set_daily_store_status_date ON set_daily (store_id, status, biz_date);

CREATE TABLE set_daily_payment (
    id              bigint       NOT NULL,
    daily_id        bigint       NOT NULL,
    payment_method  smallint     NOT NULL,
    expected_amount numeric(18,4) NOT NULL DEFAULT 0,
    actual_amount   numeric(18,4) NOT NULL DEFAULT 0,
    difference      numeric(18,4) NOT NULL DEFAULT 0,
    remark          varchar(200),
    create_user     bigint,
    create_time     timestamptz(0) DEFAULT now(),
    update_user     bigint,
    update_time     timestamptz(0),
    is_deleted      smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_set_daily_payment PRIMARY KEY (id),
    CONSTRAINT uk_set_daily_payment_daily_method UNIQUE (daily_id, payment_method)
);

CREATE TABLE set_payment_statement (
    id             bigint       NOT NULL,
    company_id     bigint       NOT NULL,
    store_id       bigint       NOT NULL,
    biz_date       date         NOT NULL,
    payment_method smallint     NOT NULL,
    transaction_no varchar(64)  NOT NULL,
    amount         numeric(18,4) NOT NULL,
    source_file    varchar(200),
    imported_at    timestamptz  NOT NULL DEFAULT now(),
    create_user    bigint,
    create_time    timestamptz(0) DEFAULT now(),
    update_user    bigint,
    update_time    timestamptz(0),
    is_deleted     smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_set_payment_statement PRIMARY KEY (id),
    CONSTRAINT uk_set_payment_statement_method_txn UNIQUE (payment_method, transaction_no)
);

CREATE TABLE set_daily_diff (
    id             bigint       NOT NULL,
    daily_id       bigint       NOT NULL,
    payment_method smallint     NOT NULL,
    difference     numeric(18,4) NOT NULL,
    reason         varchar(200) NOT NULL,
    status         smallint     NOT NULL,
    applied_by     bigint       NOT NULL,
    approved_by    bigint,
    approved_at    timestamptz,
    create_user    bigint,
    create_time    timestamptz(0) DEFAULT now(),
    update_user    bigint,
    update_time    timestamptz(0),
    is_deleted     smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_set_daily_diff PRIMARY KEY (id),
    CONSTRAINT uk_set_daily_diff_daily_method UNIQUE (daily_id, payment_method)
);

-- 财务
CREATE TABLE fin_account (
    id         bigint       NOT NULL,
    company_id bigint       NOT NULL,
    code       varchar(32)  NOT NULL,
    name       varchar(100) NOT NULL,
    category   smallint     NOT NULL,
    direction  smallint     NOT NULL,
    is_leaf    smallint     NOT NULL DEFAULT 1,
    status     smallint     NOT NULL DEFAULT 1,
    create_user bigint,
    create_time timestamptz(0) DEFAULT now(),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_account PRIMARY KEY (id),
    CONSTRAINT uk_fin_account_company_code UNIQUE (company_id, code)
);
CREATE INDEX idx_fin_account_company_status ON fin_account (company_id, status);

CREATE TABLE fin_rule (
    id                bigint       NOT NULL,
    company_id        bigint       NOT NULL,
    biz_type          smallint     NOT NULL,
    debit_account_id  bigint       NOT NULL,
    credit_account_id bigint       NOT NULL,
    status            smallint     NOT NULL DEFAULT 1,
    remark            varchar(255),
    create_user       bigint,
    create_time       timestamptz(0) DEFAULT now(),
    update_user       bigint,
    update_time       timestamptz(0),
    is_deleted        smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_rule PRIMARY KEY (id),
    CONSTRAINT uk_fin_rule_company_biz_type UNIQUE (company_id, biz_type)
);
CREATE INDEX idx_fin_rule_debit_account_id ON fin_rule (debit_account_id);
CREATE INDEX idx_fin_rule_credit_account_id ON fin_rule (credit_account_id);

CREATE TABLE fin_period (
    id         bigint       NOT NULL,
    company_id bigint       NOT NULL,
    period     varchar(7)   NOT NULL,
    status     smallint     NOT NULL,
    closed_by  bigint,
    closed_at  timestamptz,
    create_user bigint,
    create_time timestamptz(0) DEFAULT now(),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_period PRIMARY KEY (id),
    CONSTRAINT uk_fin_period_company_period UNIQUE (company_id, period),
    CONSTRAINT ck_fin_period_format CHECK (period ~ '^[0-9]{4}-[0-9]{2}$')
);
CREATE INDEX idx_fin_period_company_status ON fin_period (company_id, status);

CREATE TABLE fin_voucher (
    id                  bigint       NOT NULL,
    company_id          bigint       NOT NULL,
    voucher_no          varchar(40)  NOT NULL,
    voucher_date        date         NOT NULL,
    period              varchar(7)   NOT NULL,
    source_type         smallint     NOT NULL,
    source_id           bigint       NOT NULL,
    status              smallint     NOT NULL,
    total_debit         numeric(18,4) NOT NULL,
    total_credit        numeric(18,4) NOT NULL,
    posted_at           timestamptz,
    posted_by           bigint,
    reversed_voucher_id bigint,
    version             integer      NOT NULL DEFAULT 0,
    create_user         bigint,
    create_time         timestamptz(0) DEFAULT now(),
    update_user         bigint,
    update_time         timestamptz(0),
    is_deleted          smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_voucher PRIMARY KEY (id),
    CONSTRAINT uk_fin_voucher_company_no UNIQUE (company_id, voucher_no),
    CONSTRAINT ck_fin_voucher_balance CHECK (total_debit = total_credit)
);
CREATE INDEX idx_fin_voucher_company_date_status ON fin_voucher (company_id, voucher_date, status);
CREATE UNIQUE INDEX uk_fin_voucher_source_active ON fin_voucher (source_type, source_id) WHERE status <> 3;

CREATE TABLE fin_voucher_line (
    id         bigint       NOT NULL,
    voucher_id bigint       NOT NULL,
    line_no    integer      NOT NULL,
    account_id bigint       NOT NULL,
    summary    varchar(200) NOT NULL,
    debit      numeric(18,4) NOT NULL DEFAULT 0,
    credit     numeric(18,4) NOT NULL DEFAULT 0,
    store_id   bigint,
    product_id bigint,
    create_user bigint,
    create_time timestamptz(0) DEFAULT now(),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_voucher_line PRIMARY KEY (id),
    CONSTRAINT uk_fin_voucher_line_voucher_line UNIQUE (voucher_id, line_no),
    CONSTRAINT ck_fin_voucher_line_side CHECK (debit * credit = 0)
);
CREATE INDEX idx_fin_voucher_line_account_id ON fin_voucher_line (account_id);

-- 报表
CREATE TABLE rpt_export_task (
    id           bigint       NOT NULL,
    company_id   bigint       NOT NULL,
    user_id      bigint       NOT NULL,
    report_type  smallint     NOT NULL,
    query_params jsonb,
    status       smallint     NOT NULL DEFAULT 0,
    file_name    varchar(200),
    file_path    varchar(500),
    row_count    integer,
    error_msg    varchar(500),
    started_at   timestamptz,
    finished_at  timestamptz,
    create_user  bigint,
    create_time  timestamptz(0) DEFAULT now(),
    update_user  bigint,
    update_time  timestamptz(0),
    is_deleted   smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_rpt_export_task PRIMARY KEY (id)
);
CREATE INDEX idx_rpt_export_task_user_create_time ON rpt_export_task (user_id, create_time);
CREATE INDEX idx_rpt_export_task_company_status ON rpt_export_task (company_id, status);

-- AI 辅助
CREATE TABLE ai_model_config (
    id                   bigint       NOT NULL,
    scene                smallint     NOT NULL,
    version              varchar(32)  NOT NULL,
    provider             varchar(32)  NOT NULL,
    model_code           varchar(64)  NOT NULL,
    base_url_ref         varchar(200),
    api_key_ref          varchar(200),
    prompt_version       varchar(32)  NOT NULL,
    timeout_ms           integer      NOT NULL DEFAULT 30000,
    max_tokens           integer      NOT NULL DEFAULT 2000,
    temperature          numeric(3,2) NOT NULL DEFAULT 0.20,
    confidence_threshold numeric(5,2) NOT NULL DEFAULT 0.80,
    daily_token_limit    bigint,
    status               smallint     NOT NULL DEFAULT 0,
    create_user          bigint,
    create_time          timestamptz(0) DEFAULT now(),
    update_user          bigint,
    update_time          timestamptz(0),
    is_deleted           smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_ai_model_config PRIMARY KEY (id),
    CONSTRAINT uk_ai_model_config_scene_version UNIQUE (scene, version),
    CONSTRAINT ck_ai_model_status CHECK (status IN (0, 1)),
    CONSTRAINT ck_ai_model_temp CHECK (temperature >= 0 AND temperature <= 2),
    CONSTRAINT ck_ai_model_confidence CHECK (confidence_threshold >= 0 AND confidence_threshold <= 1),
    CONSTRAINT ck_ai_model_limit CHECK (daily_token_limit IS NULL OR daily_token_limit >= 0)
);
CREATE UNIQUE INDEX uk_ai_model_config_active ON ai_model_config (scene) WHERE status = 1;

CREATE TABLE ai_prompt_template (
    id            bigint       NOT NULL,
    scene         smallint     NOT NULL,
    version       varchar(32)  NOT NULL,
    system_prompt text         NOT NULL,
    user_template text         NOT NULL,
    output_schema jsonb        NOT NULL,
    status        smallint     NOT NULL DEFAULT 1,
    create_user   bigint,
    create_time   timestamptz(0) DEFAULT now(),
    update_user   bigint,
    update_time   timestamptz(0),
    is_deleted    smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_ai_prompt_template PRIMARY KEY (id),
    CONSTRAINT uk_ai_prompt_template_scene_version UNIQUE (scene, version),
    CONSTRAINT ck_ai_prompt_template_status CHECK (status IN (0, 1))
);

CREATE TABLE ai_call_log (
    id               bigint       NOT NULL,
    user_id          bigint       NOT NULL,
    scene            smallint     NOT NULL,
    model_code       varchar(64)  NOT NULL,
    prompt_version   varchar(32)  NOT NULL,
    biz_type         smallint,
    biz_id           bigint,
    request_summary  text,
    response_summary text,
    status           smallint     NOT NULL,
    latency_ms       integer      NOT NULL,
    token_in         integer      NOT NULL DEFAULT 0,
    token_out        integer      NOT NULL DEFAULT 0,
    error_code       varchar(32),
    trace_id         varchar(64),
    create_user      bigint,
    create_time      timestamptz(0) DEFAULT now(),
    update_user      bigint,
    update_time      timestamptz(0),
    is_deleted       smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_ai_call_log PRIMARY KEY (id)
);
CREATE INDEX idx_ai_call_log_biz_type_biz_id ON ai_call_log (biz_type, biz_id);
CREATE INDEX idx_ai_call_log_user_create_time ON ai_call_log (user_id, create_time);

CREATE TABLE ai_suggestion (
    id              bigint       NOT NULL,
    scene           smallint     NOT NULL,
    biz_type        smallint     NOT NULL,
    biz_id          bigint,
    suggestion_json jsonb        NOT NULL,
    confidence      numeric(5,2),
    status          smallint     NOT NULL,
    accepted_by     bigint,
    accepted_at     timestamptz,
    expires_at      timestamptz  NOT NULL,
    create_user     bigint,
    create_time     timestamptz(0) DEFAULT now(),
    update_user     bigint,
    update_time     timestamptz(0),
    is_deleted      smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_ai_suggestion PRIMARY KEY (id)
);
CREATE INDEX idx_ai_suggestion_biz_type_biz_id ON ai_suggestion (biz_type, biz_id);
CREATE INDEX idx_ai_suggestion_status_expires ON ai_suggestion (status, expires_at);

CREATE TABLE ai_feedback (
    id            bigint       NOT NULL,
    suggestion_id bigint       NOT NULL,
    user_id       bigint       NOT NULL,
    action        smallint     NOT NULL,
    reason        varchar(200),
    score         smallint,
    create_user   bigint,
    create_time   timestamptz(0) DEFAULT now(),
    update_user   bigint,
    update_time   timestamptz(0),
    is_deleted    smallint     NOT NULL DEFAULT 0,
    CONSTRAINT pk_ai_feedback PRIMARY KEY (id),
    CONSTRAINT ck_ai_feedback_action CHECK (action IN (1, 2, 3)),
    CONSTRAINT ck_ai_feedback_score CHECK (score IS NULL OR (score >= 1 AND score <= 5))
);
CREATE INDEX idx_ai_feedback_suggestion_id ON ai_feedback (suggestion_id);

COMMIT;
