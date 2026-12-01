package com.university.equipment.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.university.equipment.model.*;
import com.university.equipment.exception.*;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryEquipmentRepositoryTest {

    private EquipmentRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryEquipmentRepository();
    }

    @Test
    void shouldSaveEquipment() {

        Equipment laptop =
                new Laptop(1001, "Dell Latitude", 16);

        repository.save(laptop);

        assertEquals(
                laptop,
                repository.findById(1001)
        );
    }

    @Test
    void shouldFindAllEquipment() {

        repository.save(
                new Laptop(1001, "Dell Latitude", 16)
        );

        repository.save(
                new Projector(1002, "Epson", 4000)
        );

        assertEquals(2, repository.findAll().size());
    }

    @Test
    void shouldThrowExceptionWhenEquipmentDoesNotExist() {

        assertThrows(
                EquipmentNotFoundException.class,
                () -> repository.findById(9999)
        );
    }

    @Test
    void shouldDeleteEquipment() {

        repository.save(
                new Laptop(1001, "Dell Latitude", 16)
        );

        repository.delete(1001);

        assertEquals(0, repository.findAll().size());
    }

    @Test
    void shouldUpdateEquipmentWithSameId() {

        repository.save(
                new Laptop(1001, "Dell Latitude", 16)
        );

        repository.save(
                new Laptop(1001, "Dell Latitude Updated", 32)
        );

        assertEquals(1, repository.findAll().size());

        assertEquals(
                "Dell Latitude Updated",
                repository.findById(1001).getName()
        );
    }

    @Test
    void shouldFilterEquipmentByStatus() {

        Equipment laptop = new Laptop(1001, "Dell Latitude", 16);
        Equipment projector = new Projector(1002, "Epson", 4000);
        projector.setStatus(Status.BROKEN);

        repository.save(laptop);
        repository.save(projector);

        assertEquals(1, repository.findByStatus(Status.AVAILABLE).size());
        assertEquals(
                laptop,
                repository.findByStatus(Status.AVAILABLE).get(0)
        );
        assertEquals(1, repository.findByStatus(Status.BROKEN).size());
        assertEquals(0, repository.findByStatus(Status.LOANED).size());
    }

    @Test
    void shouldFilterEquipmentByCategory() {

        repository.save(new Laptop(1001, "Dell Latitude", 16));
        repository.save(new Laptop(1002, "HP EliteBook", 8));
        repository.save(new Projector(1003, "Epson", 4000));

        assertEquals(2, repository.findByCategory(Category.COMPUTER).size());
        assertEquals(1, repository.findByCategory(Category.PROJECTOR).size());
        assertEquals(0, repository.findByCategory(Category.PRINTER).size());
    }
}
