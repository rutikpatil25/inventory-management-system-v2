package com.example.orderapp.service;

import com.example.orderapp.dto.AddressRequest;
import com.example.orderapp.dto.AddressResponse;
import com.example.orderapp.entity.Address;
import com.example.orderapp.entity.User;
import com.example.orderapp.exception.ResourceNotFoundException;
import com.example.orderapp.mapper.DtoMapper;
import com.example.orderapp.repository.AddressRepository;
import com.example.orderapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public AddressResponse add(String email, AddressRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Address address = new Address();
        address.setUser(user);
        address.setFullName(request.fullName());
        address.setPhone(request.phone());
        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setCity(request.city());
        address.setState(request.state());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country());
        return DtoMapper.toAddressResponse(addressRepository.save(address));
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> list(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return addressRepository.findByUserId(user.getId()).stream().map(DtoMapper::toAddressResponse).toList();
    }
}
