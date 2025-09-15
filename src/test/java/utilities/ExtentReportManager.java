package utilities;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ExtentReportManager implements ITestListener {

    private static ExtentSparkReporter sparkReporter;  // make it static
    private static ExtentReports extentReports;        // make it static
    private ExtentTest extentTest;
    
    // InfluxDB integration fields
    private static String environment;
    private static String country;
    private static String loanLevel;
    private static String testProfile;
    
    // Suite-level counters
    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;
    private static int skippedTests = 0;
    private static long suiteStartTime = 0;

    @Override
    public void onStart(ITestContext context) {
        if (extentReports == null) {  // initialize only if it's null
            // Set the report name with a timestamp
            String timeStamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());
            String reportName = "wrib_API_Test_Report_" + timeStamp + ".html";

            // Initialize the Spark Reporter and specify the location for report storage
            sparkReporter = new ExtentSparkReporter("./reports/" + reportName);
            sparkReporter.config().setDocumentTitle("wrib Ghana API Automation Report");
            sparkReporter.config().setReportName("wrib MONEY APIs");
            sparkReporter.config().setTheme(Theme.DARK);

            // Initialize ExtentReports and attach the SparkReporter
            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);

            // Set system info for the report
            extentReports.setSystemInfo("Application", "wrib MONEY APIs");
            extentReports.setSystemInfo("Operating System", System.getProperty("os.name"));
            extentReports.setSystemInfo("User Name", System.getProperty("user.name"));
            extentReports.setSystemInfo("Environment", "Staging");
            extentReports.setSystemInfo("User", "Williams");
        }
        
        // Capture test parameters for InfluxDB with fallbacks
        environment = resolveParameter(context.getCurrentXmlTest().getParameter("environment"), 
                                     System.getProperty("environment", "unknown"));
        country = resolveParameter(context.getCurrentXmlTest().getParameter("country"), 
                                 System.getProperty("country", "unknown"));
        loanLevel = resolveParameter(context.getCurrentXmlTest().getParameter("loanlevel"), 
                                   System.getProperty("loanlevel", "unknown"));
        testProfile = System.getProperty("test.profile", "master");
        
        suiteStartTime = System.currentTimeMillis();
        totalTests = 0;
        passedTests = 0;
        failedTests = 0;
        skippedTests = 0;
    }

    @Override
    public void onTestStart(ITestResult result) {
        // Create test case entry in the report
        extentTest = extentReports.createTest(result.getMethod().getMethodName());
        totalTests++;
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        // Log test success
        extentTest.assignCategory(result.getMethod().getGroups());
        extentTest.log(Status.PASS, "Test Passed: " + result.getMethod().getMethodName());
        passedTests++;
        
        // Send to InfluxDB
        InfluxDBCloudReporter.writeTestResult(result, environment, country, loanLevel, testProfile);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        // Log test failure with the exception message
        extentTest.assignCategory(result.getMethod().getGroups());
        extentTest.log(Status.FAIL, "Test Failed: " + result.getMethod().getMethodName());
        extentTest.log(Status.FAIL, result.getThrowable());
        failedTests++;
        
        // Send to InfluxDB
        InfluxDBCloudReporter.writeTestResult(result, environment, country, loanLevel, testProfile);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        // Log skipped test with the reason
        extentTest.assignCategory(result.getMethod().getGroups());
        extentTest.log(Status.SKIP, "Test Skipped: " + result.getMethod().getMethodName());
        extentTest.log(Status.SKIP, result.getThrowable());
        skippedTests++;
        
        // Send to InfluxDB
        InfluxDBCloudReporter.writeTestResult(result, environment, country, loanLevel, testProfile);
    }

    @Override
    public void onFinish(ITestContext context) {
        // Only flush the report once after all tests finish
        if (extentReports != null) {
            extentReports.flush();
        }
        
        // Send suite summary to InfluxDB
        long suiteDuration = System.currentTimeMillis() - suiteStartTime;
        InfluxDBCloudReporter.writeSuiteResult(
            context.getSuite().getName(),
            totalTests,
            passedTests,
            failedTests,
            skippedTests,
            suiteDuration,
            environment,
            country,
            loanLevel,
            testProfile
        );
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // Optional
    }

    @Override
    public void onTestFailedWithTimeout(ITestResult result) {
        // Optional
    }
    
    /**
     * Resolves parameter values, handling unresolved variables like ${ENVIRONMENT}
     */
    private static String resolveParameter(String xmlValue, String systemPropertyValue) {
        // If XML parameter is null, empty, or contains unresolved variables, use system property
        if (xmlValue == null || xmlValue.trim().isEmpty() || 
            xmlValue.contains("${") || xmlValue.equals("${ENVIRONMENT}") || 
            xmlValue.equals("${COUNTRY}") || xmlValue.equals("${LOANLEVEL}")) {
            return systemPropertyValue;
        }
        return xmlValue;
    }
}
