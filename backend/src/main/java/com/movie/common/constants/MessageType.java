package com.movie.common.constants;

/**
 * Message Type Constants
 */
public class MessageType {
    /** Order notification */
    public static final int ORDER = 1;

    /** Coupon notification */
    public static final int COUPON = 2;

    /** System notification */
    public static final int SYSTEM = 3;

    /** Promotion notification */
    public static final int PROMOTION = 4;

    /** Review like notification */
    public static final int REVIEW_LIKE = 5;

    private MessageType() {
        // Prevent instantiation
    }
}
