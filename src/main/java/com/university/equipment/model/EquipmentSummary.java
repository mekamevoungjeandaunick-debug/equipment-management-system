package com.university.equipment.model;

public record EquipmentSummary(
        long total,
        long available,
        long loaned,
        long broken
) {}
