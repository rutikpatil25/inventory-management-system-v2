package com.example.orderapp.controller;

import com.example.orderapp.dto.AddressRequest;
import com.example.orderapp.dto.AddressResponse;
import com.example.orderapp.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    public ResponseEntity<AddressResponse> add(Principal principal, @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(addressService.add(principal.getName(), request));
    }

    @GetMapping
    public List<AddressResponse> list(Principal principal) {
        return addressService.list(principal.getName());
    }
}
