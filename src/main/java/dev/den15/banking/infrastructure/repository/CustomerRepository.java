package dev.den15.banking.infrastructure.repository;

import dev.den15.banking.domain.customer.entity.Customer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<Customer> findWithUserById(Long id);

    boolean existsByPhone(String phone);

    Optional<Customer> findByUser_Id(Long userId);
}