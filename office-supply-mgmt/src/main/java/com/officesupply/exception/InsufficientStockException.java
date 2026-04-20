package com.officesupply.exception;

public class InsufficientStockException extends RuntimeException {
    private final int availableStock;
    private final int requestedQuantity;

    public InsufficientStockException(String itemName, int available, int requested) {
        super(String.format("Insufficient stock for '%s': available=%d, requested=%d", itemName, available, requested));
        this.availableStock = available;
        this.requestedQuantity = requested;
    }

    public int getAvailableStock() { return availableStock; }
    public int getRequestedQuantity() { return requestedQuantity; }
}
