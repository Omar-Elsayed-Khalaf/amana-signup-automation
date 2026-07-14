package com.amana.utils;

/**
 * Generates a unique email address for each execution.
 *
 * Uses the yopmail disposable-inbox domain: any @yopmail.com address already
 * exists the instant it is invented, so NO API call or mailbox provisioning is
 * needed. We only build a locally-unique string.
 *
 * Because the test stops at the password page, no verification email is ever
 * sent or read. The address only needs to be unique and well-formed so the
 * signup accepts it and the run stays repeatable.
 *
 * Timestamp (default) is human-readable and monotonic — easy to eyeball which
 * run created an address. A UUID variant is provided for collision-proof
 * uniqueness under parallel execution.
 */
public final class EmailGenerator {

    private static final String DOMAIN = "@yopmail.com";
    private static final String PREFIX = "amana_qa_";

    private EmailGenerator() {
    }

    /** e.g. amana_qa_1731501234567@yopmail.com */
    public static String generate() {
        return PREFIX + System.currentTimeMillis() + DOMAIN;
    }

    /** Collision-proof variant for parallel runs. */
    public static String generateUuid() {
        String uuidPart = java.util.UUID.randomUUID().toString().substring(0, 8);
        return PREFIX + uuidPart + DOMAIN;
    }
}
