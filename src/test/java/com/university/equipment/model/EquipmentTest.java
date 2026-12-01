package com.university.equipment.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EquipmentTest {

    @Test
    void newEquipmentShouldBeAvailableByDefault() {
        Equipment laptop = new Laptop(1001, "Dell Latitude", 16);

        assertEquals(Status.AVAILABLE, laptop.getStatus());
    }

    @Test
    void equipmentWithSameIdShouldBeEqual() {
        Equipment first = new Laptop(1001, "Dell Latitude", 16);
        Equipment second = new Projector(1001, "Epson", 4000);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void equipmentWithDifferentIdShouldNotBeEqual() {
        Equipment first = new Laptop(1001, "Dell Latitude", 16);
        Equipment second = new Laptop(1002, "Dell Latitude", 16);

        assertFalse(first.equals(second));
    }

    @Test
    void shouldRejectBlankName() {
        Equipment laptop = new Laptop(1001, "Dell Latitude", 16);

        assertThrows(
                IllegalArgumentException.class,
                () -> laptop.setName("   ")
        );
    }

    @Test
    void shouldRejectInvalidRam() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Laptop(1001, "Dell Latitude", 0)
        );
    }

    @Test
    void shouldDescribeEachEquipmentType() {
        Equipment laptop = new Laptop(1001, "Dell Latitude", 16);
        Equipment projector = new Projector(1002, "Epson", 4000);

        assertEquals("Laptop with 16GB RAM", laptop.getDescription());
        assertEquals("Projector with 4000 lumens", projector.getDescription());
    }
}
