package com.yifeng.yfshop.common.domain;

import lombok.Data;
import tk.mybatis.mapper.annotation.KeySql;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 优惠券实体类
 * <p>Title: TbCoupon</p>
 * <p>Description: 优惠券表对应的实体类</p>
 *
 * @author Yifeng
 * @version 1.0.0
 * @date 2023/10/15 14:00
 */
@Data
@Table(name = "tb_coupon")
public class TbCoupon {
    @Id
    @KeySql(useGeneratedKeys = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String couponName;
    private Integer couponType;
    private BigDecimal couponValue;
    private BigDecimal minAmount;
    private Integer stock;
    private Date startTime;
    private Date endTime;
    private Date createTime;
    private Date updateTime;
}