package com.yifeng.yfshop.service.coupon.listener;

import com.yifeng.yfshop.service.coupon.service.CouponService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 优惠券消息监听器
 * <p>Title: CouponMessageListener</p>
 * <p>Description: 处理优惠券领取消息</p>
 *
 * @author Yifeng
 * @version 1.0.0
 * @date 2023/10/15 14:00
 */
@Component
public class CouponMessageListener {
    private static final Logger logger = LoggerFactory.getLogger(CouponMessageListener.class);

    @Autowired
    private CouponService couponService;

    /**
     * 监听优惠券队列
     *
     * @param message 消息内容
     */
    @RabbitListener(queues = "coupon_queue")
    public void processCouponMessage(String message) {
        try {
            logger.info("接收到优惠券消息: {}", message);
            couponService.processCouponMessage(message);
            logger.info("处理优惠券消息成功: {}", message);
        } catch (Exception e) {
            logger.error("处理优惠券消息失败: {}", message, e);
            // TODO: 可以添加消息重试机制
        }
    }

    /**
     * 监听优惠券死信队列
     *
     * @param message 消息内容
     */
    @RabbitListener(queues = "coupon_dead_queue")
    public void processDeadCouponMessage(String message) {
        try {
            logger.info("接收到优惠券死信消息: {}", message);
            // TODO: 处理死信消息，如记录日志、人工干预等
            logger.info("处理优惠券死信消息成功: {}", message);
        } catch (Exception e) {
            logger.error("处理优惠券死信消息失败: {}", message, e);
        }
    }
}