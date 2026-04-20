package com.officesupply.config;

import com.officesupply.model.InventoryItem;
import com.officesupply.model.Role;
import com.officesupply.model.User;
import com.officesupply.repository.InventoryItemRepository;
import com.officesupply.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final InventoryItemRepository inventoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, InventoryItemRepository inventoryRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.inventoryRepository = inventoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedInventory();
        log.info("Data seeding complete!");
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            userRepository.save(new User("admin", passwordEncoder.encode("admin123"), Role.ROLE_ADMIN, "System Admin", "admin@company.com"));
            userRepository.save(new User("john", passwordEncoder.encode("john123"), Role.ROLE_EMPLOYEE, "John Doe", "john@company.com"));
            userRepository.save(new User("jane", passwordEncoder.encode("jane123"), Role.ROLE_EMPLOYEE, "Jane Smith", "jane@company.com"));
            log.info("Seeded 3 users (1 admin, 2 employees)");
        }
    }

    private void seedInventory() {
        if (inventoryRepository.count() == 0) {
            inventoryRepository.save(new InventoryItem("Pens", "Ballpoint pens (blue/black)", 100, 15));
            inventoryRepository.save(new InventoryItem("Notebooks", "A4 spiral notebooks", 50, 10));
            inventoryRepository.save(new InventoryItem("Staplers", "Standard desktop staplers", 30, 5));
            inventoryRepository.save(new InventoryItem("Paper Reams", "A4 white paper (500 sheets/ream)", 200, 25));
            inventoryRepository.save(new InventoryItem("Markers", "Whiteboard markers (assorted colors)", 75, 10));
            inventoryRepository.save(new InventoryItem("Sticky Notes", "3x3 inch sticky note pads", 150, 20));
            inventoryRepository.save(new InventoryItem("Folders", "Manila file folders", 80, 10));
            inventoryRepository.save(new InventoryItem("Binder Clips", "Large binder clips (box of 12)", 300, 30));
            inventoryRepository.save(new InventoryItem("Whiteboard Markers", "Dry-erase markers (set of 4)", 60, 8));
            inventoryRepository.save(new InventoryItem("Tape Rolls", "Clear adhesive tape rolls", 120, 15));
            log.info("Seeded 10 inventory items");
        }
    }
}
