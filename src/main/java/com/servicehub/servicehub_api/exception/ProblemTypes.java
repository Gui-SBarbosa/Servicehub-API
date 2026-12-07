package com.servicehub.servicehub_api.exception;

public final class ProblemTypes {
    private static final String PREFIX = "urn:servicehub:problem:";
    public static final String VALIDATION_ERROR = PREFIX + "validation-error";
    public static final String UNAUTHORIZED = PREFIX + "unauthorized";
    public static final String FORBIDDEN = PREFIX + "forbidden";
    public static final String NOT_FOUND = PREFIX + "not-found";
    public static final String EMAIL_ALREADY_EXISTS = PREFIX + "email-already-exists";
    public static final String BUSINESS_RULE = PREFIX + "business-rule";
    public static final String INVALID_TRANSITION = PREFIX + "invalid-transition";
    public static final String INTERNAL_ERROR = PREFIX + "internal-error";

    private ProblemTypes() {}
}
