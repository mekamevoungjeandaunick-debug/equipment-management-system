package com.university.equipment.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.university.equipment.model.Equipment;

public class InMemoryEquipmentRepository
        implements EquipmentRepository {

    private final Map<Integer, Equipment> equipmentMap =
            new HashMap<>();

    @Override
    public List<Equipment> findAll() {
        return new ArrayList<>(equipmentMap.values());
    }

    @Override
    public Equipment findById(int id) {
        return equipmentMap.get(id);
    }

    @Override
    public void save(Equipment equipment) {
        equipmentMap.put(equipment.getId(), equipment);
    }

    @Override
    public void delete(int id) {
        equipmentMap.remove(id);
    }
}
