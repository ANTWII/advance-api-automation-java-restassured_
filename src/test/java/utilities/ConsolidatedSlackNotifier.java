package utilities;
import org.testng.IExecutionListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ConsolidatedSlackNotifier implements ITestListener, IExecutionListener {
    private final List<String> failedTests = new ArrayList<>();

    @Override
    public void onTestFailure(ITestResult result) {
        String errorMessage = result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown error";
        failedTests.add(result.getName() + " — " + errorMessage);
    }

    @Override
    public void onExecutionFinish() {
        if (!failedTests.isEmpty()) {
            sendConsolidatedNotification();
        }
    }

    private void sendConsolidatedNotification() {
        String environment = System.getProperty("environment", "UNKNOWN");
        String country = System.getProperty("country", "UNKNOWN");
        String loanLevel = System.getProperty("loanlevel", "UNKNOWN");
        String ciRunUrl = System.getenv("GITHUB_RUN_URL");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
        String formattedTimestamp = ZonedDateTime.now().format(formatter);

        StringBuilder slackMessage = new StringBuilder();
        slackMessage.append(":mechanic:* AUTOMATION FAILURE REPORT* \n")
                .append("================================\n")
                .append("*:earth_africa: Country*: `").append(country).append("`\n")
                .append("*:factory: Environment*: `").append(environment).append("`\n")
                .append("*:moneybag: Loan Level*: `").append(loanLevel).append("`\n")
                .append(":calendar: *Timestamp*: ").append(formattedTimestamp).append("\n\n")
                .append("*:bar_chart: Test Summary*\n")
                .append("----------------------------------------\n")
                .append(":x: *Status*: FAILED\n")
                .append(":hammer_and_wrench: *Failed Tests*: `").append(failedTests.size()).append("`\n");

        if (ciRunUrl != null) {
            slackMessage.append(":link: *Details*: <").append(ciRunUrl).append("|View Full Report>\n\n");
        }

        slackMessage.append(":microscope: *FAILURE ANALYSIS*\n")
                .append("----------------------------------------\n");

        int counter = 1;
        for (String test : failedTests) {
            String[] parts = test.split(" — ", 2);
            slackMessage.append("\n").append(counter).append(". *Test*: `").append(parts[0]).append("`\n")
                    .append("   ::pushpin:: *Error*: ").append(parts.length > 1 ? parts[1] : "No details.").append("\n");
            counter++;
        }

        slackMessage.append("\n:exclamation: *PRIORITY*: ");
        slackMessage.append(failedTests.size() > 3 ?
                ":red_circle: HIGH (Multiple critical failures)" :
                ":large_orange_diamond: MEDIUM (Needs investigation)");
        slackMessage.append("\n══════════════════════════════════════\n");

        sendSlackNotification(slackMessage.toString());
    }

    private void sendSlackNotification(String message) {
        try {
            String webhookUrl = System.getenv("SLACK_WEBHOOK_URL");
            if (webhookUrl == null || webhookUrl.isEmpty()) return;

            URL url = new URL(webhookUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setDoOutput(true);
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");

            String payload = "{\"text\": \"" + message.replace("\"", "\\\"").replace("\n", "\\n") + "\"}";

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            conn.getResponseCode();
            conn.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Other required methods with empty implementations
    @Override public void onExecutionStart() {}
    @Override public void onTestStart(ITestResult result) {}
    @Override public void onTestSuccess(ITestResult result) {}
    @Override public void onTestSkipped(ITestResult result) {}
    @Override public void onTestFailedButWithinSuccessPercentage(ITestResult result) {}
    @Override public void onStart(ITestContext context) {}
    @Override public void onFinish(ITestContext context) {}
}