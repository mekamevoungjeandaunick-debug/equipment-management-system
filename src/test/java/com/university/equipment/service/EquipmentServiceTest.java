package com.university.equipment.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.university.equipment.exception.EquipmentNotFoundException;
import com.university.equipment.model.*;
import com.university.equipment.repository.InMemoryEquipmentRepository;

import static org.junit.jupiter.api.Assertions.*;

class EquipmentServiceTest {

    private EquipmentService service;

    @BeforeEach
    void setUp() {
        service = new EquipmentService(new InMemoryEquipmentRepository());
    }

    @Test
    void shouldGenerateSequentialIdsStartingAt1001() {
        Equipment first = service.register("Dell Latitude", Category.COMPUTER, 16);
        Equipment second = service.register("Epson", Category.PROJECTOR, 4000);

        assertEquals(1001, first.getId());
        assertEquals(1002, second.getId());
    }

    @Test
    void shouldRegisterEquipmentOfEachCategory() {
        assertEquals(
                "Laptop with 16GB RAM",
                service.register("Dell", Category.COMPUTER, 16).getDescription()
        );
        assertEquals(
                "Projector with 4000 lumens",
                service.register("Epson", Category.PROJECTOR, 4000).getDescription()
        );
        assertEquals(
                Category.PRINTER,
                service.register("HP LaserJet", Category.PRINTER, 0).getCategory()
        );
    }

    @Test
    void shouldNotConsumeAnIdWhenRegistrationFails() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.register(" ", Category.PRINTER, 0)
        );

        assertEquals(
                1001,
                service.register("HP LaserJet", Category.PRINTER, 0).getId()
        );
    }

    @Test
    void shouldLoanAvailableEquipment() {
        Equipment laptop = service.register("Dell", Category.COMPUTER, 16);

        service.loanEquipment(laptop.getId(), "John");

        assertEquals(Status.LOANED, laptop.getStatus());
        assertEquals("John", laptop.getBorrower());
    }

    @Test
    void shouldRefuseToLoanEquipmentThatIsAlreadyLoaned() {
        Equipment laptop = service.register("Dell", Category.COMPUTER, 16);
        service.loanEquipment(laptop.getId(), "John");

        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                () -> service.loanEquipment(laptop.getId(), "Mary")
        );

        assertEquals("Equipment is already loaned.", error.getMessage());
        assertEquals("John", laptop.getBorrower());
    }

    @Test
    void shouldRefuseToLoanBrokenEquipment() {
        Equipment laptop = service.register("Dell", Category.COMPUTER, 16);
        service.markAsBroken(laptop.getId());

        assertThrows(
                IllegalStateException.class,
                () -> service.loanEquipment(laptop.getId(), "John")
        );
    }

    @Test
    void shouldReturnLoanedEquipment() {
        Equipment laptop = service.register("Dell", Category.COMPUTER, 16);
        service.loanEquipment(laptop.getId(), "John");

        service.returnEquipment(laptop.getId());

        assertEquals(Status.AVAILABLE, laptop.getStatus());
        assertNull(laptop.getBorrower());
    }

    @Test
    void shouldRefuseToReturnEquipmentThatIsNotLoaned() {
        Equipment laptop = service.register("Dell", Category.COMPUTER, 16);

        assertThrows(
                IllegalStateException.class,
                () -> service.returnEquipment(laptop.getId())
        );
    }

    @Test
    void shouldThrowWhenLoaningUnknownEquipment() {
        assertThrows(
                EquipmentNotFoundException.class,
                () -> service.loanEquipment(9999, "John")
        );
    }

    @Test
    void shouldUpdateEquipmentName() {
        Equipment laptop = service.register("Dell", Category.COMPUTER, 16);

        service.updateName(laptop.getId(), "Dell Latitude 5420");

        assertEquals(
                "Dell Latitude 5420",
                service.findById(laptop.getId()).getName()
        );
    }

    @Test
    void shouldComputeInventoryStatistics() {
        Equipment a = service.register("Dell", Category.COMPUTER, 16);
        Equipment b = service.register("HP", Category.COMPUTER, 8);
        Equipment c = service.register("Epson", Category.PROJECTOR, 4000);
        service.register("Canon", Category.PRINTER, 0);

        service.loanEquipment(a.getId(), "John");
        service.markAsBroken(c.getId());

        EquipmentSummary summary = service.getSummary();

        assertEquals(4, summary.total());
        assertEquals(2, summary.available());
        assertEquals(1, summary.loaned());
        assertEquals(1, summary.broken());
    }
}
