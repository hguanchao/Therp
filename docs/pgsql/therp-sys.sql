-- Therp 系统管理表结构（PostgreSQL 16）
-- 仅包含 sys_* 表结构，不包含初始化数据

DROP TABLE IF EXISTS sys_config;
CREATE TABLE sys_config (
    id          bigint       NOT NULL,
    tenant_id   varchar(12)  NOT NULL DEFAULT '000000',
    name        varchar(100) NOT NULL,
    code        varchar(100) NOT NULL,
    value       varchar(500),
    is_internal smallint     DEFAULT 0,
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint     DEFAULT 0,
    CONSTRAINT pk_sys_config PRIMARY KEY (id)
);
CREATE INDEX idx_sys_config_code ON sys_config (code);
CREATE INDEX idx_sys_config_tenant_id ON sys_config (tenant_id);

DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    id          bigint      NOT NULL,
    tenant_id   varchar(12) NOT NULL DEFAULT '000000',
    parent_id   bigint      DEFAULT 0,
    ancestors   varchar(255),
    code        varchar(20) NOT NULL,
    name        varchar(50) NOT NULL,
    status      smallint    DEFAULT 1,
    sort        integer     DEFAULT 1,
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint    DEFAULT 0,
    CONSTRAINT pk_sys_dept PRIMARY KEY (id)
);
CREATE INDEX idx_sys_dept_parent_sort ON sys_dept (parent_id, sort);
CREATE INDEX idx_sys_dept_code ON sys_dept (code);

DROP TABLE IF EXISTS sys_dict;
CREATE TABLE sys_dict (
    id          bigint      NOT NULL,
    tenant_id   varchar(12) NOT NULL DEFAULT '000000',
    parent_id   bigint      DEFAULT 0,
    code        varchar(64) NOT NULL,
    label       varchar(50) NOT NULL,
    value       varchar(128),
    sort        integer     DEFAULT 1,
    status      smallint    NOT NULL DEFAULT 1,
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint    DEFAULT 0,
    CONSTRAINT pk_sys_dict PRIMARY KEY (id)
);
CREATE INDEX idx_sys_dict_code ON sys_dict (code);
CREATE INDEX idx_sys_dict_parent_sort ON sys_dict (parent_id, sort);

DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id          bigint      NOT NULL,
    tenant_id   varchar(12) NOT NULL DEFAULT '000000',
    parent_id   bigint      DEFAULT 0,
    name        varchar(50) NOT NULL,
    type        smallint    NOT NULL,
    icon        varchar(30),
    path        varchar(100),
    component   varchar(100),
    perms       varchar(100),
    is_show     smallint    DEFAULT 1,
    is_frame    smallint    DEFAULT 0,
    is_cache    smallint    DEFAULT 1,
    status      smallint    DEFAULT 1,
    sort        integer     DEFAULT 1,
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint    DEFAULT 0,
    CONSTRAINT pk_sys_menu PRIMARY KEY (id)
);
CREATE INDEX idx_sys_menu_parent_sort ON sys_menu (parent_id, sort);

DROP TABLE IF EXISTS sys_post;
CREATE TABLE sys_post (
    id          bigint      NOT NULL,
    tenant_id   varchar(12) NOT NULL DEFAULT '000000',
    code        varchar(20) NOT NULL,
    name        varchar(50) NOT NULL,
    status      smallint    DEFAULT 1,
    sort        integer     DEFAULT 1,
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint    DEFAULT 0,
    CONSTRAINT pk_sys_post PRIMARY KEY (id)
);
CREATE INDEX idx_sys_post_code ON sys_post (code);

DROP TABLE IF EXISTS sys_region;
CREATE TABLE sys_region (
    id          bigint       NOT NULL,
    parent_id   bigint       NOT NULL DEFAULT 0,
    code        varchar(32)  NOT NULL,
    name        varchar(128) NOT NULL,
    sort        integer      DEFAULT 1,
    status      smallint     DEFAULT 1,
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint     DEFAULT 0,
    CONSTRAINT pk_sys_region PRIMARY KEY (id)
);
CREATE INDEX idx_sys_region_parent_id_sort ON sys_region (parent_id, sort);
CREATE INDEX idx_sys_region_code ON sys_region (code);

DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          bigint       NOT NULL,
    tenant_id   varchar(12)  NOT NULL DEFAULT '000000',
    code        varchar(20)  NOT NULL,
    name        varchar(50)  NOT NULL,
    status      smallint     DEFAULT 1,
    data_scope  smallint     DEFAULT 1,
    sort        integer      DEFAULT 1,
    remark      varchar(255),
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint     DEFAULT 0,
    CONSTRAINT pk_sys_role PRIMARY KEY (id)
);
CREATE INDEX idx_sys_role_code ON sys_role (code);
CREATE INDEX idx_sys_role_status ON sys_role (status);

DROP TABLE IF EXISTS sys_role_dept;
CREATE TABLE sys_role_dept (
    role_id     bigint      NOT NULL,
    dept_id     bigint      NOT NULL,
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint    DEFAULT 0,
    CONSTRAINT pk_sys_role_dept PRIMARY KEY (role_id, dept_id)
);
CREATE INDEX idx_sys_role_dept_dept_id ON sys_role_dept (dept_id);

DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    role_id     bigint      NOT NULL,
    menu_id     bigint      NOT NULL,
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint    DEFAULT 0,
    CONSTRAINT pk_sys_role_menu PRIMARY KEY (role_id, menu_id)
);
CREATE INDEX idx_sys_role_menu_menu_id ON sys_role_menu (menu_id);

DROP TABLE IF EXISTS sys_tenant;
CREATE TABLE sys_tenant (
    id          bigint      NOT NULL,
    code        varchar(12) NOT NULL,
    name        varchar(20) NOT NULL,
    status      smallint    DEFAULT 1,
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint    DEFAULT 0,
    CONSTRAINT pk_sys_tenant PRIMARY KEY (id)
);
CREATE INDEX idx_sys_tenant_code ON sys_tenant (code);

DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          bigint       NOT NULL,
    tenant_id   varchar(12)  NOT NULL DEFAULT '000000',
    account     varchar(64)  NOT NULL,
    password    varchar(60)  NOT NULL,
    nickname    varchar(64)  NOT NULL,
    avatar      varchar(255),
    email       varchar(128),
    phone       varchar(20),
    birthday    date,
    gender      smallint,
    address     varchar(255),
    is_super    smallint     DEFAULT 0,
    status      smallint     DEFAULT 1,
    dept_id     varchar(255),
    post_id     varchar(255),
    oauth_id    varchar(255),
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint     DEFAULT 0,
    CONSTRAINT pk_sys_user PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_sys_user_account ON sys_user (account, tenant_id);
CREATE INDEX idx_sys_user_dept_id ON sys_user (dept_id);
CREATE INDEX idx_sys_user_status ON sys_user (status);

DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    user_id     bigint      NOT NULL,
    role_id     bigint      NOT NULL,
    create_user bigint,
    create_time timestamptz(0),
    update_user bigint,
    update_time timestamptz(0),
    is_deleted  smallint    DEFAULT 0,
    CONSTRAINT pk_sys_user_role PRIMARY KEY (user_id, role_id)
);
CREATE INDEX idx_sys_user_role_role_id ON sys_user_role (role_id);
