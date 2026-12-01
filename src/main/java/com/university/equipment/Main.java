package com.university.equipment;

import java.util.Scanner;

import com.university.equipment.repository.EquipmentRepository;
import com.university.equipment.repository.InMemoryEquipmentRepository;
import com.university.equipment.service.EquipmentService;
import com.university.equipment.ui.ConsoleMenu;

public class Main {

    public static void main(String[] args) {
        EquipmentRepository repository = new InMemoryEquipmentRepository();
        EquipmentService service = new EquipmentService(repository);

        Scanner scanner = new Scanner(System.in);

        new ConsoleMenu(service, scanner).run();

        scanner.close();
    }
}
