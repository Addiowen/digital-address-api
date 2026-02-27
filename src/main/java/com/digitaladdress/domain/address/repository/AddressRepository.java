package com.digitaladdress.domain.address.repository;

import com.digitaladdress.domain.address.entity.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AddressRepository extends JpaRepository<Address, UUID> {

    Optional<Address> findByAddressCodeAndDeletedAtIsNull(String addressCode);

    boolean existsByAddressCode(String addressCode);

    @Query("SELECT a FROM Address a WHERE a.tenantId = :tenantId " +
           "AND a.deletedAt IS NULL ORDER BY a.createdAt DESC")
    Page<Address> findByTenantId(@Param("tenantId") UUID tenantId, Pageable pageable);

    /**
     * Nearest address query using PostGIS ST_Distance (geography cast for metre-accurate results).
     * Uses CAST() instead of :: to avoid Hibernate named-parameter parser stripping one colon.
     */
    @Query(value = """
        SELECT a.* FROM addresses a
        WHERE a.deleted_at IS NULL
          AND a.status = 'ACTIVE'
        ORDER BY ST_Distance(
            CAST(a.location AS geography),
            CAST(ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326) AS geography)
        ) ASC
        LIMIT 1
        """, nativeQuery = true)
    Optional<Address> findNearestAddress(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude);

    /**
     * Radius search using PostGIS ST_DWithin — leverages the GIST spatial index.
     * Uses CAST() instead of :: to avoid Hibernate named-parameter parser stripping one colon.
     */
    @Query(value = """
        SELECT a.* FROM addresses a
        WHERE a.deleted_at IS NULL
          AND a.status = 'ACTIVE'
          AND ST_DWithin(
            CAST(a.location AS geography),
            CAST(ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326) AS geography),
            :radiusMeters
          )
        ORDER BY ST_Distance(
            CAST(a.location AS geography),
            CAST(ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326) AS geography)
        ) ASC
        LIMIT :limitCount
        """, nativeQuery = true)
    List<Address> findAddressesWithinRadius(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters,
            @Param("limitCount") int limitCount);

    /**
     * Near-duplicate detection within N metres (same tenant).
     * Uses CAST() instead of :: to avoid Hibernate named-parameter parser stripping one colon.
     */
    @Query(value = """
        SELECT COUNT(*) FROM addresses a
        WHERE a.deleted_at IS NULL
          AND a.tenant_id = :tenantId
          AND ST_DWithin(
            CAST(a.location AS geography),
            CAST(ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326) AS geography),
            :radiusMeters
          )
        """, nativeQuery = true)
    long countNearby(
            @Param("tenantId") UUID tenantId,
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters);

    /**
     * KMeans clustering for heatmap visualisation.
     */
    @Query(value = """
        SELECT
            ST_AsGeoJSON(ST_Centroid(ST_Collect(location))) AS centroid,
            COUNT(*) AS address_count,
            AVG(delivery_success_rate) AS avg_success_rate
        FROM (
            SELECT location, delivery_success_rate,
                ST_ClusterKMeans(location, :clusters) OVER () AS cluster_id
            FROM addresses
            WHERE deleted_at IS NULL AND status = 'ACTIVE'
              AND county = :county
        ) clustered
        GROUP BY cluster_id
        """, nativeQuery = true)
    List<Object[]> getHeatmapClusters(
            @Param("county") String county,
            @Param("clusters") int clusters);

    @Query("SELECT COUNT(a) FROM Address a WHERE a.tenantId = :tenantId AND a.deletedAt IS NULL")
    long countByTenantId(@Param("tenantId") UUID tenantId);

    @Query("SELECT COUNT(a) FROM Address a WHERE a.tenantId = :tenantId " +
           "AND a.verified = true AND a.deletedAt IS NULL")
    long countVerifiedByTenantId(@Param("tenantId") UUID tenantId);
    /** Admin — all addresses, no tenant filter (sort via Pageable) */
    @Query("SELECT a FROM Address a WHERE a.deletedAt IS NULL")
    Page<Address> findAllForAdmin(Pageable pageable);

    /** Admin — addresses for one specific tenant (sort via Pageable) */
    @Query("SELECT a FROM Address a WHERE a.deletedAt IS NULL AND a.tenantId = :tenantId")
    Page<Address> findAllForAdminByTenant(@Param("tenantId") UUID tenantId, Pageable pageable);
}