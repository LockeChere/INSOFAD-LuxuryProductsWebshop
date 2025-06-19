package com.luxuryproductsholding.api.DTO;

import com.luxuryproductsholding.api.models.Order;
import com.luxuryproductsholding.api.models.Order.ReturnStatus;

public class ReturnResponseDTO {
    private long orderId;
    private ReturnStatus returnStatus;
    private String message;

    public ReturnResponseDTO(Order order, String message) {
        this.orderId = order.getId();
        this.returnStatus = order.getReturnStatus();
        this.message = message;
    }

    // Getters and setters
    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public ReturnStatus getReturnStatus() {
        return returnStatus;
    }

    public void setReturnStatus(ReturnStatus returnStatus) {
        this.returnStatus = returnStatus;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
} 