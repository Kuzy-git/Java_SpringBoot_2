package ru.kuznetsova.MySecondAppSpringBoot.model;

import lombok.Getter;

@Getter
public enum Positions {

    DEV(2.2, false),
    HR(1.2, false),
    TL(2.6, true),

    // новые
    PO(3.0, true),    // Product Owner
    TPM(2.8, true),   // Technical Product Manager
    CTO(3.5, true);   // Technical Director

    private final double positionCoefficient;
    private final boolean isManager;

    Positions(double positionCoefficient, boolean isManager) {
        this.positionCoefficient = positionCoefficient;
        this.isManager = isManager;
    }
}