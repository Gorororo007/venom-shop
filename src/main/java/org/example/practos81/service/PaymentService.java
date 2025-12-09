package org.example.practos81.service;

import org.example.practos81.exception.BadRequestException;
import org.example.practos81.exception.ResourceNotFoundException;
import org.example.practos81.model.Order;
import org.example.practos81.model.Payment;
import org.example.practos81.repository.OrderRepository;
import org.example.practos81.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Autowired
    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Платеж с ID " + id + " не найден"));
    }

    public List<Payment> getPaymentsByOrder(Long orderId) {
        return paymentRepository.findByOrder_OrderId(orderId);
    }

    public Payment createPayment(Long orderId, Payment payment) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден"));

        // Проверяем, что сумма платежа не превышает остаток по заказу
        BigDecimal paidAmount = paymentRepository.findByOrder_OrderId(orderId).stream()
            .filter(p -> "COMPLETED".equals(p.getStatus()))
            .map(Payment::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal remainingAmount = order.getTotalAmount().subtract(paidAmount);
        if (payment.getAmount().compareTo(remainingAmount) > 0) {
            throw new BadRequestException("Сумма платежа превышает остаток по заказу");
        }

        payment.setOrder(order);
        return paymentRepository.save(payment);
    }

    public Payment updatePaymentStatus(Long id, String status) {
        Payment payment = getPaymentById(id);
        payment.setStatus(status);
        return paymentRepository.save(payment);
    }

    public void deletePayment(Long id) {
        Payment payment = getPaymentById(id);
        paymentRepository.delete(payment);
    }
}

