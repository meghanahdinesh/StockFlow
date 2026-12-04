
package com.stockflow;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final CustomerOrderRepository customerOrderRepository;

    public OrderController(
            OrderService orderService,
            CustomerOrderRepository customerOrderRepository) {
        this.orderService = orderService;
        this.customerOrderRepository = customerOrderRepository;
    }

    @GetMapping
    public List<CustomerOrder> getAllOrders() {
        return customerOrderRepository.findAll();
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder createOrder(@RequestBody OrderRequest request) {
        return orderService.createOrder(
                request.getCustomerId(),
                request.getProductId(),
                request.getQuantity()
        );
    }
}
