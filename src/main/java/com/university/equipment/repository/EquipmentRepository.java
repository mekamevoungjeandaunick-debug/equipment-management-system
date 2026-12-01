package com.university.equipment.repository;

import java.util.List;

import com.university.equipment.model.Category;
import com.university.equipment.model.Equipment;
import com.university.equipment.model.Status;

public interface EquipmentRepository {

    List<Equipment> findAll();

    Equipment findById(int id);

    void save(Equipment equipment);

    void delete(int id);

    List<Equipment> findByStatus(Status status);

    List<Equipment> findByCategory(Category category);
}
