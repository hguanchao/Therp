package com.th.common.core.constant;

/**
 * 系统常量
 */
public interface SysConst {

    String BASE_PACKAGES        = "com.th";
    String VERSION              = "1.0.0";
    String DEV                  = "dev";
    String PROD                 = "prod";
    String TEST                 = "test";

    String APPLICATION_GATEWAY_NAME = "therp-gateway";
    String APPLICATION_AUTH_NAME    = "therp-auth";
    String APPLICATION_SYSTEM_NAME  = "therp-system";

    String  TENANT_ID         = "Tenant-Id";
    String  DEFAULT_TENANT    = "000000";
    String  DEFAULT_PASSWORD  = "123456";
    Long    TOP_PARENT_ID     = 0L;
    String  SUPER_ADMIN_CODE  = "admin";

    String GATEWAY_CACHE_PREFIX = APPLICATION_GATEWAY_NAME + StrConst.COLON;
    String AUTH_CACHE_PREFIX    = APPLICATION_AUTH_NAME + StrConst.COLON;
    String SYSTEM_CACHE_PREFIX  = APPLICATION_SYSTEM_NAME + StrConst.COLON;
}
