package com.example.travelbookingbackend.common.enums;

public enum QueryStatus {
    OPEN,         // Newly created query
    IN_PROGRESS,  // Someone is handling the query
    RESOLVED,     // Issue solved
    CLOSED        // Query is closed without action
}