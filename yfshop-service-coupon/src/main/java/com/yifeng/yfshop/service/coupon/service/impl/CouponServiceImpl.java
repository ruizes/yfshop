package com.yifeng.yfshop.service.coupon.service.impl;

import com.yifeng.yfshop.common.domain.TbCoupon;
import com.yifeng.yfshop.common.domain.TbCouponUser;
import com.yifeng.yfshop.service.coupon.mapper.TbCouponMapper;
import com.yifeng.yfshop.service.coupon.mapper.TbCouponUserMapper;
import com.yifeng.yfshop.service.coupon.service.CouponService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

/**
 * 优惠券服务实现类
 * <p>Title: CouponServiceImpl</p>
 * <p>Description: 实现优惠券领取、查询、使用等功能</p>
 *
 * @author Yifeng
 * @version 1.0.0
 * @date 2023/10/15 14:00
 */
@Service
public class CouponServiceImpl implements CouponService {
    private static final Logger logger = LoggerFactory.getLogger(CouponServiceImpl.class);

    @Autowired
    private TbCouponMapper tbCouponMapper;

    @Autowired
    private TbCouponUserMapper tbCouponUserMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    // Redis键前缀
    private static final String COUPON_STOCK_KEY = "coupon:stock:";
    private static final String USER_COUPON_KEY = "coupon:user:";
    private static final String COUPON_LOCK_KEY = "coupon:lock:";

    // RabbitMQ队列名称
    private static final String COUPON_QUEUE = "coupon_queue";
    private static final String COUPON_DEAD_QUEUE = "coupon_dead_queue";
    private static final String COUPON_EXCHANGE = "coupon_exchange";
    private static final String COUPON_DEAD_EXCHANGE = "coupon_dead_exchange";

    @Override
    public boolean receiveCoupon(Long userId, Long couponId) {
        // 1. 限流防刷：检查用户领取频率
        String limitKey = "coupon:limit:" + userId;
        Long count = redisTemplate.opsForValue().increment(limitKey);
        if (count == 1) {
            redisTemplate.expire(limitKey, 60, TimeUnit.SECONDS);
        } else if (count > 5) {
            logger.warn("用户领取优惠券过于频繁，userId: {}, couponId: {}", userId, couponId);
            return false;
        }

        // 2. Redis预校验：检查库存和是否已领取
        String stockKey = COUPON_STOCK_KEY + couponId;
        String userCouponKey = USER_COUPON_KEY + userId + ":" + couponId;

        // 检查是否已领取
        Boolean hasReceived = redisTemplate.hasKey(userCouponKey);
        if (hasReceived != null && hasReceived) {
            logger.warn("用户已领取过该优惠券，userId: {}, couponId: {}", userId, couponId);
            return false;
        }

        // 检查库存
        Integer stock = (Integer) redisTemplate.opsForValue().get(stockKey);
        if (stock == null || stock <= 0) {
            logger.warn("优惠券库存不足，couponId: {}", couponId);
            return false;
        }

        // 3. 获取Redisson公平锁
        String lockKey = COUPON_LOCK_KEY + couponId;
        RLock lock = redissonClient.getFairLock(lockKey);

        try {
            // 尝试获取锁，等待时间3秒，自动续期
            boolean isLocked = lock.tryLock(3, TimeUnit.SECONDS);
            if (!isLocked) {
                logger.warn("获取锁失败，userId: {}, couponId: {}", userId, couponId);
                return false;
            }

            // 4. 数据库双重校验：检查库存和是否已领取
            TbCoupon coupon = tbCouponMapper.selectByPrimaryKey(couponId);
            if (coupon == null || coupon.getStock() <= 0) {
                logger.warn("优惠券库存不足，couponId: {}", couponId);
                return false;
            }

            TbCouponUser couponUser = new TbCouponUser();
            couponUser.setUserId(userId);
            couponUser.setCouponId(couponId);
            TbCouponUser existingCouponUser = tbCouponUserMapper.selectOne(couponUser);
            if (existingCouponUser != null) {
                logger.warn("用户已领取过该优惠券，userId: {}, couponId: {}", userId, couponId);
                return false;
            }

            // 5. 扣减库存
            boolean stockDecreased = decreaseCouponStock(couponId);
            if (!stockDecreased) {
                logger.warn("扣减库存失败，couponId: {}", couponId);
                return false;
            }

            // 6. 保存领取记录
            TbCouponUser newCouponUser = new TbCouponUser();
            newCouponUser.setUserId(userId);
            newCouponUser.setCouponId(couponId);
            newCouponUser.setStatus(0); // 未使用
            int result = tbCouponUserMapper.insert(newCouponUser);
            if (result <= 0) {
                logger.error("保存领取记录失败，userId: {}, couponId: {}", userId, couponId);
                // 回滚库存
                redisTemplate.opsForValue().increment(stockKey);
                tbCouponMapper.increaseStock(couponId);
                return false;
            }

            // 7. 更新Redis缓存
            redisTemplate.opsForValue().decrement(stockKey);
            redisTemplate.opsForValue().set(userCouponKey, "1", 7, TimeUnit.DAYS);

            // 8. 发送MQ消息，用于后续处理
            String message = userId + "," + couponId;
            rabbitTemplate.convertAndSend(COUPON_EXCHANGE, "", message);

            logger.info("用户领取优惠券成功，userId: {}, couponId: {}", userId, couponId);
            return true;
        } catch (InterruptedException e) {
            logger.error("领取优惠券失败，userId: {}, couponId: {}", userId, couponId, e);
            Thread.currentThread().interrupt();
            return false;
        } finally {
            // 释放锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public boolean checkUserCoupon(Long userId, Long couponId) {
        String userCouponKey = USER_COUPON_KEY + userId + ":" + couponId;
        Boolean hasReceived = redisTemplate.hasKey(userCouponKey);
        if (hasReceived != null && hasReceived) {
            return true;
        }

        TbCouponUser couponUser = new TbCouponUser();
        couponUser.setUserId(userId);
        couponUser.setCouponId(couponId);
        TbCouponUser existingCouponUser = tbCouponUserMapper.selectOne(couponUser);
        return existingCouponUser != null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean decreaseCouponStock(Long couponId) {
        int result = tbCouponMapper.decreaseStock(couponId);
        return result > 0;
    }

    @Override
    public TbCoupon getCouponById(Long couponId) {
        return tbCouponMapper.selectByPrimaryKey(couponId);
    }

    @Override
    public void processCouponMessage(String message) {
        // 处理优惠券领取后的后续逻辑，如发送通知等
        logger.info("处理优惠券消息: {}", message);
        // 解析消息
        String[] parts = message.split(",");
        if (parts.length != 2) {
            logger.error("消息格式错误: {}", message);
            return;
        }
        Long userId = Long.parseLong(parts[0]);
        Long couponId = Long.parseLong(parts[1]);

        // TODO: 实现后续处理逻辑，如发送短信通知、推送消息等
        logger.info("用户{}领取优惠券{}的后续处理完成", userId, couponId);
    }
}