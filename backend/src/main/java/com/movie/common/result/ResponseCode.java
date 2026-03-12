package com.movie.common.result;

/**
 * Response Code Enum
 */
public enum ResponseCode {
    // Common codes
    SUCCESS(200, "Success"),
    ERROR(500, "Internal Server Error"),

    // Client error codes (4xx)
    BAD_REQUEST(400, "Bad Request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    NOT_FOUND(404, "Not Found"),
    METHOD_NOT_ALLOWED(405, "Method Not Allowed"),
    CONFLICT(409, "Conflict"),

    // User related
    USER_NOT_FOUND(1001, "User not found"),
    USER_ALREADY_EXISTS(1002, "User already exists"),
    INVALID_PASSWORD(1003, "Invalid password"),
    INVALID_TOKEN(1004, "Invalid or expired token"),
    USER_DISABLED(1005, "User account is disabled"),

    // Movie related
    MOVIE_NOT_FOUND(2001, "Movie not found"),
    MOVIE_NOT_AVAILABLE(2002, "Movie is not available"),
    CINEMA_NOT_FOUND(2003, "Cinema not found"),
    SCHEDULE_NOT_FOUND(2004, "Schedule not found"),
    SCHEDULE_NOT_AVAILABLE(2005, "Schedule is not available"),
    SEAT_NOT_AVAILABLE(2006, "Selected seats are not available"),

    // Order related
    ORDER_NOT_FOUND(3001, "Order not found"),
    ORDER_EXPIRED(3002, "Order has expired"),
    ORDER_ALREADY_PAID(3003, "Order has already been paid"),
    ORDER_CANNOT_CANCEL(3004, "Order cannot be cancelled"),

    // Payment related
    PAYMENT_FAILED(4001, "Payment failed"),
    PAYMENT_TIMEOUT(4002, "Payment timeout"),
    REFUND_FAILED(4003, "Refund failed"),

    // Coupon related
    COUPON_NOT_FOUND(5001, "Coupon not found"),
    COUPON_EXPIRED(5002, "Coupon has expired"),
    COUPON_ALREADY_USED(5003, "Coupon has already been used"),
    COUPON_NOT_AVAILABLE(5004, "Coupon is not available"),
    COUPON_LIMIT_EXCEEDED(5005, "Coupon limit exceeded"),

    // VIP related
    INSUFFICIENT_POINTS(6001, "Insufficient points"),
    VIP_EXPIRED(6002, "VIP membership has expired"),

    // Parameter validation
    VALIDATION_ERROR(7001, "Parameter validation failed"),
    MISSING_REQUIRED_PARAMETER(7002, "Missing required parameter");

    private final Integer code;
    private final String message;

    ResponseCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
