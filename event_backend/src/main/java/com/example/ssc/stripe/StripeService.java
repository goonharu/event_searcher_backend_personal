package com.example.ssc.stripe;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

public class StripeService {

    @Value("${stripe.secretKey}")
    private String secretKey;

    @Value("${frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public StripeResponse checkoutProducts(List<ProductRequest> productRequests) {
        Stripe.apiKey = secretKey;

        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("Stripe secret key not configured");
        }

        SessionCreateParams.Builder paramsBuilder = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(frontendUrl + "/payment/success")
                .setCancelUrl(frontendUrl + "/payment/cancel");


//        SessionCreateParams.Builder paramsBuilder = SessionCreateParams.builder()
//                .setMode(SessionCreateParams.Mode.PAYMENT)
//                .setSuccessUrl("http://localhost:5173/payment/success")
//                .setCancelUrl("http://localhost:5173/payment/cancel");


        for (ProductRequest productRequest : productRequests) {
            SessionCreateParams.LineItem.PriceData.ProductData productData = SessionCreateParams.LineItem.PriceData.ProductData.builder()
                    .setName(productRequest.getName())
                    .build();

            SessionCreateParams.LineItem.PriceData priceData = SessionCreateParams.LineItem.PriceData.builder()
                    .setCurrency(productRequest.getCurrency() == null ? "THB" : productRequest.getCurrency())
                    .setUnitAmount(productRequest.getAmount())
                    .setProductData(productData)
                    .build();

            SessionCreateParams.LineItem lineItem = SessionCreateParams.LineItem.builder()
                    .setQuantity(productRequest.getQuantity())
                    .setPriceData(priceData)
                    .build();

            paramsBuilder.addLineItem(lineItem);

        }

        Session session = null;

        try {
            session = Session.create(paramsBuilder.build());
        } catch (StripeException e) {
            System.out.println(e.getMessage());
        }

        return StripeResponse.builder()
                .status("SUCCESS")
                .message("Payment created")
                .sessionId(session.getId())
                .sessionUrl(session.getUrl())
                .build();

    }
}
