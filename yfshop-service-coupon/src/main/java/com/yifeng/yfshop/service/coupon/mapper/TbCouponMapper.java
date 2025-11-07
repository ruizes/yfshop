package com.yifeng.yfshop.service.coupon.mapper;

import com.yifeng.yfshop.common.domain.TbCoupon;
import tk.mybatis.mapper.common.Mapper;

/**
 * 优惠券Mapper接口
 * <p>Title: TbCouponMapper</p>
 * <p>Description: 操作优惠券表的Mapper接口</p>
 *
 * @author Yifeng
 * @version 1.0.0
 * @date 2023/10/15 14:00
 */
public interface TbCouponMapper extends Mapper<TbCoupon> {
    /**
     * 减少优惠券库存
     *
     * @param couponId 优惠券ID
     * @return 影响的行数
     */
    int decreaseStock(Long couponId);

    /**
     * 增加优惠券库存
     *
     * @param couponId 优惠券ID
     * @return 影响的行数
     */
    int increaseStock(Long couponId);
}