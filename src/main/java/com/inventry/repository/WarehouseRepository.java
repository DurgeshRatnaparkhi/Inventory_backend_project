package com.inventry.repository;

import com.inventry.model.Warehouse;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    boolean existsByCode(String code);

    //  Filter with pagination
    @Query("SELECT w FROM Warehouse w " +
            "WHERE (:city IS NULL OR LOWER(w.city) LIKE LOWER(CONCAT('%', :city, '%'))) " +
            "AND (:state IS NULL OR LOWER(w.state) LIKE LOWER(CONCAT('%', :state, '%'))) " +
            "AND (:location IS NULL OR LOWER(w.location) LIKE LOWER(CONCAT('%', :location, '%'))) ")
    Page<Warehouse> filter(
            @Param("city") String city,
            @Param("state") String state,
            @Param("location") String location,
            Pageable pageable
    );

    //  Get warehouses by manager with pagination
    Page<Warehouse> findByManagerId(Long managerId, Pageable pageable);
    List<Warehouse> findByManagerId(Long managerId);


    //  Manager assignment/unassignment
    @Modifying
    @Transactional
    @Query("UPDATE Warehouse w SET w.manager = NULL WHERE w.manager.id = :managerId")
    void updateManagerToNull(@Param("managerId") Long managerId);

    @Modifying
    @Transactional
    @Query("UPDATE Warehouse w SET w.manager.id = :managerId WHERE w.id IN :warehouseIds")
    void assignManagerToWarehouses(@Param("managerId") Long managerId, @Param("warehouseIds") List<Long> warehouseIds);

}
