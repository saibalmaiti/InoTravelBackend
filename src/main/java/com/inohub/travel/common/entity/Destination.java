package com.inohub.travel.common.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "destination", uniqueConstraints = @UniqueConstraint(
        columnNames = {"name", "state"}))
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Destination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;  // e.g. "Gangtok", "North Sikkim", "Darjeeling"

    private String state; // optional, if you want grouping like "Sikkim", "West Bengal"
}