package com.digitaladdress.domain.delivery.service;

import com.digitaladdress.common.audit.AuditService;
import com.digitaladdress.common.exception.AddressNotFoundException;
import com.digitaladdress.domain.address.dto.AddressResponse;
import com.digitaladdress.domain.address.entity.Address;
import com.digitaladdress.domain.address.repository.AddressRepository;
import com.digitaladdress.domain.address.service.AddressService;
import com.digitaladdress.domain.delivery.dto.RecordDeliveryRequest;
import com.digitaladdress.domain.delivery.entity.DeliveryEvent;
import com.digitaladdress.domain.delivery.repository.DeliveryEventRepository;
import com.digitaladdress.domain.delivery.repository.DeliveryStats;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class DeliveryService {

    private static final int AUTO_VERIFY_THRESHOLD = 3;

    private final AddressRepository       addressRepository;
    private final DeliveryEventRepository deliveryEventRepository;
    private final AuditService            auditService;
    private final AddressService          addressService;

    @CacheEvict(value = "addresses", key = "#addressCode")
    public AddressResponse recordDelivery(String addressCode,
                                          RecordDeliveryRequest req,
                                          UUID tenantId) {
        Address address = addressRepository
            .findByAddressCodeAndDeletedAtIsNull(addressCode)
            .orElseThrow(() -> new AddressNotFoundException(addressCode));

        DeliveryEvent event = DeliveryEvent.builder()
            .addressId(address.getId())
            .tenantId(tenantId)
            .deliveryReference(req.getDeliveryReference())
            .outcome(req.getOutcome())
            .failureReason(req.getFailureReason())
            .courierAgentId(req.getCourierAgentId())
            .notes(req.getNotes())
            .deliveredAt(req.getDeliveredAt() != null ? req.getDeliveredAt()
                : java.time.OffsetDateTime.now())
            .build();

        deliveryEventRepository.save(event);

        // Recalculate aggregate stats
        DeliveryStats stats = deliveryEventRepository.calculateStats(address.getId());
        if (stats != null) {
            address.setVerificationCount(
                stats.getSuccessCount() != null ? stats.getSuccessCount().intValue() : 0);
            address.setFailedDeliveryCount(
                stats.getFailureCount() != null ? stats.getFailureCount().intValue() : 0);
            address.setDeliverySuccessRate(stats.getSuccessRate());
        }

        // Auto-verify after threshold of successful deliveries
        boolean wasVerified = address.isVerified();
        if (!wasVerified && address.getVerificationCount() >= AUTO_VERIFY_THRESHOLD) {
            address.setVerified(true);
            log.info("Address auto-verified after {} successful deliveries: {}",
                AUTO_VERIFY_THRESHOLD, addressCode);
            auditService.log("ADDRESS", address.getId(), "AUTO_VERIFY",
                Map.of("verified", "false"),
                Map.of("verified", "true", "trigger", "delivery_threshold"));
        }

        addressRepository.save(address);
        return addressService.getByCode(addressCode);
    }
}
