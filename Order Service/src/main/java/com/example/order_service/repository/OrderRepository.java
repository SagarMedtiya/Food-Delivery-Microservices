package com.example.order_service.repository;

import com.example.order_service.entity.Order;
import com.example.order_service.entity.Order.*;

import com.example.order_service.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {
    Page<Order> findByUserId(String userId, Pageable pageable);
    List<Order> findByRestaurantIdAndStatus(String restaurantId, OrderStatus status);

    @Query("SELECT o FROM Order o WHERE o.status = :status AND o.createdAt < :time")
    List<Order> findPendingOrdersOlderThan(@Param("status") OrderStatus status,
                                           @Param("time") Instant time);

    @Modifying
    @Query("UPDATE Order o SET o.status = :status, o.deliveryPartnerId = :partnerId " +
            "WHERE o.id = :orderId")
    int assignDeliveryPartner(@Param("orderId") String orderId,
                              @Param("status") OrderStatus status,
                              @Param("partnerId" ) String partnerId);
    long countByRestaurantIdAndStatusAndCreatedAtBetween(String restaurantId,
                                                         OrderStatus status,
                                                         Instant start,
                                                         Instant end);
}
