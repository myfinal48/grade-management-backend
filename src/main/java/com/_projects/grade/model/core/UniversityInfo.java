package com._projects.grade.model.core;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Entité représentant les informations de l'université.
 */
@Entity
@Getter
@Setter
@ToString
public class UniversityInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String website;

    @Column(name = "logo_url")
    private String logoUrl; // Chemin ou URL du logo
}
