package com.pawan.fintech.payment.entity;

public enum OutboxStatus {
    PENDING,
    PUBLISHED,
    FAILED,
    DEAD
}