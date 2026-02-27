package com.avryahov.bankcardsapi.exception.base;

public enum ExceptionDomainZone {
    AUTH("AUTH", 1000, 1999),
    USER("USER", 2000, 2999),
    CARD("CARD", 3000, 3999),
    VALIDATION("VALIDATION", 4000, 4999),
    SYSTEM("SYSTEM", 9000, 9999);

    private final String prefix;
    private final int minCode;
    private final int maxCode;

    ExceptionDomainZone(String prefix, int minCode, int maxCode) {
        this.prefix = prefix;
        this.minCode = minCode;
        this.maxCode = maxCode;
    }

    public boolean contains(int code) {
        return code >= minCode && code <= maxCode;
    }

    public String format(int code) {
        return prefix + "-" + code;
    }
}
