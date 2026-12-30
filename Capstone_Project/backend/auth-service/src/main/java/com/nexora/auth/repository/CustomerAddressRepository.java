package com.nexora.auth.repository;

import com.nexora.auth.entity.CustomerAddress;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, String> {
    List<CustomerAddress> findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(String userId);
    Optional<CustomerAddress> findByIdAndUserId(String id, String userId);
    long countByUserId(String userId);
}
