package com.example.travelbookingbackend.profileservice.dto;

import lombok.Data;

@Data
public class UserUpdateDTO {
    private String name;
    private String phone;
    private String address;
}
