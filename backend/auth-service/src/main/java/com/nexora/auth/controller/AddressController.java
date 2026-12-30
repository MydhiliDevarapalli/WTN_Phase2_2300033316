package com.nexora.auth.controller;

import com.nexora.auth.dto.AddressRequest;
import com.nexora.auth.dto.AddressResponse;
import com.nexora.auth.service.AddressService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/addresses")
public class AddressController {
    private final AddressService service;
    public AddressController(AddressService service) { this.service = service; }
    @GetMapping
    public List<AddressResponse> list(@AuthenticationPrincipal Jwt principal) { return service.list(userId(principal)); }
    @GetMapping("/{id}")
    public AddressResponse get(@PathVariable String id, @AuthenticationPrincipal Jwt principal) { return service.get(userId(principal), id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse create(@Valid @RequestBody AddressRequest request, @AuthenticationPrincipal Jwt principal) {
        return service.create(userId(principal), request);
    }
    @PutMapping("/{id}")
    public AddressResponse update(@PathVariable String id, @Valid @RequestBody AddressRequest request,
                                  @AuthenticationPrincipal Jwt principal) { return service.update(userId(principal), id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id, @AuthenticationPrincipal Jwt principal) { service.delete(userId(principal), id); }
    private String userId(Jwt principal) { return principal.getClaimAsString("userId"); }
}
