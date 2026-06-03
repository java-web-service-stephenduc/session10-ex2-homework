package com.re.ex.controller;

import com.re.ex.dto.CreateAccountRequest;
import com.re.ex.dto.CreateOrderRequest;
import com.re.ex.dto.PayRequest;
import com.re.ex.entity.Order;
import com.re.ex.entity.UserAccount;
import com.re.ex.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/accounts")
    public ResponseEntity<UserAccount> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createAccount(request));
    }

    @PostMapping("/orders")
    public ResponseEntity<Order> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createOrder(request));
    }

    @PostMapping("/payment/pay")
    public ResponseEntity<Order> pay(@Valid @RequestBody PayRequest request) {
        return ResponseEntity.ok(paymentService.pay(request));
    }
}