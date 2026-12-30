package com.nexora.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nexora.auth.dto.AddressRequest;
import com.nexora.auth.entity.CustomerAddress;
import com.nexora.auth.repository.CustomerAddressRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AddressServiceTest {
    @Mock CustomerAddressRepository addresses;
    @InjectMocks AddressService service;

    @Test
    void firstAddressBecomesDefault() {
        when(addresses.countByUserId("customer-1")).thenReturn(0L);
        when(addresses.saveAndFlush(any(CustomerAddress.class))).thenAnswer(call -> call.getArgument(0));

        var result = service.create("customer-1", request(false));

        assertTrue(result.defaultAddress());
        assertEquals("Home", result.label());
        verify(addresses).flush();
    }

    @Test
    void customerCannotUpdateAnotherCustomersAddress() {
        when(addresses.findByIdAndUserId("address-1", "customer-1")).thenReturn(Optional.empty());

        assertThrows(AddressNotFoundException.class, () -> service.update("customer-1", "address-1", request(true)));
        verify(addresses, never()).saveAndFlush(any(CustomerAddress.class));
    }

    private AddressRequest request(boolean isDefault) {
        return new AddressRequest("Home", "Nexora Customer", "+1 555 0100", "12 Example Street", null,
                "Sample City", "CA", "90210", "US", isDefault);
    }
}
