
package com.bhavana.eventbooking;

public class ConfirmRequest {

    private String idempotencyKey;

    public ConfirmRequest() {
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }
}
