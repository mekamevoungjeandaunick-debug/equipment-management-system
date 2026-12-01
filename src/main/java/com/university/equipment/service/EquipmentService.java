package com.university.equipment.service;

import java.util.List;

import com.university.equipment.model.Category;
import com.university.equipment.model.Equipment;
import com.university.equipment.model.EquipmentSummary;
import com.university.equipment.model.GenericEquipment;
import com.university.equipment.model.Laptop;
import com.university.equipment.model.Projector;
import com.university.equipment.model.Status;
import com.university.equipment.repository.EquipmentRepository;

public class EquipmentService {

    private static final int FIRST_ID = 1001;

    private final EquipmentRepository repository;
    private int nextId = FIRST_ID;

    public EquipmentService(EquipmentRepository repository) {
        this.repository = repository;
    }

    /**
     * Registers new equipment and generates its ID.
     * The specification is the RAM in GB for a COMPUTER, the lumens for a
     * PROJECTOR, and it is ignored for the other categories.
     */
    public Equipment register(
            String name,
            Category category,
            int specification
    ) {
        int id = nextId;

        Equipment equipment = switch (category) {
            case COMPUTER -> new Laptop(id, name, specification);
            case PROJECTOR -> new Projector(id, name, specification);
            default -> new GenericEquipment(id, name, category);
        };

        repository.save(equipment);
        nextId++;

        return equipment;
    }

    public List<Equipment> findAll() {
        return repository.findAll()
                .stream()
                .sorted((a, b) -> Integer.compare(a.getId(), b.getId()))
                .toList();
    }

    public Equipment findById(int id) {
        return repository.findById(id);
    }

    public void updateName(int id, String newName) {
        Equipment equipment = repository.findById(id);
        equipment.setName(newName);
        repository.save(equipment);
    }

    public void delete(int id) {
        repository.delete(id);
    }

    public void validateCanLoan(int id) {
        Equipment equipment = repository.findById(id);

        if (equipment.getStatus() == Status.LOANED) {
            throw new IllegalStateException(
                    "Equipment is already loaned."
            );
        }

        if (equipment.getStatus() == Status.BROKEN) {
            throw new IllegalStateException(
                    "Equipment is broken and cannot be loaned."
            );
        }
    }

    public void loanEquipment(int id, String borrowerName) {
        if (borrowerName == null || borrowerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Borrower name cannot be empty."
            );
        }

        validateCanLoan(id);

        Equipment equipment = repository.findById(id);
        equipment.setStatus(Status.LOANED);
        equipment.setBorrower(borrowerName.trim());
    }

    public void returnEquipment(int id) {
        Equipment equipment = repository.findById(id);

        if (equipment.getStatus() != Status.LOANED) {
            throw new IllegalStateException(
                    "Equipment is not currently loaned."
            );
        }

        equipment.setStatus(Status.AVAILABLE);
        equipment.setBorrower(null);
    }

    public void markAsBroken(int id) {
        Equipment equipment = repository.findById(id);

        equipment.setStatus(Status.BROKEN);
        equipment.setBorrower(null);
    }

    public List<Equipment> findByCategory(Category category) {
        return repository.findByCategory(category);
    }

    public List<Equipment> findByStatus(Status status) {
        return repository.findByStatus(status);
    }

    public EquipmentSummary getSummary() {
        List<Equipment> all = repository.findAll();

        long available = all.stream()
                .filter(e -> e.getStatus() == Status.AVAILABLE)
                .count();
        long loaned = all.stream()
                .filter(e -> e.getStatus() == Status.LOANED)
                .count();
        long broken = all.stream()
                .filter(e -> e.getStatus() == Status.BROKEN)
                .count();

        return new EquipmentSummary(all.size(), available, loaned, broken);
    }
}
