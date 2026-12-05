package Sweatify.backend.controller;

import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.Payment;
import Sweatify.backend.model.enums.PaymentMethod;
import Sweatify.backend.model.enums.PaymentStatus;
import Sweatify.backend.service.PaymentService;

@RestController
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // GET /api/payment-methods   (payment selector in the booking overlay)
    @GetMapping("/payment-methods")
    public List<PaymentMethod> getPaymentMethods() {
        return paymentService.findPaymentMethods();
    }

    // GET /api/payments
    @GetMapping("/payments")
    public List<Payment> getAll() {
        return paymentService.findAll();
    }

    // GET /api/payments/{id}
    @GetMapping("/payments/{id}")
    public Payment getById(@PathVariable("id") ObjectId id) {
        return paymentService.findById(id);
    }

    // GET /api/payments/booking/{bookingId}
    @GetMapping("/payments/booking/{bookingId}")
    public Payment getByBooking(@PathVariable("bookingId") ObjectId bookingId) {
        return paymentService.findByBookingId(bookingId);
    }

    // POST /api/payments
    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public Payment create(@RequestBody Payment payment) {
        return paymentService.create(payment);
    }

    // PUT /api/payments/{id}/status?status=PAID
    // or PUT /api/payments/{id}/status with JSON body {"status": "PAID"}
    @PutMapping("/payments/{id}/status")
    public Payment updateStatus(@PathVariable("id") ObjectId id,
                                @RequestParam(name = "status", required = false) PaymentStatus status,
                                @RequestBody(required = false) Map<String, String> body) {
        if (status == null) {
            status = statusFromBody(body);
        }
        return paymentService.updateStatus(id, status);
    }

    // DELETE /api/payments/{id}
    @DeleteMapping("/payments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") ObjectId id) {
        paymentService.delete(id);
    }

    private PaymentStatus statusFromBody(Map<String, String> body) {
        if (body == null || body.get("status") == null) {
            return null; // the service answers 400 "status is required"
        }
        try {
            return PaymentStatus.valueOf(body.get("status"));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown payment status: " + body.get("status"));
        }
    }
}
