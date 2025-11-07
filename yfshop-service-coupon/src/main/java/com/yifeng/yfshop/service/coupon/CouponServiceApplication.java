package com.yifeng.yfshop.service.coupon;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 优惠券服务启动类
 * <p>Title: CouponServiceApplication</p>
 * <p>Description: 启动优惠券服务</p>
 *
 * @author Yifeng
 * @version 1.0.0
 * @date 2023/10/15 14:00
 */
@SpringBootApplication(scanBasePackages = "com.yifeng.yfshop")
@EnableEurekaClient
@EnableTransactionManagement
public class CouponServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CouponServiceApplication.class, args);
    }
}