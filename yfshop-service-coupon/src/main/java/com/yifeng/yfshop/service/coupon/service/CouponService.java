package com.yifeng.yfshop.service.coupon.service;

import com.yifeng.yfshop.common.domain.TbCoupon;
import com.yifeng.yfshop.common.domain.TbCouponUser;

/**
 * 优惠券服务接口
 * <p>Title: CouponService</p>
 * <p>Description: 提供优惠券领取、查询、使用等功能</p>
 *
 * @author Yifeng
 * @version 1.0.0
 * @date 2023/10/15 14:00
 */
public interface CouponService {
    /**
     * 领取优惠券
     *
     * @param userId   用户ID
     * @param couponId 优惠券ID
     * @return 是否领取成功
     */
    boolean receiveCoupon(Long userId, Long couponId);

    /**
     * 检查用户是否已经领取过该优惠券
     *
     * @param userId   用户ID
     * @param couponId 优惠券ID
     * @return 是否已领取
     */
    boolean checkUserCoupon(Long userId, Long couponId);

    /**
     * 减少优惠券库存
     *
     * @param couponId 优惠券ID
     * @return 是否减少成功
     */
    boolean decreaseCouponStock(Long couponId);

    /**
     * 根据ID获取优惠券
     *
     * @param couponId 优惠券ID
     * @return 优惠券信息
     */
    TbCoupon getCouponById(Long couponId);

    /**
     * 处理优惠券消息
     *
     * @param message 消息内容
     */
    void processCouponMessage(String message);
}