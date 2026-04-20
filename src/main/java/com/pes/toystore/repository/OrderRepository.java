package com.pes.toystore.repository;

import com.pes.toystore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserEmailOrderByPlacedAtDesc(String email);
}
