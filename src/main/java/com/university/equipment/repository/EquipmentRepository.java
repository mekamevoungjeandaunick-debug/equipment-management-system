package com.university.equipment.repository;

import java.util.List;

import com.university.equipment.model.Equipment;

public interface EquipmentRepository {

    List<Equipment> findAll();

    Equipment findById(int id);

    void save(Equipment equipment);

    void delete(int id);
}
