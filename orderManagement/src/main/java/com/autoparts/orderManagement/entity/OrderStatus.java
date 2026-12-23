package com.autoparts.orderManagement.entity;

/** Flow: CREATED -> CONFIRMED (stock deducted) -> INVOICED. CANCELLED is possible until invoiced. */
public enum OrderStatus {
    CREATED,
    CONFIRMED,
    INVOICED,
    CANCELLED
}
