package com.nexora.inventory.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.nexora.inventory.dto.ReservationLineRequest;
import com.nexora.inventory.dto.ReservationRequest;
import com.nexora.inventory.entity.InventoryStock;
import com.nexora.inventory.repository.InventoryStockRepository;
import com.nexora.inventory.repository.ReservationLineRepository;
import com.nexora.inventory.repository.ReservationRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InventoryServiceTest {
    private InventoryStockRepository stock;
    private ReservationRepository reservations;
    private ReservationLineRepository lines;
    private InventoryService service;

    @BeforeEach
    void setUp() {
        stock = mock(InventoryStockRepository.class);
        reservations = mock(ReservationRepository.class);
        lines = mock(ReservationLineRepository.class);
        service = new InventoryService(stock, reservations, lines, 900);
    }

    @Test
    void insufficientStockDoesNotCreateReservationOrChangeInventory() {
        String id = "b8ac1c5f-5c7f-4a1c-9e40-1fc7a7cfb751";
        when(reservations.lockById(id)).thenReturn(Optional.empty());
        when(stock.lockAllByProductIds(List.of(3L))).thenReturn(List.of(new InventoryStock(3L, 1)));
        ReservationRequest request = new ReservationRequest(id, List.of(new ReservationLineRequest(3L, 2)));

        assertThrows(InsufficientInventoryException.class, () -> service.reserve("user-1", request));

        verify(stock).lockAllByProductIds(List.of(3L));
        verifyNoInteractions(lines);
    }
}
