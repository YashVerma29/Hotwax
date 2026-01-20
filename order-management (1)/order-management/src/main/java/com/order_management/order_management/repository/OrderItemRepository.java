package com.order_management.order_management.repository;

import com.order_management.order_management.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem,Integer> {
    List<OrderItem> findByOrderOrderId(Integer orderId);
}
