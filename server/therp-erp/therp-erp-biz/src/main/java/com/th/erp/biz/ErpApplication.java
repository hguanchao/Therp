package com.th.erp.biz;

import com.th.common.core.constant.SysConst;
import com.th.common.web.annotation.CloudApplication;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * ERP 服务启动类
 */
@CloudApplication
@MapperScan(basePackages = "com.th.erp.biz", annotationClass = Mapper.class)
@EnableFeignClients({SysConst.BASE_PACKAGES})
public class ErpApplication {
    public static void main(String[] args) {
        SpringApplication.run(ErpApplication.class, args);
    }
}
