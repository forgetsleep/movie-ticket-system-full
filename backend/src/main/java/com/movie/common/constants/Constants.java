package com.movie.common.constants;

/**
 * System Constants
 */
public class Constants {
    /**
     * UTF-8 encoding
     */
    public static final String UTF8 = "UTF-8";

    /**
     * Redis key prefixes
     */
    public static final String REDIS_KEY_USER_TOKEN = "user:token:";
    public static final String REDIS_KEY_SEAT_LOCK = "seat:lock:";
    public static final String REDIS_KEY_MOVIE_CACHE = "movie:cache:";
    public static final String REDIS_KEY_SCHEDULE_CACHE = "schedule:cache:";
    public static final String REDIS_KEY_COUPON_STOCK = "coupon:stock:";

    /**
     * Seat lock expiration time (15 minutes)
     */
    public static final long SEAT_LOCK_EXPIRE_TIME = 15 * 60;

    /**
     * Order expiration time (30 minutes)
     */
    public static final long ORDER_EXPIRE_TIME = 30 * 60;

    /**
     * JWT token header name
     */
    public static final String TOKEN_HEADER = "Authorization";

    /**
     * JWT token prefix
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * Default admin username
     */
    public static final String DEFAULT_ADMIN_USERNAME = "admin";

    /**
     * VIP levels
     */
    public static final int VIP_LEVEL_NORMAL = 1;
    public static final int VIP_LEVEL_SILVER = 2;
    public static final int VIP_LEVEL_GOLD = 3;
    public static final int VIP_LEVEL_DIAMOND = 4;

    /**
     * Order status
     */
    public static final int ORDER_STATUS_PENDING = 0;
    public static final int ORDER_STATUS_PAID = 1;
    public static final int ORDER_STATUS_CANCELLED = 2;
    public static final int ORDER_STATUS_REFUNDED = 3;

    /**
     * Seat status
     */
    public static final int SEAT_STATUS_AVAILABLE = 1;
    public static final int SEAT_STATUS_RESERVED = 2;
    public static final int SEAT_STATUS_SOLD = 3;

    /**
     * Coupon status
     */
    public static final int COUPON_STATUS_UNUSED = 1;
    public static final int COUPON_STATUS_USED = 2;
    public static final int COUPON_STATUS_EXPIRED = 3;

    /**
     * Coupon type
     */
    public static final int COUPON_TYPE_MONEY_OFF = 1;
    public static final int COUPON_TYPE_DISCOUNT = 2;
    public static final int COUPON_TYPE_FIXED_AMOUNT = 3;

    /**
     * Refund status
     */
    public static final int REFUND_STATUS_PENDING = 0;
    public static final int REFUND_STATUS_APPROVED = 1;
    public static final int REFUND_STATUS_REJECTED = 2;
    public static final int REFUND_STATUS_COMPLETED = 3;

    /**
     * Refund rules (in minutes before showtime)
     */
    public static final int REFUND_TIME_LIMIT = 30;

    /**
     * Payment type
     */
    public static final String PAY_TYPE_ALIPAY = "Alipay";
    public static final String PAY_TYPE_WECHAT = "WeChat";

    /**
     * Points exchange rate (100 points = 1 yuan)
     */
    public static final int POINTS_EXCHANGE_RATE = 100;

    /**
     * Points earned per order (1% of amount)
     */
    public static final double POINTS_EARN_RATE = 0.01;

    /**
     * User behavior types
     */
    public static final int BEHAVIOR_TYPE_VIEW = 1;
    public static final int BEHAVIOR_TYPE_FAVORITE = 2;
    public static final int BEHAVIOR_TYPE_PURCHASE = 3;
    public static final int BEHAVIOR_TYPE_REVIEW = 4;
}
