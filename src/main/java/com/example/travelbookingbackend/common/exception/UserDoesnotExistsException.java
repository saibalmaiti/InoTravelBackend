package com.example.travelbookingbackend.common.exception;

public class UserDoesnotExistsException extends RuntimeException{
    public UserDoesnotExistsException(String s) {
        super(s);
    }
}
