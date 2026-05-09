package com.neha.savesphere.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_settings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    @Builder.Default
    private String currencySymbol = "₹";

    @Column(nullable = false)
    @Builder.Default
    private String currencyCode = "INR";

    @Column(nullable = false)
    @Builder.Default
    private int fiscalYearStartMonth = 1; // January

    @Column(nullable = false)
    @Builder.Default
    private boolean darkMode = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean emailAlerts = true;

    @Column(nullable = false)
    @Builder.Default
    private boolean budgetAlerts = true;
}
