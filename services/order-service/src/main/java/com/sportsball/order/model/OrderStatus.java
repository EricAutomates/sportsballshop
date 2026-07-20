package com.sportsball.order.model;

public enum OrderStatus {
    /** Order has been created and is awaiting an inventory decision. */
    PENDING,
    /** Inventory was reserved successfully. */
    CONFIRMED,
    /** One or more items were out of stock. */
    OUT_OF_STOCK,
    /** Order could not be processed (e.g. unknown product). */
    FAILED
}
