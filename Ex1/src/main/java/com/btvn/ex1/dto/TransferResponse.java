package com.btvn.ex1.dto;

public record TransferResponse(
        String transactionId,
        TransactionStatus status,
        String message
) {
    public enum TransactionStatus {
        SUCCESS,
        FAILED
    }
}