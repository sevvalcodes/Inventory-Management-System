package estu.inventory;

import java.util.concurrent.*;

public class AutoSaveManager implements AutoCloseable {

    private final ScheduledExecutorService scheduler;

    public AutoSaveManager(InventoryDataManager dataManager) {
        scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(() -> {
            try {
                dataManager.saveAll();
                System.out.println("[Auto-Save] Data saved.");
            } catch (Exception e) {
                System.out.println("[Auto-Save] Error: " + e.getMessage());
            }
        }, 60, 60, TimeUnit.SECONDS);
    }

    @Override
    public void close() {
        scheduler.shutdown();
    }
}
