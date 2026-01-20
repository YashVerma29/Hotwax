package com.order_management.order_management.repository;

import com.order_management.order_management.entity.OrderHeader;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderHeaderRepository extends JpaRepository<OrderHeader,Integer> {
}
