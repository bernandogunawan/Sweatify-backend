
package Sweatify.backend.service;

import java.time.Instant;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import Sweatify.backend.model.Booking;
import Sweatify.backend.model.Payment;
import Sweatify.backend.model.enums.BookingStatus;
import Sweatify.backend.model.enums.PaymentMethod;
import Sweatify.backend.model.enums.PaymentStatus;
import Sweatify.backend.repository.BookingRepository;
import Sweatify.backend.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    public List<PaymentMethod> findPaymentMethods() {
        return List.of(PaymentMethod.values());
    }

    public Payment findById(ObjectId id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found: " + id
                ));
    }

    public Payment findByBookingId(ObjectId bookingId) {
        return paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No payment found for booking: " + bookingId
                ));
    }

    // Create and immediately complete a simulated payment.
    public Payment create(Payment payment) {

        if (payment.getBookingId() == null || payment.getMethod() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "bookingId and method are required"
            );
        }

        Booking booking = bookingRepository.findById(payment.getBookingId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found: " + payment.getBookingId()
                ));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot pay for a cancelled booking"
            );
        }

        if (paymentRepository.existsByBookingId(payment.getBookingId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This booking already has a payment"
            );
        }

        // The payment amount comes from the booking.
        payment.setAmount(booking.getTotalPrice());

        // SIMULATED PAYMENT: automatically mark as successful.
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(Instant.now());

        payment.setId(null);
        payment.setCreatedAt(null);
        payment.setUpdatedAt(null);

        Payment savedPayment;

        try {
            savedPayment = paymentRepository.save(payment);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This booking already has a payment"
            );
        }

        // Confirm the booking after successful simulated payment.
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        return savedPayment;
    }

    public Payment updateStatus(ObjectId id, PaymentStatus newStatus) {

        if (newStatus == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "status is required"
            );
        }

        Payment payment = findById(id);

        payment.setStatus(newStatus);

        if (newStatus == PaymentStatus.PAID && payment.getPaidAt() == null) {
            payment.setPaidAt(Instant.now());
        }

        Payment savedPayment = paymentRepository.save(payment);

        // Keep booking status consistent when payment is marked as PAID.
        if (newStatus == PaymentStatus.PAID) {
            Booking booking = bookingRepository.findById(payment.getBookingId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Booking not found"
                    ));

            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
        }

        return savedPayment;
    }

    public void delete(ObjectId id) {
        Payment existing = findById(id);
        paymentRepository.delete(existing);
    }
}
