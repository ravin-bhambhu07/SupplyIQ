package com.supplyiq.inventory.config;

import com.supplyiq.inventory.entity.InventoryItem;
import com.supplyiq.inventory.repository.InventoryItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

// Local development only: fills an empty inventory table with a few products on startup.
// USB-HUB has stock 1 on purpose, to try the "two orders, one last unit" race.
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final InventoryItemRepository itemRepository;

    public DataSeeder(InventoryItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Override
    public void run(String... args) {
        if (itemRepository.count() > 0) {
            return;
        }
        itemRepository.saveAll(List.of(
                new InventoryItem("LAPTOP-15", "Laptop 15 inch", new BigDecimal("50000.00"), 10),
                new InventoryItem("MOUSE-01", "Wireless Mouse", new BigDecimal("500.00"), 100),
                new InventoryItem("KEYB-07", "Mechanical Keyboard", new BigDecimal("1500.00"), 50),
                new InventoryItem("MONITOR-27", "Monitor 27 inch", new BigDecimal("15000.00"), 5),
                new InventoryItem("USB-HUB", "USB-C Hub", new BigDecimal("2000.00"), 1)
        ));
        log.info("Seeded inventory with sample products");
    }
}
