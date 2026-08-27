package com.skilldev.storefront.repo;

import com.skilldev.storefront.domain.OrderEntity;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Orders, keyed by the server-generated id that appears in the Location header.
 */
public interface OrderRepository extends JpaRepository<OrderEntity, String> {
}
