package be.nicholasmeyers.postgresqlpasswordless;

public class DataSourceContextHolder {
    private static final ThreadLocal<String> contextHolder = new ThreadLocal<>();

    public static String getDataSourceType() {
        return contextHolder.get();
    }
}
