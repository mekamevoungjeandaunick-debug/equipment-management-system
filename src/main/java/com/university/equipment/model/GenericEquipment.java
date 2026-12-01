package com.university.equipment.model;

public class GenericEquipment extends Equipment {

    public GenericEquipment(int id, String name, Category category) {
        super(id, name, category);
    }

    @Override
    public String getDescription() {
        return category() + " equipment";
    }

    private String category() {
        String text = getCategory().name().replace('_', ' ').toLowerCase();
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
