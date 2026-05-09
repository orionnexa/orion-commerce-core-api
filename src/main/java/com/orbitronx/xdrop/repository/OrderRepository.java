package com.orbitronx.xdrop.repository;

import com.orbitronx.xdrop.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT o FROM Order o JOIN o.items i WHERE i.productId IN " +
           "(SELECT p.id FROM Product p WHERE p.sellerId = :sellerId) " +
           "ORDER BY o.createdAt DESC")
    List<Order> findOrdersBySellerId(@Param("sellerId") Long sellerId);

    @Query("SELECT COUNT(o) FROM Order o JOIN o.items i WHERE i.productId IN " +
           "(SELECT p.id FROM Product p WHERE p.sellerId = :sellerId)")
    long countOrdersBySellerId(@Param("sellerId") Long sellerId);

    @Query("SELECT COALESCE(SUM(i.price * i.quantity), 0) FROM OrderItem i WHERE i.productId IN " +
           "(SELECT p.id FROM Product p WHERE p.sellerId = :sellerId)")
    Double sumRevenueBySellerId(@Param("sellerId") Long sellerId);
}
