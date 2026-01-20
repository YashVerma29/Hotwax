package com.order_management.order_management.service;

import com.order_management.order_management.dto.CreateOrderRequest;
import com.order_management.order_management.dto.OrderItemRequest;
import com.order_management.order_management.dto.UpdateOrderItemRequest;
import com.order_management.order_management.dto.UpdateOrderRequest;
import com.order_management.order_management.entity.*;
import com.order_management.order_management.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class OrderService {
    private final OrderHeaderRepository orderHeaderRepository;

    public OrderService(OrderHeaderRepository orderHeaderRepository, OrderItemRepository orderItemRepository, CustomerRepository customerRepository, ContactMechRepository contactMechRepository, ProductRepository productRepository) {
        this.orderHeaderRepository = orderHeaderRepository;
        this.orderItemRepository = orderItemRepository;
        this.customerRepository = customerRepository;
        this.contactMechRepository = contactMechRepository;
        this.productRepository = productRepository;
    }

    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;
    private final ContactMechRepository contactMechRepository;
    private final ProductRepository productRepository;

    public OrderHeader createOrder(CreateOrderRequest r) {
        Customer c = customerRepository.findById(r.getCustomerId()).orElse(null);
        ContactMech s = contactMechRepository.findById(r.getShippingContactMechId()).orElse(null);
        ContactMech b = contactMechRepository.findById(r.getBillingContactMechId()).orElse(null);
        if (c == null || s == null || b == null) return null;

        OrderHeader order = new OrderHeader();
        order.setOrderDate(r.getOrderDate());
        order.setCustomer(c);
        order.setShippingContactMech(s);
        order.setBillingContactMech(b);

        OrderHeader o = orderHeaderRepository.save(order);

        if (r.getOrderItems() != null)
            r.getOrderItems().forEach(i -> {
                Product p = productRepository.findById(i.getProductId()).orElse(null);
                if (p != null) {
                    OrderItem item = new OrderItem();
                    item.setOrder(o);
                    item.setProduct(p);
                    item.setQuantity(i.getQuantity());
                    item.setStatus(i.getStatus());
                    orderItemRepository.save(item);
                }

            });

        return o;
    }
    public List<OrderHeader> getAllOrders() {
        return orderHeaderRepository.findAll();
    }

    public OrderItem getItemById(Integer orderItemSeqId) {
        return orderItemRepository.findById(orderItemSeqId).orElse(null);
    }


    public OrderHeader getOrder(Integer id) {
        return orderHeaderRepository.findById(id).orElse(null);
    }

    public List<OrderItem> getItems(Integer orderId) {
        return orderItemRepository.findByOrderOrderId(orderId);
    }

    public OrderHeader updateOrder(Integer id, UpdateOrderRequest r) {
        OrderHeader o = orderHeaderRepository.findById(id).orElse(null);
        if (o == null) return null;

        if (r.getShippingContactMechId() != null)
            o.setShippingContactMech(contactMechRepository.findById(r.getShippingContactMechId()).orElse(o.getShippingContactMech()));

        if (r.getBillingContactMechId() != null)
            o.setBillingContactMech(contactMechRepository.findById(r.getBillingContactMechId()).orElse(o.getBillingContactMech()));

        return orderHeaderRepository.save(o);
    }

    public void deleteOrder(Integer id) {
        orderItemRepository.deleteAll(orderItemRepository.findByOrderOrderId(id));
        orderHeaderRepository.deleteById(id);
    }

    public OrderItem addItem(Integer orderId, OrderItemRequest r) {
        OrderHeader o = orderHeaderRepository.findById(orderId).orElse(null);
        Product p = productRepository.findById(r.getProductId()).orElse(null);
        if (o == null || p == null) return null;

        OrderItem item = new OrderItem();
        item.setOrder(o);
        item.setProduct(p);
        item.setQuantity(r.getQuantity());
        item.setStatus(r.getStatus());
        return orderItemRepository.save(item);

    }

    public OrderItem updateItem(Integer itemId, UpdateOrderItemRequest r) {
        OrderItem i = orderItemRepository.findById(itemId).orElse(null);
        if (i == null) return null;

        if (r.getQuantity() != null) i.setQuantity(r.getQuantity());
        if (r.getStatus() != null) i.setStatus(r.getStatus());

        return orderItemRepository.save(i);
    }

    public void deleteItem(Integer itemId) {
        orderItemRepository.deleteById(itemId);
    }
}
