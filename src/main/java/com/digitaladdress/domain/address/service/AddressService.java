package com.digitaladdress.domain.address.service;

import com.digitaladdress.common.audit.AuditService;
import com.digitaladdress.common.exception.AddressNotFoundException;
import com.digitaladdress.common.exception.DuplicateAddressException;
import com.digitaladdress.common.exception.InvalidCoordinatesException;
import com.digitaladdress.domain.address.dto.AddressResponse;
import com.digitaladdress.domain.address.dto.CreateAddressRequest;
import com.digitaladdress.domain.address.entity.Address;
import com.digitaladdress.domain.address.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository    addressRepository;
    private final AddressCodeGenerator codeGenerator;
    private final AuditService         auditService;

    private final GeometryFactory geometryFactory =
        new GeometryFactory(new PrecisionModel(), 4326);

    @Value("${app.address.duplicate-check-radius-meters:5.0}")
    private double duplicateRadiusMeters;

    @Value("${app.address.east-africa-bounds.min-lat:-11.7}")
    private double minLat;
    @Value("${app.address.east-africa-bounds.max-lat:23.5}")
    private double maxLat;
    @Value("${app.address.east-africa-bounds.min-lng:21.8}")
    private double minLng;
    @Value("${app.address.east-africa-bounds.max-lng:51.4}")
    private double maxLng;

    @Transactional
    public AddressResponse createAddress(CreateAddressRequest req, UUID tenantId) {
        validateCoordinates(req.getLatitude(), req.getLongitude());
        checkForDuplicate(req.getLatitude(), req.getLongitude(), tenantId);

        String addressCode = codeGenerator.generate(req.getCounty(), req.getSubCounty());

        // PostGIS expects (longitude, latitude) order
        Point location = geometryFactory.createPoint(
            new Coordinate(req.getLongitude().doubleValue(), req.getLatitude().doubleValue())
        );
        location.setSRID(4326);

        Address address = Address.builder()
            .tenantId(tenantId)
            .addressCode(addressCode)
            .location(location)
            .latitude(req.getLatitude())
            .longitude(req.getLongitude())
            .county(req.getCounty())
            .subCounty(req.getSubCounty())
            .ward(req.getWard())
            .estateArea(req.getEstateArea())
            .landmark(req.getLandmark())
            .buildingName(req.getBuildingName())
            .floorNumber(req.getFloorNumber())
            .houseNumber(req.getHouseNumber())
            .streetName(req.getStreetName())
            .description(req.getDescription())
            .gatePhotoUrl(req.getGatePhotoUrl())
            .source("API")
            .build();

        Address saved = addressRepository.save(address);
        auditService.log("ADDRESS", saved.getId(), "CREATE", null,
            Map.of("addressCode", addressCode, "tenantId", tenantId.toString()));

        log.info("Address created: {} for tenant: {}", addressCode, tenantId);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "addresses", key = "#addressCode")
    public AddressResponse getByCode(String addressCode) {
        Address address = addressRepository
            .findByAddressCodeAndDeletedAtIsNull(addressCode)
            .orElseThrow(() -> new AddressNotFoundException(addressCode));
        return toResponse(address);
    }

    @Transactional(readOnly = true)
    public AddressResponse getNearestAddress(double lat, double lng) {
        validateCoordinates(new BigDecimal(String.valueOf(lat)),
                            new BigDecimal(String.valueOf(lng)));
        return addressRepository.findNearestAddress(lat, lng)
            .map(this::toResponse)
            .orElseThrow(() -> new AddressNotFoundException(
                "No address found near coordinates (" + lat + ", " + lng + ")"));
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getNearbyAddresses(
            double lat, double lng, double radiusMeters, int limit) {
        validateCoordinates(new BigDecimal(String.valueOf(lat)),
                            new BigDecimal(String.valueOf(lng)));
        return addressRepository
            .findAddressesWithinRadius(lat, lng, radiusMeters, limit)
            .stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<AddressResponse> getAddressesByTenant(UUID tenantId, Pageable pageable) {
        return addressRepository.findByTenantId(tenantId, pageable)
            .map(this::toResponse);
    }

    @Transactional
    @CacheEvict(value = "addresses", key = "#addressCode")
    public AddressResponse updateVerificationStatus(String addressCode, boolean verified) {
        Address address = addressRepository
            .findByAddressCodeAndDeletedAtIsNull(addressCode)
            .orElseThrow(() -> new AddressNotFoundException(addressCode));
        address.setVerified(verified);
        Address saved = addressRepository.save(address);
        auditService.log("ADDRESS", saved.getId(), "VERIFY",
            Map.of("verified", !verified),
            Map.of("verified", verified));
        return toResponse(saved);
    }

    @Transactional
    @CacheEvict(value = "addresses", key = "#addressCode")
    public void softDeleteAddress(String addressCode, UUID tenantId) {
        Address address = addressRepository
            .findByAddressCodeAndDeletedAtIsNull(addressCode)
            .orElseThrow(() -> new AddressNotFoundException(addressCode));
        address.setDeletedAt(java.time.OffsetDateTime.now());
        addressRepository.save(address);
        log.info("Address soft-deleted: {} by tenant: {}", addressCode, tenantId);
    }

    // -------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------

    private void validateCoordinates(BigDecimal lat, BigDecimal lng) {
        if (lat.compareTo(BigDecimal.valueOf(minLat)) < 0 ||
            lat.compareTo(BigDecimal.valueOf(maxLat)) > 0 ||
            lng.compareTo(BigDecimal.valueOf(minLng)) < 0 ||
            lng.compareTo(BigDecimal.valueOf(maxLng)) > 0) {
            throw new InvalidCoordinatesException(
                "Coordinates must be within East Africa region (lat " + minLat + " to " + maxLat +
                ", lng " + minLng + " to " + maxLng + ")");
        }
    }

    private void checkForDuplicate(BigDecimal lat, BigDecimal lng, UUID tenantId) {
        long count = addressRepository.countNearby(
            tenantId, lat.doubleValue(), lng.doubleValue(), duplicateRadiusMeters);
        if (count > 0) {
            throw new DuplicateAddressException(
                "An address already exists within " + (int) duplicateRadiusMeters +
                " metres of these coordinates for your account.");
        }
    }

    public AddressResponse toResponsePublic(Address a) { return toResponse(a); }

    private AddressResponse toResponse(Address a) {
        return AddressResponse.builder()
            .id(a.getId())
            .tenantId(a.getTenantId())
            .addressCode(a.getAddressCode())
            .latitude(a.getLatitude())
            .longitude(a.getLongitude())
            .country(a.getCountry())
            .county(a.getCounty())
            .subCounty(a.getSubCounty())
            .ward(a.getWard())
            .estateArea(a.getEstateArea())
            .landmark(a.getLandmark())
            .buildingName(a.getBuildingName())
            .floorNumber(a.getFloorNumber())
            .houseNumber(a.getHouseNumber())
            .streetName(a.getStreetName())
            .description(a.getDescription())
            .gatePhotoUrl(a.getGatePhotoUrl())
            .plusCode(a.getPlusCode())
            .status(a.getStatus() != null ? a.getStatus().name() : null)
            .verified(a.isVerified())
            .verificationCount(a.getVerificationCount())
            .failedDeliveryCount(a.getFailedDeliveryCount())
            .deliverySuccessRate(a.getDeliverySuccessRate())
            .createdAt(a.getCreatedAt())
            .updatedAt(a.getUpdatedAt())
            .shareableLink("https://addr.ke/" + a.getAddressCode())
            .googleMapsUrl("https://maps.google.com/?q=" + a.getLatitude() + "," + a.getLongitude())
            .qrCodeUrl("https://api.digitaladdress.ke/v1/addresses/" + a.getAddressCode() + "/qr")
            .build();
    }
}
