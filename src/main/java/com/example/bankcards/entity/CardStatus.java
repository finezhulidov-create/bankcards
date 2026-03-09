package com.example.bankcards.entity;

public enum CardStatus {
    ACTIVE,
    BLOCKED,
    EXPIRED;

    public boolean isOperational(){
        return this == ACTIVE;
    }
}
