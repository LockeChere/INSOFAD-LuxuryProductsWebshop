package com.luxuryproductsholding.api.DTO;

public class OrderStatusUpdateDTO {
    private String status;

    public OrderStatusUpdateDTO() {
    }

    public OrderStatusUpdateDTO(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
} 