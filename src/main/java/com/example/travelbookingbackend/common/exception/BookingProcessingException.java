package com.example.travelbookingbackend.common.exception;

public class BookingProcessingException extends RuntimeException {
    public BookingProcessingException(String message) {
        super(message);
    }
}