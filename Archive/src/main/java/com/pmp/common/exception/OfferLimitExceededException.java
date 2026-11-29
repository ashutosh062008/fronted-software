package com.pmp.common.exception;

public class OfferLimitExceededException extends RuntimeException {
    public OfferLimitExceededException(String message) {
        super(message);
    }
}

