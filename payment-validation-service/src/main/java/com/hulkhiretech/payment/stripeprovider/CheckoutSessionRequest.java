package com.hulkhiretech.payment.stripeprovider;

import lombok.Data;

import java.util.List;

@Data
public class CheckoutSessionRequest {

    private String cancelUrl;
    private String successUrl;
    private List<LineItem>lineItems;

    @Data
    public static class LineItem{
        private Integer quantity;
        private String currency;
        private String productName;
        private Integer unitAmount;
    }


}
