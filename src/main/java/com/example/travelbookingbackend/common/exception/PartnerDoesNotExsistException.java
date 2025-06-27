package com.example.travelbookingbackend.common.exception;

public class PartnerDoesNotExsistException extends RuntimeException {
    public PartnerDoesNotExsistException(String message) {
        super(message);
    }
}
