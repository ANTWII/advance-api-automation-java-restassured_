package utilities;

import io.github.cdimascio.dotenv.Dotenv;
import java.util.HashMap;
import java.util.Map;

public class InfluxCloudConfigUtility {

    private static final Dotenv dotenv = Dotenv.load();
    private static final String DEFAULT_BUCKET = "test_results";
    
    // Cache configuration to avoid repeated dotenv calls
    private static Map<String, String> cachedConfig = null;

    /**
     * Get InfluxDB Cloud configuration from environment variables
     * @return Map containing InfluxDB Cloud configuration
     * @throws RuntimeException if required environment variables are missing
     */
    public static Map<String, String> getInfluxCloudConfig() {
        if (cachedConfig == null) {
            cachedConfig = loadConfiguration();
        }
        return new HashMap<>(cachedConfig); // Return copy to prevent modification
    }

    /**
     * Get individual InfluxDB Cloud URL
     * @return InfluxDB Cloud URL
     */
    public static String getInfluxCloudUrl() {
        return getInfluxCloudConfig().get("INFLUXDB_URL");
    }

    /**
     * Get individual InfluxDB Cloud token
     * @return InfluxDB Cloud token
     */
    public static String getInfluxCloudToken() {
        return getInfluxCloudConfig().get("INFLUXDB_TOKEN");
    }

    /**
     * Get individual InfluxDB Cloud organization
     * @return InfluxDB Cloud organization
     */
    public static String getInfluxCloudOrg() {
        return getInfluxCloudConfig().get("INFLUXDB_ORG");
    }

    /**
     * Get individual InfluxDB Cloud bucket
     * @return InfluxDB Cloud bucket
     */
    public static String getInfluxCloudBucket() {
        return getInfluxCloudConfig().get("INFLUXDB_BUCKET");
    }

    /**
     * Check if InfluxDB Cloud is properly configured
     * @return true if all required environment variables are present
     */
    public static boolean isInfluxCloudConfigured() {
        try {
            getInfluxCloudConfig();
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * Get Grafana Cloud configuration (if available)
     * @return Map containing Grafana Cloud configuration
     */
    public static Map<String, String> getGrafanaCloudConfig() {
        Map<String, String> grafanaConfig = new HashMap<>();
        
        String grafanaUrl = dotenv.get("GRAFANA_URL");
        String grafanaApiKey = dotenv.get("GRAFANA_API_KEY");

        if (grafanaUrl != null) {
            grafanaConfig.put("GRAFANA_URL", grafanaUrl);
        }
        if (grafanaApiKey != null) {
            grafanaConfig.put("GRAFANA_API_KEY", grafanaApiKey);
        }

        return grafanaConfig;
    }

    /**
     * Print configuration status for debugging
     */
    public static void printConfigStatus() {
        System.out.println("🔧 InfluxDB Cloud Configuration Status:");
        System.out.println("  URL: " + (getValue("INFLUXDB_URL") != null ? "✅ SET" : "❌ NOT SET"));
        System.out.println("  Token: " + (getValue("INFLUXDB_TOKEN") != null ? "✅ SET" : "❌ NOT SET"));
        System.out.println("  Organization: " + (getValue("INFLUXDB_ORG") != null ? "✅ SET" : "❌ NOT SET"));
        System.out.println("  Bucket: " + (getValue("INFLUXDB_BUCKET") != null ? "✅ SET" : "❌ DEFAULT (" + DEFAULT_BUCKET + ")"));
        System.out.println("  Overall Status: " + (isInfluxCloudConfigured() ? "✅ CONFIGURED" : "❌ INCOMPLETE"));
    }

    /**
     * Clear cached configuration (useful for testing)
     */
    public static void clearCache() {
        cachedConfig = null;
    }

    // Private helper methods
    
    private static Map<String, String> loadConfiguration() {
        String url = getValue("INFLUXDB_URL_");
        String token = getValue("INFLUXDB_TOKEN_");
        String org = getValue("INFLUXDB_ORG_");
        String bucket = getValue("INFLUXDB_BUCKET_");

        // Validate required fields
        if (url == null || token == null || org == null) {
            throw new RuntimeException("InfluxDB Cloud configuration incomplete. Required: INFLUXDB_URL, INFLUXDB_TOKEN, INFLUXDB_ORG");
        }

        // Use default bucket if not specified
        if (bucket == null) {
            bucket = DEFAULT_BUCKET;
        }

        Map<String, String> config = new HashMap<>();
        config.put("INFLUXDB_URL", url);
        config.put("INFLUXDB_TOKEN", token);
        config.put("INFLUXDB_ORG", org);
        config.put("INFLUXDB_BUCKET", bucket);
        
        return config;
    }

    private static String getValue(String key) {

        return dotenv.get(key);
    }
}