package com.example.travelbookingbackend.exception;

public class UserDoesnotExistsException extends RuntimeException{
    public UserDoesnotExistsException(String s) {
        super(s);
    }
}
