package be.nicholasmeyers.postgresqlpasswordless;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.DependsOn;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.support.VaultResponse;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Component
@DependsOn("dynamicDataSourceRouter")
public class DataSourceManager {

    private static final Logger log = LoggerFactory.getLogger(DataSourceManager.class);
    private final VaultTemplate vaultTemplate;
    private final DynamicDataSourceRouter dataSourceRouter;

    @Value("${spring.datasource.url}")
    private String jdbcUrl;

    private volatile String currentDataSourceKey = "current";
    private Instant leaseExpiry;

    public DataSourceManager(VaultTemplate vaultTemplate, DynamicDataSourceRouter dataSourceRouter) {
        this.vaultTemplate = vaultTemplate;
        this.dataSourceRouter = dataSourceRouter;
    }

    @PostConstruct
    public void init() {
        log.info("🚀 Initializing Vault DataSource Manager");

        try {
            HikariDataSource initialDataSource = createNewDataSource();

            dataSourceRouter.addDataSource(currentDataSourceKey, initialDataSource);
            dataSourceRouter.setDefaultTargetDataSource(initialDataSource);

            log.info("☑️ Initial DataSource registered with key: {}", currentDataSourceKey);
        } catch (Exception e) {
            log.error("❌ Failed to initialize DataSource Manager", e);
            throw new RuntimeException("DataSource initialization failed", e);
        }
    }

    @Scheduled(initialDelay = 6_000, fixedRate = 2_000)
    public void refreshIfNeeded() {
        log.info("👀 Is a datasource refresh needed?");
        if (isExpiredOrNearExpiry()) {
            refreshDataSource();
        }
    }

    private void refreshDataSource() {
        log.info("🔄 Starting DataSource refresh...");

        synchronized (this) {
            HikariDataSource newDataSource = createNewDataSource();
            String newKey = "ds-" + System.currentTimeMillis();

            dataSourceRouter.addDataSource(newKey, newDataSource);

            String oldKey = currentDataSourceKey;
            currentDataSourceKey = newKey;

            dataSourceRouter.setDefaultTargetDataSource(newDataSource);

            log.info("☑️ DataSource refreshed. New key: {}, Old key: {}", newKey, oldKey);

            CompletableFuture.delayedExecutor(3, TimeUnit.SECONDS)
                    .execute(() -> cleanupOldDataSource(oldKey));
        }
    }

    private HikariDataSource createNewDataSource() {
        VaultResponse response = vaultTemplate.read("database/creds/postgres-role");
        long leaseDuration = response.getLeaseDuration();
        this.leaseExpiry = Instant.now().plusSeconds(leaseDuration);

        Map<String, Object> credentials = response.getData();
        assert credentials != null;
        String username = (String) credentials.get("username");
        String password = (String) credentials.get("password");

        log.info("👨‍🎨 Creating new DataSource for user: '{}'", username);

        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(jdbcUrl);
        ds.setUsername(username);
        ds.setPassword(password);
        ds.setMaximumPoolSize(10);
        ds.setMinimumIdle(2);
        ds.setConnectionTimeout(30000);
        ds.setValidationTimeout(5000);
        ds.setConnectionTestQuery("SELECT 1");


        try (Connection conn = ds.getConnection()) {
            if (conn.isValid(2)) {
                log.info("☑️ New DataSource connection test successful {}", ds.hashCode());
            }
        } catch (SQLException e) {
            log.error("❌ New DataSource connection test failed", e);
        }

        return ds;
    }

    /*private void cleanupOldDataSource(String oldKey) {
        try {
            dataSourceRouter.removeDataSource(oldKey);
            log.info("🗑️ Old DataSource removed from router: {}", oldKey);
        } catch (Exception e) {
            log.warn("⚠️ Error cleaning up old DataSource: {}", e.getMessage());
        }
    }*/

    private void cleanupOldDataSource(String oldKey) {
        try {
            Map<Object, DataSource> resolvedDataSources = dataSourceRouter.getResolvedDataSources();
            if (resolvedDataSources.containsKey(oldKey)) {
                DataSource oldDataSource = resolvedDataSources.get(oldKey);

                dataSourceRouter.removeDataSource(oldKey);

                if (oldDataSource instanceof HikariDataSource hikariDs) {
                    int activeConnections = hikariDs.getHikariPoolMXBean().getActiveConnections();
                    int totalConnections = hikariDs.getHikariPoolMXBean().getTotalConnections();

                    log.info("📊 Closing HikariPool - Active: {}, Total: {}", activeConnections, totalConnections);

                    hikariDs.close();
                    log.info("🗑️ Old DataSource properly closed: {}", oldKey);
                } else {
                    log.warn("⚠️ DataSource is not HikariDataSource: {}", oldDataSource.getClass().getSimpleName());
                }
            } else {
                log.warn("⚠️ DataSource not found for cleanup: {}", oldKey);
            }
        } catch (Exception e) {
            log.error("❌ Error cleaning up old DataSource {}: {}", oldKey, e.getMessage(), e);
        }
    }


    private boolean isExpiredOrNearExpiry() {
        if (leaseExpiry == null) {
            return false;
        }

        boolean needsRefresh = Instant.now().isAfter(leaseExpiry.minusSeconds(2));

        if (needsRefresh) {
            log.info("📅 DataSource lease expires at: {}, refreshing now", leaseExpiry);
        }

        return needsRefresh;
    }
}