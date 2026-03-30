package com.ecommerce;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Coupon {
    @Id
    private String code;
    private String type; // "percent" or "flat"
    private Double value;

    public Coupon() {}

    public Coupon(String code, String type, Double value) {
        this.code = code;
        this.type = type;
        this.value = value;
    }

    // Getters and Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }
}