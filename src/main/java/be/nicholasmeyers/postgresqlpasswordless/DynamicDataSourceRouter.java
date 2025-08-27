package be.nicholasmeyers.postgresqlpasswordless;

import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class DynamicDataSourceRouter extends AbstractRoutingDataSource {

    @PostConstruct
    public void init() {
        setTargetDataSources(new HashMap<>());
        afterPropertiesSet();
    }

    @Override
    protected Object determineCurrentLookupKey() {
        String key = DataSourceContextHolder.getDataSourceType();
        return key != null ? key : "current";
    }

    public synchronized void addDataSource(String key, javax.sql.DataSource dataSource) {
        Map<Object, Object> dataSources = new HashMap<>(getResolvedDataSources());
        dataSources.put(key, dataSource);

        setTargetDataSources(dataSources);
        afterPropertiesSet();
    }

    public synchronized void removeDataSource(String key) {
        Map<Object, Object> dataSources = new HashMap<>(getResolvedDataSources());
        dataSources.remove(key);

        setTargetDataSources(dataSources);
        afterPropertiesSet();
    }
}
