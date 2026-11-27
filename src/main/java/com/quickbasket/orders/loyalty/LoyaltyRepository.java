package com.quickbasket.orders.loyalty;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LoyaltyRepository extends JpaRepository<LoyaltyEntry, Long> {

    List<LoyaltyEntry> findByCustomerIdOrderByRecordedAtDescIdDesc(Long customerId);

    List<LoyaltyEntry> findByOrderNumber(String orderNumber);
}
