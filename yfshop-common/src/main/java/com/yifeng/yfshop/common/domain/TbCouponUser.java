package com.yifeng.yfshop.common.domain;

import lombok.Data;
import tk.mybatis.mapper.annotation.KeySql;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 优惠券用户关联实体类
 * <p>Title: TbCouponUser</p>
 * <p>Description: 优惠券用户关联表对应的实体类</p>
 *
 * @author Yifeng
 * @version 1.0.0
 * @date 2023/10/15 14:00
 */
@Data
@Table(name = "tb_coupon_user")
public class TbCouponUser {
    @Id
    @KeySql(useGeneratedKeys = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long couponId;
    private Integer status;
    private Date useTime;
    private Date createTime;
}