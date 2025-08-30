package by.baraznov.paymentservice.controller;

import by.baraznov.paymentservice.dto.PaymentGetDTO;
import by.baraznov.paymentservice.model.PaymentStatus;
import by.baraznov.paymentservice.service.PaymentService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/payments")
@AllArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    /*@PostMapping
    public ResponseEntity<PaymentGetDTO> createPayment(@RequestBody PaymentCreateDTO paymentCreateDTO) {
        return ResponseEntity.ok(paymentService.create(paymentCreateDTO));
    }*/

    @GetMapping(params = "userId")
    public ResponseEntity<List<PaymentGetDTO>> getPaymentsByUserId(@RequestParam Integer userId) {
        return ResponseEntity.ok(paymentService.getByUserId(userId));
    }

    @GetMapping(params = "orderId")
    public ResponseEntity<List<PaymentGetDTO>> getPaymentsByOrderId(@RequestParam Integer orderId) {
        return ResponseEntity.ok(paymentService.getByOrderId(orderId));
    }

    @GetMapping(params = "status")
    public ResponseEntity<List<PaymentGetDTO>> getPaymentsByStatus(@RequestParam PaymentStatus status) {
        return ResponseEntity.ok(paymentService.getByStatuses(status));
    }

    @GetMapping
    public ResponseEntity<Double> getTotalSumOfPaymentsForDatePeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @RequestHeader("Authorization") String authentication) {
        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atTime(LocalTime.MAX);
        return ResponseEntity.ok(paymentService.getTotalSumOfPaymentsForDatePeriod(startDateTime, endDateTime,authentication));
    }
}
