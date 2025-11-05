package com.apnaride.controller;

import com.apnaride.dto.PaymentIntentRequest;
import com.apnaride.model.PaymentTransaction;
import com.apnaride.model.Ride;
import com.apnaride.repository.PaymentTransactionRepository;
import com.apnaride.repository.RideRepository;
import com.apnaride.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    @Autowired
    private RideRepository rideRepository;

    @PostMapping("/create-intent")
    public ResponseEntity<?> createIntent(@RequestBody PaymentIntentRequest request) {
        PaymentTransaction txn = paymentService.createPaymentIntent(request);
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("transactionId", txn.getTransactionId());
        body.put("amount", txn.getAmount());
        return ResponseEntity.ok(body);
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody Map<String, Object> payload) {
        String txnId = (String) payload.getOrDefault("transactionId", "");
        Optional<PaymentTransaction> txnOpt = paymentTransactionRepository.findByTransactionId(txnId);
        if (txnOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("success", false, "error", "Transaction not found"));
        }
        PaymentTransaction updated = paymentService.processPayment(txnOpt.get().getId(), "Verified");
        return ResponseEntity.ok(Map.of("success", true, "status", updated.getStatus()));
    }

    @PostMapping("/cash")
    public ResponseEntity<?> cash(@RequestBody Map<String, Object> payload) {
        try {
            // rideId sent from frontend is bookingId string, so support both numeric and string
            Object rideIdObj = payload.get("rideId");
            Object amountObj = payload.get("amount");
            if (rideIdObj == null || amountObj == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", "rideId and amount are required"));
            }

            String bookingId = String.valueOf(rideIdObj);
            Optional<Ride> rideOpt = rideRepository.findByBookingId(bookingId);
            if (rideOpt.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("success", false, "error", "Ride not found"));
            }

            Ride ride = rideOpt.get();

            // Record cash transaction
            PaymentTransaction txn = new PaymentTransaction();
            txn.setRideId(ride.getId());
            txn.setCustomerId(ride.getCustomerId());
            txn.setDriverId(ride.getRiderId());
            txn.setAmount(((Number) Double.valueOf(String.valueOf(amountObj))).doubleValue());
            txn.setCurrency("INR");
            txn.setPaymentMethod("CASH");
            txn.setTransactionId("CASH-" + bookingId);
            txn.setStatus("SUCCESS");
            txn.setCompletedAt(LocalDateTime.now());
            paymentTransactionRepository.save(txn);

            // Optionally mark ride as COMPLETED only if not already
            if (!"COMPLETED".equalsIgnoreCase(ride.getStatus())) {
                ride.setStatus("COMPLETED");
                ride.setCompletedAt(LocalDateTime.now());
                rideRepository.save(ride);
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Cash payment recorded",
                    "transactionId", txn.getTransactionId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    @PostMapping("/upi")
    public ResponseEntity<?> upi(@RequestBody Map<String, Object> payload) {
        // Placeholder that mirrors success for demo
        return ResponseEntity.ok(Map.of("success", true));
    }

    @GetMapping("/history/{userId}")
    public ResponseEntity<?> history(@PathVariable Long userId) {
        List<PaymentTransaction> asCustomer = paymentTransactionRepository.findByCustomerId(userId);
        List<PaymentTransaction> asDriver = paymentTransactionRepository.findByDriverId(userId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "customer", asCustomer,
                "driver", asDriver
        ));
    }

    @PostMapping("/refund")
    public ResponseEntity<?> refund(@RequestBody Map<String, Object> payload) {
        String txnId = (String) payload.getOrDefault("transactionId", "");
        String reason = (String) payload.getOrDefault("reason", "");
        Optional<PaymentTransaction> txnOpt = paymentTransactionRepository.findByTransactionId(txnId);
        if (txnOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("success", false, "error", "Transaction not found"));
        }
        PaymentTransaction updated = paymentService.refundPayment(txnOpt.get().getId(), reason);
        return ResponseEntity.ok(Map.of("success", true, "status", updated.getStatus()));
    }
}
