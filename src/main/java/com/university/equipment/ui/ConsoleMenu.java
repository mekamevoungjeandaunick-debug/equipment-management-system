package com.university.equipment.ui;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

import com.university.equipment.exception.EquipmentNotFoundException;
import com.university.equipment.model.Category;
import com.university.equipment.model.Equipment;
import com.university.equipment.model.EquipmentSummary;
import com.university.equipment.model.Status;
import com.university.equipment.service.EquipmentService;

public class ConsoleMenu {

    private final EquipmentService service;
    private final Scanner scanner;

    public ConsoleMenu(EquipmentService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void run() {
        int choice = -1;

        do {
            displayMenu();

            try {
                choice = readInt("Choose an option: ");
                handle(choice);
            } catch (EquipmentNotFoundException
                     | IllegalArgumentException
                     | IllegalStateException
                     | InputMismatchException e) {
                System.out.println();
                System.out.println("ERROR: " + e.getMessage());
                System.out.println();
                System.out.println("Operation cancelled.");
                choice = -1;
            }
        } while (choice != 0);
    }

    private void displayMenu() {
        System.out.println();
        System.out.println("=================================================");
        System.out.println("    EQUIPMENT MANAGEMENT SYSTEM");
        System.out.println("=================================================");
        System.out.println("1. Register new equipment");
        System.out.println("2. Display all equipment");
        System.out.println("3. Search equipment by ID");
        System.out.println("4. Update equipment information");
        System.out.println("5. Delete equipment");
        System.out.println("6. Loan equipment");
        System.out.println("7. Return equipment");
        System.out.println("8. Mark equipment as broken");
        System.out.println("9. Filter equipment by category");
        System.out.println("10. Filter equipment by status");
        System.out.println("11. Display inventory statistics");
        System.out.println("0. Exit");
        System.out.println();
    }

    private void handle(int choice) {
        switch (choice) {
            case 1 -> register();
            case 2 -> displayAll();
            case 3 -> search();
            case 4 -> update();
            case 5 -> delete();
            case 6 -> loan();
            case 7 -> giveBack();
            case 8 -> markBroken();
            case 9 -> filterByCategory();
            case 10 -> filterByStatus();
            case 11 -> statistics();
            case 0 -> System.out.println("Goodbye!");
            default -> System.out.println("Invalid choice.");
        }
    }

    private void register() {
        title("REGISTER EQUIPMENT");

        System.out.print("Enter equipment name: ");
        String name = scanner.nextLine();

        Category category = readCategory();

        int specification = 0;
        if (category == Category.COMPUTER) {
            specification = readInt("Enter RAM in GB: ");
        } else if (category == Category.PROJECTOR) {
            specification = readInt("Enter brightness in lumens: ");
        }

        Equipment equipment =
                service.register(name, category, specification);

        System.out.println();
        System.out.println("Equipment registered successfully!");
        System.out.println();
        System.out.println("Generated ID: " + equipment.getId());
        System.out.println("Name: " + equipment.getName());
        System.out.println("Category: " + equipment.getCategory());
        System.out.println("Status: " + equipment.getStatus());
    }

    private void displayAll() {
        title("ALL EQUIPMENT");
        printList(service.findAll());
    }

    private void search() {
        title("SEARCH EQUIPMENT BY ID");
        int id = readInt("Enter equipment ID: ");

        Equipment equipment = service.findById(id);

        System.out.println();
        printDetails(equipment);
    }

    private void update() {
        title("UPDATE EQUIPMENT");
        int id = readInt("Enter equipment ID: ");

        Equipment equipment = service.findById(id);
        System.out.println("Current name: " + equipment.getName());

        System.out.print("Enter new name: ");
        String newName = scanner.nextLine();

        service.updateName(id, newName);

        System.out.println();
        System.out.println("Equipment updated successfully!");
        printDetails(service.findById(id));
    }

    private void delete() {
        title("DELETE EQUIPMENT");
        int id = readInt("Enter equipment ID: ");

        Equipment equipment = service.findById(id);

        service.delete(id);

        System.out.println();
        System.out.println(
                "Equipment deleted: " + equipment.getName()
        );
    }

    private void loan() {
        title("LOAN EQUIPMENT");
        int id = readInt("Enter equipment ID: ");

        Equipment equipment = service.findById(id);

        System.out.println();
        System.out.println("Equipment: " + equipment.getName());
        System.out.println("Current status: " + equipment.getStatus());

        service.validateCanLoan(id);

        System.out.println();
        System.out.print("Enter borrower name: ");
        String borrower = scanner.nextLine();

        service.loanEquipment(id, borrower);

        System.out.println();
        System.out.println(
                "Equipment successfully loaned to " + borrower.trim() + "."
        );
        System.out.println();
        System.out.println("New status: " + equipment.getStatus());
    }

    private void giveBack() {
        title("RETURN EQUIPMENT");
        int id = readInt("Enter equipment ID: ");

        Equipment equipment = service.findById(id);

        service.returnEquipment(id);

        System.out.println();
        System.out.println(
                "Equipment returned successfully: " + equipment.getName()
        );
        System.out.println("New status: " + equipment.getStatus());
    }

    private void markBroken() {
        title("MARK EQUIPMENT AS BROKEN");
        int id = readInt("Enter equipment ID: ");

        service.markAsBroken(id);

        System.out.println();
        System.out.println("Equipment marked as broken.");
        System.out.println("New status: " + service.findById(id).getStatus());
    }

    private void filterByCategory() {
        title("FILTER BY CATEGORY");
        Category category = readCategory();

        System.out.println();
        printList(service.findByCategory(category));
    }

    private void filterByStatus() {
        title("FILTER BY STATUS");
        System.out.println("Select status:");
        Status[] statuses = Status.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.println((i + 1) + ". " + statuses[i]);
        }

        int choice = readInt("Choose status: ");
        if (choice < 1 || choice > statuses.length) {
            throw new IllegalArgumentException("Invalid status choice.");
        }

        System.out.println();
        printList(service.findByStatus(statuses[choice - 1]));
    }

    private void statistics() {
        title("INVENTORY STATISTICS");
        EquipmentSummary summary = service.getSummary();

        System.out.println("Total equipment: " + summary.total());
        System.out.println("Available: " + summary.available());
        System.out.println("Loaned: " + summary.loaned());
        System.out.println("Broken: " + summary.broken());
    }

    private Category readCategory() {
        System.out.println();
        System.out.println("Select category:");
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }
        System.out.println();

        int choice = readInt("Choose category: ");
        if (choice < 1 || choice > categories.length) {
            throw new IllegalArgumentException("Invalid category choice.");
        }

        return categories[choice - 1];
    }

    private void printList(List<Equipment> list) {
        if (list.isEmpty()) {
            System.out.println("No equipment found.");
            return;
        }

        for (Equipment equipment : list) {
            System.out.println(equipment);
        }
    }

    private void printDetails(Equipment equipment) {
        System.out.println("ID: " + equipment.getId());
        System.out.println("Name: " + equipment.getName());
        System.out.println("Category: " + equipment.getCategory());
        System.out.println("Status: " + equipment.getStatus());
        System.out.println("Description: " + equipment.getDescription());

        if (equipment.getBorrower() != null) {
            System.out.println("Borrower: " + equipment.getBorrower());
        }
    }

    private void title(String text) {
        System.out.println();
        System.out.println("---------- " + text + " ----------");
        System.out.println();
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        String text = scanner.nextLine().trim();

        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new InputMismatchException(
                    "Please enter a valid whole number."
            );
        }
    }
}
