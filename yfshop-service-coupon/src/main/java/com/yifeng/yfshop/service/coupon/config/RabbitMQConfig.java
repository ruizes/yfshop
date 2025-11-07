package com.yifeng.yfshop.service.coupon.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * RabbitMQ配置类
 * <p>Title: RabbitMQConfig</p>
 * <p>Description: 配置消息队列和交换机</p>
 *
 * @author Yifeng
 * @version 1.0.0
 * @date 2023/10/15 14:00
 */
@Configuration
public class RabbitMQConfig {
    // 优惠券队列
    public static final String COUPON_QUEUE = "coupon_queue";
    // 优惠券死信队列
    public static final String COUPON_DEAD_QUEUE = "coupon_dead_queue";
    // 优惠券交换机
    public static final String COUPON_EXCHANGE = "coupon_exchange";
    // 优惠券死信交换机
    public static final String COUPON_DEAD_EXCHANGE = "coupon_dead_exchange";

    /**
     * 优惠券交换机
     *
     * @return 交换机
     */
    @Bean
    public DirectExchange couponExchange() {
        return new DirectExchange(COUPON_EXCHANGE, true, false);
    }

    /**
     * 优惠券死信交换机
     *
     * @return 死信交换机
     */
    @Bean
    public DirectExchange couponDeadExchange() {
        return new DirectExchange(COUPON_DEAD_EXCHANGE, true, false);
    }

    /**
     * 优惠券队列
     *
     * @return 队列
     */
    @Bean
    public Queue couponQueue() {
        Map<String, Object> args = new HashMap<>();
        // 设置死信交换机
        args.put("x-dead-letter-exchange", COUPON_DEAD_EXCHANGE);
        // 设置死信路由键
        args.put("x-dead-letter-routing-key", "");
        // 设置队列消息过期时间（1小时）
        args.put("x-message-ttl", 3600000);
        return new Queue(COUPON_QUEUE, true, false, false, args);
    }

    /**
     * 优惠券死信队列
     *
     * @return 死信队列
     */
    @Bean
    public Queue couponDeadQueue() {
        return new Queue(COUPON_DEAD_QUEUE, true, false, false);
    }

    /**
     * 优惠券队列绑定到交换机
     *
     * @return 绑定
     */
    @Bean
    public Binding couponBinding() {
        return BindingBuilder.bind(couponQueue()).to(couponExchange()).with("");
    }

    /**
     * 优惠券死信队列绑定到死信交换机
     *
     * @return 绑定
     */
    @Bean
    public Binding couponDeadBinding() {
        return BindingBuilder.bind(couponDeadQueue()).to(couponDeadExchange()).with("");
    }
}