package com.inohub.travel.carservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "car_package_car_type", uniqueConstraints = @UniqueConstraint(
        columnNames = {"car_package_id", "car_type_id"}
))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarPackageCarType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many-to-one to CarPackage
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_package_id", nullable = false)
    private CarPackage carPackage;

    // Many-to-one to CarType
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_type_id", nullable = false)
    private CarType carType;

    @Column(nullable = false)
    private Boolean isActive = true;
}