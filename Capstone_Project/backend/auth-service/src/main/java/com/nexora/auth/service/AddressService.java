package com.nexora.auth.service;

import com.nexora.auth.dto.AddressRequest;
import com.nexora.auth.dto.AddressResponse;
import com.nexora.auth.entity.CustomerAddress;
import com.nexora.auth.repository.CustomerAddressRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressService {
    private final CustomerAddressRepository addresses;
    public AddressService(CustomerAddressRepository addresses) { this.addresses = addresses; }
    @Transactional(readOnly = true)
    public List<AddressResponse> list(String userId) {
        return addresses.findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId).stream().map(AddressResponse::from).toList();
    }
    @Transactional(readOnly = true)
    public AddressResponse get(String userId, String id) {
        return AddressResponse.from(addresses.findByIdAndUserId(id, userId).orElseThrow(() -> new AddressNotFoundException(id)));
    }
    @Transactional
    public AddressResponse create(String userId, AddressRequest request) {
        boolean makeDefault = request.defaultAddress() || addresses.countByUserId(userId) == 0;
        if (makeDefault) { clearDefault(userId); addresses.flush(); }
        CustomerAddress address = new CustomerAddress(null, userId, request.label(), request.recipientName(), request.phone(),
                request.line1(), request.line2(), request.city(), request.region(), request.postalCode(), request.country(), makeDefault);
        return AddressResponse.from(addresses.saveAndFlush(address));
    }
    @Transactional
    public AddressResponse update(String userId, String id, AddressRequest request) {
        CustomerAddress address = addresses.findByIdAndUserId(id, userId).orElseThrow(() -> new AddressNotFoundException(id));
        boolean makeDefault = request.defaultAddress() || address.isDefaultAddress();
        if (makeDefault) { clearDefault(userId); addresses.flush(); }
        address.update(request.label(), request.recipientName(), request.phone(), request.line1(), request.line2(),
                request.city(), request.region(), request.postalCode(), request.country(), makeDefault);
        return AddressResponse.from(addresses.saveAndFlush(address));
    }
    @Transactional
    public void delete(String userId, String id) {
        CustomerAddress address = addresses.findByIdAndUserId(id, userId).orElseThrow(() -> new AddressNotFoundException(id));
        boolean wasDefault = address.isDefaultAddress();
        addresses.delete(address);
        if (wasDefault) addresses.findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId).stream().findFirst()
                .ifPresent(next -> { next.setDefaultAddress(true); addresses.save(next); });
    }
    private void clearDefault(String userId) {
        addresses.findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId).stream()
                .filter(CustomerAddress::isDefaultAddress).forEach(address -> address.setDefaultAddress(false));
    }
}
