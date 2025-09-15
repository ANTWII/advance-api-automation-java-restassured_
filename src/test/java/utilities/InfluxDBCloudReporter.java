package utilities;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import org.testng.ITestResult;

import java.time.Instant;
import java.util.Map;

public class InfluxDBCloudReporter {
    private static InfluxDBClient influxDBClient;
    private static WriteApiBlocking writeApi;
    private static final String BUCKET_NAME = "test_results";
    private static String organization;

    static {
        try {
            System.out.println("🔍 DEBUG: InfluxDBCloudReporter static initializer starting...");

            String influxUrl = null;
            String token = null;
            organization = null;

            // First priority: Try InfluxCloudConfigUtility
            System.out.println("🔍 DEBUG: Checking InfluxCloudConfigUtility first...");
            try {
                if (InfluxCloudConfigUtility.isInfluxCloudConfigured()) {
                    Map<String, String> config = InfluxCloudConfigUtility.getInfluxCloudConfig();
                    influxUrl = config.get("INFLUXDB_URL");
                    token = config.get("INFLUXDB_TOKEN");
                    organization = config.get("INFLUXDB_ORG");
                    System.out.println("🔍 DEBUG: ✅ Got config from InfluxCloudConfigUtility - URL: " + influxUrl);
                    System.out.println("🔍 DEBUG: ✅ Got config from InfluxCloudConfigUtility - ORG: " + organization);
                } else {
                    System.out.println("🔍 DEBUG: InfluxCloudConfigUtility not configured");
                }
            } catch (Exception e) {
                System.out.println("🔍 DEBUG: InfluxCloudConfigUtility failed: " + e.getMessage());
            }

            // Second priority: Environment variables (if InfluxCloudConfigUtility didn't work)
            if (influxUrl == null || token == null || organization == null) {
                System.out.println("🔍 DEBUG: InfluxCloudConfigUtility incomplete, trying environment variables...");
                influxUrl = System.getenv("INFLUXDB_URL");
                token = System.getenv("INFLUXDB_TOKEN");
                organization = System.getenv("INFLUXDB_ORG");
                System.out.println("🔍 DEBUG: Environment variables - URL: " + influxUrl);
                System.out.println("🔍 DEBUG: Environment variables - ORG: " + organization);
            }

            // Final fallback: System properties
            if (influxUrl == null || token == null || organization == null) {
                System.out.println("🔍 DEBUG: Environment variables incomplete, trying system properties...");
                influxUrl = System.getProperty("influxdb.cloud.url");
                token = System.getProperty("influxdb.cloud.token");
                organization = System.getProperty("influxdb.cloud.org");
                System.out.println("🔍 DEBUG: System properties - URL: " + influxUrl);
                System.out.println("🔍 DEBUG: System properties - ORG: " + organization);
            }

            if (influxUrl != null && token != null && organization != null &&
                !influxUrl.trim().isEmpty() && !token.trim().isEmpty() && !organization.trim().isEmpty()) {

                System.out.println("🔍 DEBUG: About to create InfluxDBClient with:");
                System.out.println("   URL: " + influxUrl);
                System.out.println("   Organization: " + organization);
                System.out.println("   Bucket: " + BUCKET_NAME);
              //  System.out.println("   Token length: " + token.length);

                influxDBClient = InfluxDBClientFactory.create(influxUrl, token.toCharArray(), organization, BUCKET_NAME);
                writeApi = influxDBClient.getWriteApiBlocking();

                System.out.println("✅ InfluxDB Cloud connection established successfully");
                System.out.println("📊 Data will be sent to: " + influxUrl);
                System.out.println("🏢 Organization: " + organization);
                System.out.println("🪣 Bucket: " + BUCKET_NAME);

                // Verify the client was created with correct URL
                System.out.println("🔍 DEBUG: InfluxDB client created successfully");
            } else {
                System.err.println("❌ InfluxDB Cloud not configured! Please provide configuration via:");
                System.err.println("   1. .env file (preferred) - InfluxCloudConfigUtility will load it");
                System.err.println("   2. Environment Variables: INFLUXDB_URL, INFLUXDB_TOKEN, INFLUXDB_ORG");
                System.err.println("   3. System Properties: -Dinfluxdb.cloud.url=URL -Dinfluxdb.cloud.token=TOKEN -Dinfluxdb.cloud.org=ORG");
                influxDBClient = null;
            }
        } catch (Exception e) {
            System.err.println("🔍 DEBUG: Exception in static initializer: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace();
            System.err.println("Failed to connect to InfluxDB Cloud: " + e.getMessage());
            influxDBClient = null;
        }
    }

    public static void writeTestResult(ITestResult result, String environment, String country, String loanLevel, String testProfile) {
        if (influxDBClient != null) {
            writeToCloud(result, environment, country, loanLevel, testProfile);
        } else {
            System.err.println("⚠️ InfluxDB Cloud not available - test result not recorded");
            System.err.println("   Configure InfluxDB Cloud to enable metrics collection");
        }
    }

    private static void writeToCloud(ITestResult result, String environment, String country, String loanLevel, String testProfile) {
        try {
            String testName = result.getMethod().getMethodName();
            String testClass = result.getTestClass().getName();
            String status = getTestStatus(result);
            long duration = result.getEndMillis() - result.getStartMillis();

            Point point = Point.measurement("test_execution")
                    .addTag("test_name", testName)
                    .addTag("test_class", testClass)
                    .addTag("environment", resolveValue(environment, System.getProperty("environment", "unknown")))
                    .addTag("country", resolveValue(country, System.getProperty("country", "unknown")))
                    .addTag("loan_level", resolveValue(loanLevel, System.getProperty("loanlevel", "unknown")))
                    .addTag("test_profile", resolveValue(testProfile, System.getProperty("test.profile", "unknown")))
                    .addTag("status", status)
                    .addTag("build_id", System.getProperty("BUILD_ID", "local"))
                    .addTag("branch", System.getProperty("BRANCH_NAME", "unknown"))
                    .addField("duration_ms", duration)
                    .addField("passed", status.equals("PASS") ? 1 : 0)
                    .addField("failed", status.equals("FAIL") ? 1 : 0)
                    .addField("skipped", status.equals("SKIP") ? 1 : 0)
                    .addField("count", 1)
                    .time(Instant.now(), WritePrecision.MS);

            // Add error details if test failed
            if (result.getThrowable() != null) {
                String errorMessage = result.getThrowable().getMessage();
                if (errorMessage != null && errorMessage.length() > 255) {
                    errorMessage = errorMessage.substring(0, 255) + "...";
                }
                point.addField("error_message", errorMessage != null ? errorMessage : "Unknown error");
                point.addField("error_type", result.getThrowable().getClass().getSimpleName());
            }

            writeApi.writePoint(point);
            System.out.println("Test result written to InfluxDB Cloud: " + testName + " - " + status);

        } catch (Exception e) {
            System.err.println("❌ Failed to write test result to InfluxDB Cloud: " + e.getMessage());
            System.err.println("   Check your InfluxDB Cloud connection and credentials");
            System.err.println("🔍 DEBUG: Exception details: " + e.getClass().getSimpleName());
            if (e.getCause() != null) {
                System.err.println("🔍 DEBUG: Caused by: " + e.getCause().getMessage());
            }
        }
    }

    public static void writeSuiteResult(String suiteName, int totalTests, int passed, int failed, int skipped,
                                       long duration, String environment, String country, String loanLevel, String testProfile) {
        if (influxDBClient != null) {
            writeCloudSuiteResult(suiteName, totalTests, passed, failed, skipped, duration, environment, country, loanLevel, testProfile);
        } else {
            System.err.println("⚠️ InfluxDB Cloud not available - suite result not recorded");
            System.err.println("   Configure InfluxDB Cloud to enable metrics collection");
        }
    }

    private static void writeCloudSuiteResult(String suiteName, int totalTests, int passed, int failed, int skipped,
                                              long duration, String environment, String country, String loanLevel, String testProfile) {
        try {
            Point point = Point.measurement("test_suite")
                    .addTag("suite_name", suiteName)
                    .addTag("environment", resolveValue(environment, System.getProperty("environment", "unknown")))
                    .addTag("country", resolveValue(country, System.getProperty("country", "unknown")))
                    .addTag("loan_level", resolveValue(loanLevel, System.getProperty("loanlevel", "unknown")))
                    .addTag("test_profile", resolveValue(testProfile, System.getProperty("test.profile", "unknown")))
                    .addTag("build_id", System.getProperty("BUILD_ID", "local"))
                    .addTag("branch", System.getProperty("BRANCH_NAME", "unknown"))
                    .addTag("job_status", failed > 0 ? "FAILED" : "PASSED")
                    .addField("total_tests", totalTests)
                    .addField("passed", passed)
                    .addField("failed", failed)
                    .addField("skipped", skipped)
                    .addField("duration_ms", duration)
                    .addField("pass_rate", totalTests > 0 ? (double) passed / totalTests * 100 : 0)
                    .addField("job_runtime_seconds", duration / 1000.0)
                    .addField("failure_rate", totalTests > 0 ? (double) failed / totalTests * 100 : 0)
                    .addField("total_minutes", duration / 60000.0)
                    .time(Instant.now(), WritePrecision.MS);

            writeApi.writePoint(point);
            System.out.println("Suite result written to InfluxDB Cloud: " + suiteName);

        } catch (Exception e) {
            System.err.println("Failed to write suite result to InfluxDB Cloud: " + e.getMessage());
        }
    }

    private static String getTestStatus(ITestResult result) {
        switch (result.getStatus()) {
            case ITestResult.SUCCESS:
                return "PASS";
            case ITestResult.FAILURE:
                return "FAIL";
            case ITestResult.SKIP:
                return "SKIP";
            default:
                return "UNKNOWN";
        }
    }


    private static String resolveValue(String value, String fallback) {
        if (value == null || value.trim().isEmpty() ||
            value.contains("${") || value.equals("${ENVIRONMENT}") ||
            value.equals("${COUNTRY}") || value.equals("${LOANLEVEL}")) {
            return fallback;
        }
        return value;
    }

    public static void close() {
        if (influxDBClient != null) {
            try {
                influxDBClient.close();
                System.out.println("InfluxDB Cloud connection closed");
            } catch (Exception e) {
                System.err.println("Error closing InfluxDB Cloud connection: " + e.getMessage());
            }
        }
    }
}