package config;
import com.gurock.testrail.APIException;
import com.qa.testrailmanager.TestRailManager;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utilities.credentialsUtility;
import utilities.DataProviders;

import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;

import static io.restassured.RestAssured.DEFAULT_PATH;
import static io.restassured.RestAssured.DEFAULT_URI;
import static org.hamcrest.Matchers.containsString;


public abstract class BaseConfig {

    private final String PRODUCTION="prod";
    private final String STAGING="stg";
    private final String DEVELOPMENT="dev";

    // Static instance of BaseConfig
    private static BaseConfig instance;

    protected String BearerToken;
    protected String PincodeToken;
    protected String UserId;
    protected String kyc_id;
    protected String phoneNumber;
    protected String payment_method_id;
    protected String country;
    protected String environment;
    protected String PinCode;
    protected String nationalId;
    protected String QuestionID;
    protected String Question;
    protected String otp ;
    protected   String deviceID;
    protected   String issuer;
    protected   Integer user_score;
    protected String  kochava_id;
    protected String  appsflyer;
    protected Object  installments_count;
    protected String session_id;
    protected   String platform;
    protected   String  first_repayment_date;
    /*
    protected Object max_loan_amount;
    protected Object min_loan_amount ;
    protected Object max_deposit_amount;
    protected Object min_deposit_amount;
    protected Object min_deposit_transaction_amount;
    protected Object max_deposit_transaction_amount;
    protected Object min_withdrawal_transaction_amount;

     */
    protected Integer max_loan_amount;
    protected Integer min_loan_amount;
    protected Object max_deposit_amount;
    protected Object min_deposit_amount;
    protected Object min_deposit_transaction_amount;
    protected Object max_deposit_transaction_amount;
    protected Object min_withdrawal_transaction_amount;
    protected Object daily_withdrawal_limit;
    protected String fullname;
    protected String  loanid;
    protected String  savingsid;

    protected BigDecimal repay_amount;
    protected String product_name;
    protected Object  default_repay_days;
    protected String XapiKey;
    protected String referralCode;
    protected String LoanLevelToTest;
    protected List<String> forbiddenRepayDates;
    protected  String reset_token;
    protected  String bankingPlatform_id;
    public  Logger logger;//variable for logs

    protected   TestRails ta;

    // Method to get the static instance
    public static BaseConfig getInstance() {
        return instance;
    }

    @BeforeMethod(groups= {"smoke","regression","init"})
    @Parameters({"loanlevel"})

    public void initializeContextAttributes(String loanlevel,ITestContext context) {

        // Set the static instance to the current object
        instance = this;

        LoanLevelToTest=loanlevel;
        BearerToken = (String) context.getSuite().getAttribute("BearerToken");
        PincodeToken = (String) context.getSuite().getAttribute("pincode-token");
        UserId = (String) context.getSuite().getAttribute("user_id");
        kyc_id = (String) context.getSuite().getAttribute("kyc_id");
        country = (String) context.getSuite().getAttribute("country");
        environment = (String) context.getSuite().getAttribute("environment");
        payment_method_id=(String) context.getSuite().getAttribute("payment_method_id");
        phoneNumber=(String) context.getSuite().getAttribute("phonenumber");
        PinCode=(String) context.getSuite().getAttribute("pincode");
        nationalId = (String) context.getSuite().getAttribute("national_id");
        QuestionID=(String) context.getSuite().getAttribute("selectedQuestionID");
        Question=(String) context.getSuite().getAttribute("selectedQuestion");
        otp = (String) context.getSuite().getAttribute("otp");
        deviceID = (String) context.getSuite().getAttribute("device-id");
        issuer=(String) context.getSuite().getAttribute("issuer");
        kochava_id=(String) context.getSuite().getAttribute("kochava_id");
        appsflyer=(String) context.getSuite().getAttribute("appsflyer");
        installments_count=context.getSuite().getAttribute("installments_count");
        session_id=(String) context.getSuite().getAttribute("session_id");
        platform=(String) context.getSuite().getAttribute("device_platform");
        first_repayment_date=(String) context.getSuite().getAttribute("default_repay_date");
        max_loan_amount = (Integer) context.getSuite().getAttribute("max_loan_amount");
        min_loan_amount = (Integer) context.getSuite().getAttribute("min_loan_amount");
        min_deposit_amount = context.getSuite().getAttribute("minimum_deposit_amount");
        max_deposit_amount =context.getSuite().getAttribute("maximum_deposit_amount");
        min_deposit_transaction_amount= context.getSuite().getAttribute("min_deposit_transaction_amount");
        max_deposit_transaction_amount= context.getSuite().getAttribute("max_deposit_transaction_amount");
        min_withdrawal_transaction_amount= context.getSuite().getAttribute("min_withdrawal_transaction_amount");
        daily_withdrawal_limit=context.getSuite().getAttribute("daily_withdrawal_limit");
        user_score= (Integer) context.getSuite().getAttribute("user_score");
        loanid=(String) context.getSuite().getAttribute("loanID");
        savingsid=(String) context.getSuite().getAttribute("savingsID");
        repay_amount= (BigDecimal) context.getSuite().getAttribute("repayAmount");
        product_name=(String) context.getSuite().getAttribute("product_name");
        default_repay_days=context.getSuite().getAttribute("default_repay_days");
        XapiKey=(String) context.getSuite().getAttribute("X_API_KEY");
        referralCode=(String) context.getSuite().getAttribute("referralCode");
        forbiddenRepayDates = (List<String>) context.getSuite().getAttribute("forbidden_repay_dates");
        reset_token=(String) context.getSuite().getAttribute("reset_token");
        fullname= (String) context.getSuite().getAttribute("fullName");
        bankingPlatform_id= (String) context.getSuite().getAttribute("bankingPlatformID");


// Reset phoneNumber and PinCode if usertype is "existing"
        if (!("L0".equals(LoanLevelToTest) || "wrib_BIZ".equals(LoanLevelToTest))) {

            DataProviders dataProviders = new DataProviders();
            // Get the loan levels for the country from the data provider
            Object[][] data = dataProviders.loan_levels(context);

            // Iterate through the loan levels to find the correct loan level to test
            Map<String, String> userData = null;
            for (Object[] loanData : data) {
                Map<String, String> loanLevelData = (Map<String, String>) loanData[0];

                // Check if the loan level matches the one to test
                if (LoanLevelToTest.equals(loanLevelData.get("loanLevel"))) {
                    userData = loanLevelData;
                    break; // Exit the loop once the correct loan level is found
                }
            }

            // If the user data is found for the specified loan level, extract the details
            if (userData != null) {
                phoneNumber = userData.get("phoneNumber");
                PinCode = userData.get("pincode");

            } else {
                // Handle case where the loan level is not found
                throw new IllegalArgumentException("No data found for loan level: " + LoanLevelToTest);
            }
        }


    }
    @BeforeClass(groups= {"smoke","regression","init"})
    @Parameters({"environment","country"})

    public void setup(String environment,String country, ITestContext context) {


        logger= LogManager.getLogger(this.getClass());

        Map<String, String>baseURI= credentialsUtility.baseURI();
        Map<String, String> X_API_KEY = credentialsUtility.get_Xapikey();
        String apiKey="";

        if (environment == null || environment.isEmpty()|| country==null || country.isEmpty()) {
            throw new IllegalArgumentException("Environment ormCountry parameter is not defined.");
        }
        switch (country) {
            case "gh":
                switch (environment) {
                    case DEVELOPMENT:
                        System.out.println("Ghana Development Environment");
                        RestAssured.baseURI = baseURI.get("baseURI_gh_dev");
                        apiKey= X_API_KEY.get("gh_xapi_key_dev");

                        break;
                    case STAGING:
                        System.out.println("Ghana Staging Environment");
                        RestAssured.baseURI = baseURI.get("baseURI_gh_stg");
                        apiKey= X_API_KEY.get("gh_xapi_key_stg");

                        break;
                    case PRODUCTION:
                        System.out.println("Ghana Production Environment");
                        // Add specific logic for Ghana's production environment here
                        break;
                    default:
                        System.out.println("Unknown Environment for Ghana");
                }
                break;
            case "ug":
                switch (environment) {
                    case DEVELOPMENT:
                        System.out.println("Uganda Development Environment");
                        RestAssured.baseURI = baseURI.get("baseURI_ug_dev");
                        apiKey= X_API_KEY.get("ug_xapi_key_dev");

                        break;
                    case STAGING:
                        System.out.println("Uganda Staging Environment");
                        RestAssured.baseURI = baseURI.get("baseURI_ug_stg");
                        apiKey= X_API_KEY.get("ug_xapi_key_stg");

                        break;
                    case PRODUCTION:
                        System.out.println("Uganda Production Environment");
                        // Add specific logic for Uganda's production environment here
                        break;
                    default:
                        System.out.println("Unknown Environment for Uganda");
                }
                break;

            case "zm":
                switch (environment) {
                    case DEVELOPMENT:
                        System.out.println("Zambia Development Environment");
                        RestAssured.baseURI = baseURI.get("baseURI_zm_dev");
                        apiKey= X_API_KEY.get("zm_xapi_key_dev");

                        break;
                    case STAGING:
                        System.out.println("Zambia Staging Environment");
                        RestAssured.baseURI = baseURI.get("baseURI_zm_stg");
                        apiKey= X_API_KEY.get("zm_xapi_key_stg");

                        break;
                    case PRODUCTION:
                        System.out.println("Zambia Production Environment");
                        // Add specific logic for Uganda's production environment here
                        break;
                    default:
                        System.out.println("Unknown Environment for Uganda");
                }
                break;
            default:
                System.out.println("Unknown Country");
        }

        context.getSuite().setAttribute("environment",environment);
        context.getSuite().setAttribute("country",country);
        context.getSuite().setAttribute("X_API_KEY",apiKey);

        //  initializeContextAttributes(context);
        RestAssured.requestSpecification = new RequestSpecBuilder()
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build();
        RestAssured.responseSpecification = new ResponseSpecBuilder()
                .expectHeader("CF-Cache-Status", containsString("DYNAMIC"))
                .expectHeader("Server", containsString("cloudflare"))
             //   .expectHeader("Content-Type", containsString("application/json"))
                .expectHeader("Set-Cookie", containsString("route="))
                .expectHeader("Set-Cookie", containsString("HttpOnly"))
                .expectHeader("Server", containsString("cloudflare"))
                .expectHeader("CF-RAY", containsString(""))

                //response time verification for all tests to be less than 5 seconds
               // .expectResponseTime(lessThan(10000L))
                .build();



    }


    private static final Set<String> recordedTests = new HashSet<>();
    @Parameters({"environment"})
  //  @AfterMethod(alwaysRun = true)
    public void reportToInfluxDB(ITestResult result,String environment) {
        String uniqueKey = result.getTestClass().getName() + "#" + result.getMethod().getMethodName() + "#" + result.getStartMillis();

        if (recordedTests.contains(uniqueKey)) return;
        recordedTests.add(uniqueKey);

        long duration = System.currentTimeMillis() - result.getStartMillis();
        String testName = result.getMethod().getMethodName();
        String className = result.getTestClass().getName();
        String status = switch (result.getStatus()) {
            case ITestResult.SUCCESS -> "PASS";
            case ITestResult.FAILURE -> "FAIL";
            case ITestResult.SKIP -> "SKIP";
            default -> "UNKNOWN";
        };
        // Using InfluxDB Cloud via ExtentReportManager integration
    }

        //Map<String, String> testrailKeys = getTestrailCredentials();
    Map<String, String> testrailKeys = credentialsUtility.getTestrailCredentials();

    String TEST_RAIL_ENGINE_URL=testrailKeys.get("TEST_RAIL_ENGINE_URL");//loading credentials from the property file
    String TEST_RAIL_USERNAME=    testrailKeys.get("TEST_RAIL_USERNAME");
    String TEST_RAIL_PASSWORD= testrailKeys.get("TEST_RAIL_PASSWORD");

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD) //on method level
    public @interface TestRails {
        String[] id() default "none";
    }

    @AfterMethod
    @Parameters({"TEST_RUN_ID"})
    public void addResultsToTestRail(Method method,ITestResult result,String TEST_RUN_ID) throws APIException, IOException {

        if (method.isAnnotationPresent(TestRails.class)) {
            ta = method.getAnnotation(TestRails.class);
        }
        if(result.getStatus()==ITestResult.SUCCESS) {
            TestRailManager.addResultsForTestCase(Arrays.stream(ta.id()).toList(), TestRailManager.TEST_CASE_PASS_STATUS, "",TEST_RUN_ID,TEST_RAIL_USERNAME,TEST_RAIL_PASSWORD,TEST_RAIL_ENGINE_URL);
        } else if (result.getStatus()==ITestResult.FAILURE) {

            TestRailManager.addResultsForTestCase(Arrays.stream(ta.id()).toList(),TestRailManager.TEST_CASE_Fail_STATUS,"test got failed ..." +result.getName() + " : FAILED",TEST_RUN_ID,TEST_RAIL_USERNAME,TEST_RAIL_PASSWORD,TEST_RAIL_ENGINE_URL);
        }
    }




    @AfterClass(groups= {"smoke","regression","init"})
    public void cleanup() {
        RestAssured.responseSpecification = null;
        RestAssured.baseURI = DEFAULT_URI;
        RestAssured.basePath = DEFAULT_PATH;
        System.out.println("Clearing  Variables: " );
    }

}
