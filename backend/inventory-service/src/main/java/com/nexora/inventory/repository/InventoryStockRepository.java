package com.nexora.inventory.repository;

import com.nexora.inventory.entity.InventoryStock;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryStockRepository extends JpaRepository<InventoryStock, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select stock from InventoryStock stock where stock.productId in :ids order by stock.productId")
    List<InventoryStock> lockAllByProductIds(@Param("ids") Collection<Long> ids);
}
