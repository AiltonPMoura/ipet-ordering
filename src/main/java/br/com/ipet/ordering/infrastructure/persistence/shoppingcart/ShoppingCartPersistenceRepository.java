package br.com.ipet.ordering.infrastructure.persistence.shoppingcart;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShoppingCartPersistenceRepository extends JpaRepository<ShoppingCartPersistenceEntity, UUID> {
    boolean existsByCustomer_Id(UUID customerId);
}
