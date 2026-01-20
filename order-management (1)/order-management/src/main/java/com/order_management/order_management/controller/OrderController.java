package com.order_management.order_management.controller;

import com.order_management.order_management.dto.CreateOrderRequest;
import com.order_management.order_management.dto.OrderItemRequest;
import com.order_management.order_management.dto.UpdateOrderItemRequest;
import com.order_management.order_management.dto.UpdateOrderRequest;
import com.order_management.order_management.entity.OrderHeader;
import com.order_management.order_management.entity.OrderItem;
import com.order_management.order_management.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<List<OrderHeader>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PostMapping
    public ResponseEntity<OrderHeader> createOrder(@RequestBody CreateOrderRequest request) {
        OrderHeader order = orderService.createOrder(request);
        if (order == null) return ResponseEntity.badRequest().build();
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }
    @GetMapping("/{orderId}/items")
    public ResponseEntity<List<OrderItem>> getOrderItems(@PathVariable Integer orderId) {
        return ResponseEntity.ok(orderService.getItems(orderId));
    }

    @GetMapping("/items/{orderItemSeqId}")
    public ResponseEntity<OrderItem> getItemById(@PathVariable Integer orderItemSeqId) {
        OrderItem item = orderService.getItemById(orderItemSeqId);
        if (item == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(item);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrderDetails(@PathVariable Integer orderId) {
        OrderHeader order = orderService.getOrder(orderId);
        if (order == null) return ResponseEntity.notFound().build();

        List<OrderItem> items = orderService.getItems(orderId);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("order", order);
        res.put("items", items);

        return ResponseEntity.ok(res);
    }

    @PutMapping("/{orderId}/items/{orderItemSeqId}")
    public ResponseEntity<OrderItem> updateOrderItem(@PathVariable Integer orderId,
                                                     @PathVariable Integer orderItemSeqId,
                                                     @RequestBody UpdateOrderItemRequest request) {
        OrderItem item = orderService.updateItem(orderItemSeqId, request);
        if (item == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(item);
    }
    @PutMapping("/{orderId}/items/{orderItemSeqId}/status")
    public ResponseEntity<OrderItem> updateItemStatus(@PathVariable Integer orderId,
                                                      @PathVariable Integer orderItemSeqId,
                                                      @RequestBody Map<String, String> body) {
        UpdateOrderItemRequest req = new UpdateOrderItemRequest();
        req.setStatus(body.get("status"));

        OrderItem item = orderService.updateItem(orderItemSeqId, req);
        if (item == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(item);
    }


    @PostMapping("/{orderId}/items")
    public ResponseEntity<OrderItem> addOrderItem(@PathVariable Integer orderId,
                                                  @RequestBody OrderItemRequest request) {
        OrderItem item = orderService.addItem(orderId, request);
        if (item == null) return ResponseEntity.badRequest().build();
        return new ResponseEntity<>(item, HttpStatus.CREATED);
    }

    @DeleteMapping("/{orderId}/items/{orderItemSeqId}")
    public ResponseEntity<String> deleteOrderItem(@PathVariable Integer orderId,
                                                  @PathVariable Integer orderItemSeqId) {
        orderService.deleteItem(orderItemSeqId);
        return ResponseEntity.ok("Order item deleted");
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<String> deleteOrder(@PathVariable Integer orderId) {
        orderService.deleteOrder(orderId);
        return ResponseEntity.ok("Order deleted");
    }
}

