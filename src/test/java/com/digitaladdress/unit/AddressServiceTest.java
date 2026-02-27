package com.digitaladdress.unit;

import com.digitaladdress.common.exception.InvalidCoordinatesException;
import com.digitaladdress.domain.address.dto.CreateAddressRequest;
import com.digitaladdress.domain.address.entity.Address;
import com.digitaladdress.domain.address.repository.AddressRepository;
import com.digitaladdress.domain.address.service.AddressCodeGenerator;
import com.digitaladdress.domain.address.service.AddressService;
import com.digitaladdress.common.audit.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddressServiceTest {

    @Mock AddressRepository       addressRepository;
    @Mock AddressCodeGenerator    codeGenerator;
    @Mock AuditService            auditService;

    @InjectMocks AddressService addressService;

    private UUID tenantId;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should throw InvalidCoordinatesException for out-of-bounds coordinates")
    void shouldRejectOutOfBoundsCoordinates() {
        CreateAddressRequest req = new CreateAddressRequest();
        req.setLatitude(new BigDecimal("91.0")); // Invalid
        req.setLongitude(new BigDecimal("36.8"));
        req.setCounty("Nairobi");
        req.setSubCounty("Kasarani");

        assertThrows(InvalidCoordinatesException.class,
            () -> addressService.createAddress(req, tenantId));
    }

    @Test
    @DisplayName("Should successfully create address with valid inputs")
    void shouldCreateAddressSuccessfully() {
        CreateAddressRequest req = new CreateAddressRequest();
        req.setLatitude(new BigDecimal("-1.2458"));
        req.setLongitude(new BigDecimal("36.8879"));
        req.setCounty("Nairobi");
        req.setSubCounty("Kasarani");
        req.setLandmark("Near Total Station");

        when(codeGenerator.generate("Nairobi", "Kasarani")).thenReturn("NRB-KAS-04F3A");
        when(addressRepository.countNearby(any(), anyDouble(), anyDouble(), anyDouble()))
            .thenReturn(0L);
        when(addressRepository.save(any(Address.class))).thenAnswer(i -> {
            Address a = i.getArgument(0);
            // Simulate DB persisted entity
            return a;
        });
        doNothing().when(auditService).log(any(), any(), any(), any(), any());

        assertDoesNotThrow(() -> addressService.createAddress(req, tenantId));
        verify(addressRepository, times(1)).save(any(Address.class));
    }
}
