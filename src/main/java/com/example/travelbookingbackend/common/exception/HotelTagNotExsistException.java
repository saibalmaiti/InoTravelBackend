package com.example.travelbookingbackend.common.exception;

public class HotelTagNotExsistException extends RuntimeException {
    public HotelTagNotExsistException(String message) {
        super(message);
    }
}
