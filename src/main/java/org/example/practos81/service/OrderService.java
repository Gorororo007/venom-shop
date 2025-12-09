package org.example.practos81.service;

import org.example.practos81.exception.BadRequestException;
import org.example.practos81.exception.ResourceNotFoundException;
import org.example.practos81.model.*;
import org.example.practos81.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final ProductRepository productRepository;
    private final OrderDetailRepository orderDetailRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository,
                       CustomerRepository customerRepository,
                       EmployeeRepository employeeRepository,
                       ProductRepository productRepository,
                       OrderDetailRepository orderDetailRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.productRepository = productRepository;
        this.orderDetailRepository = orderDetailRepository;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Заказ с ID " + id + " не найден"));
    }

    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomer_CustomerId(customerId);
    }

    public Order createOrder(Long customerId, List<OrderDetailRequest> orderDetails, Long employeeId) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Покупатель не найден"));

        Order order = new Order();
        order.setCustomer(customer);
        
        if (employeeId != null) {
            Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Сотрудник не найден"));
            order.setEmployee(employee);
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderDetailRequest detailRequest : orderDetails) {
            Product product = productRepository.findById(detailRequest.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Товар с ID " + detailRequest.getProductId() + " не найден"));

            if (product.getStockQuantity() < detailRequest.getQuantity()) {
                throw new BadRequestException("Недостаточно товара " + product.getName() + " на складе");
            }

            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrder(order);
            orderDetail.setProduct(product);
            orderDetail.setQuantity(detailRequest.getQuantity());
            orderDetail.setPrice(product.getPrice());

            BigDecimal detailTotal = product.getPrice().multiply(BigDecimal.valueOf(detailRequest.getQuantity()));
            totalAmount = totalAmount.add(detailTotal);

            order.getOrderDetails().add(orderDetail);

            // Уменьшаем количество товара на складе
            product.setStockQuantity(product.getStockQuantity() - detailRequest.getQuantity());
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);
        return orderRepository.save(order);
    }

    public Order updateOrderStatus(Long id, String status) {
        Order order = getOrderById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        // Возвращаем товары на склад
        for (OrderDetail detail : order.getOrderDetails()) {
            Product product = detail.getProduct();
            product.setStockQuantity(product.getStockQuantity() + detail.getQuantity());
            productRepository.save(product);
        }
        orderRepository.delete(order);
    }

    // Вспомогательный класс для создания заказа
    public static class OrderDetailRequest {
        private Long productId;
        private Integer quantity;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}

