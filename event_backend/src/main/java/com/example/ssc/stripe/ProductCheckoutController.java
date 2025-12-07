package com.example.ssc.stripe;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Collections; // Import this
import java.util.List;        // Import this

@RestController
@RequestMapping("/product")
public class ProductCheckoutController {
    private StripeService stripeService;

    public ProductCheckoutController(StripeService stripeService) {
        this.stripeService = stripeService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<StripeResponse> checkoutProducts(@RequestBody ProductRequest productRequest) {
        List<ProductRequest> productList = Collections.singletonList(productRequest);

        StripeResponse stripeResponse = stripeService.checkoutProducts(productList);
        return ResponseEntity.status(HttpStatus.OK).body(stripeResponse);
    }
}
