package test.user_management_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import helpers.UserManagement_Helpers.survey_module_helpers;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.SkipException;
import org.testng.annotations.Test;
import payload.CreateSurveyV2_Payload;
import java.util.ArrayList;
import java.util.List;

import static utilities.CreateSurvey.*;
import static utilities.WalletNetworkHelper.generateFormattedPhoneNumber;

public class SurveyTests extends BaseConfig {

    private final Faker faker = new Faker();


    private void skiptest_survey_using_same_contact_and_alternate_phoneTests() {
        if ("zm".equalsIgnoreCase(country)) {
            throw new SkipException("Skipping test_survey_using_same_contact_and_alternate_phone for Zambia.");
        }
    }


    /**
     *Test case get a Survey using the user ID
     */
    @TestRails(id={"2487"})
    @Test(priority = 1,groups ={"regression","smoke","survey"}, dependsOnGroups = "kyc")
    public void test_get_survey(ITestContext context){

        logger.info("*** getting Survey using the user id*******");
        Response response= survey_module_helpers.GetSurvey_UserID(BearerToken,PincodeToken,UserId);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***Survey information successfully retrieved and validated ****");
        } catch (AssertionError e) {
            logger.error("test_get_survey failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }

    @TestRails(id = {"2565"})
    @Test(priority = 2, groups = {"regression","survey"}, dependsOnGroups = "kyc")
    public void test_create_survey_with_no_fields(ITestContext context) {

        // Empty payload (no surveys)
        List<CreateSurveyV2_Payload> surveys = new ArrayList<>();

        JSONArray jsonArray = createSurveyJsonArray(surveys);
        Response response = survey_module_helpers.CreateSurvey_V2(jsonArray.toString(), BearerToken, PincodeToken, UserId, context);

        try {
            Assert.assertEquals(response.getStatusCode(), 400); // Expecting a Bad Request
            logger.info("***Survey creation failed as expected with no fields provided***");
        } catch (AssertionError e) {
            logger.error("test_create_survey_with_no_fields failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }
    @TestRails(id = {"2566"})
    @Test(priority = 2, groups = {"regression","survey"}, dependsOnGroups = "kyc")
    public void test_create_survey_with_invalid_data(ITestContext context) {

        String phone_1 =  faker.name().fullName();
        String phone_2 =  faker.name().fullName();

        List<CreateSurveyV2_Payload> surveys = generate_kyc_Survey(phone_1, phone_2, country, faker);

        JSONArray jsonArray = createSurveyJsonArray(surveys);
        Response response = survey_module_helpers.CreateSurvey_V2(jsonArray.toString(), BearerToken, PincodeToken, UserId, context);
        JsonPath jsonPath = response.jsonPath();

        try {

            Assert.assertEquals(response.getStatusCode(), 422);

            logger.info("***Survey creation failed with invalid data *******");
        } catch (AssertionError e) {
            logger.error("test_create_survey_with_invalid_data failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id = {"2564"})
    @Test(priority = 2, groups = {"regression","survey"}, dependsOnGroups = "kyc")
    public void test_create_survey_with_non_required_fields_only(ITestContext context) {


        // Generate payloads with only the non-required fields
        List<CreateSurveyV2_Payload> surveys = new ArrayList<>(List.of(
                createSurveyPayload("206", 10, faker.job().title(), "NetworkSurveyTextAnswer"),
                createSurveyPayload("207", 5, String.valueOf(faker.number().numberBetween(1, 3)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("101", 22, faker.internet().emailAddress(), "NetworkSurveyTextAnswer")
        ));

        JSONArray jsonArray = createSurveyJsonArray(surveys);
        Response response = survey_module_helpers.CreateSurvey_V2(jsonArray.toString(), BearerToken, PincodeToken, UserId, context);

        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            logger.info("***Survey creation failed with non required fields***");
        } catch (AssertionError e) {
            logger.error("test_create_survey_with_non_required_fields_only failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id = {"2567"})
    @Test(enabled = false, priority = 2, groups = {"regression","survey"}, dependsOnGroups = "kyc")
    public void test_create_survey_with_duplicated_fields(ITestContext context) {


        String phone_1 = generateFormattedPhoneNumber(country,faker);
        String phone_2 = generateFormattedPhoneNumber(country,faker);

        List<CreateSurveyV2_Payload> surveys = generate_kyc_Survey(phone_1, phone_2, country, faker);
        surveys.add(createSurveyPayload("108", 37, String.valueOf(faker.number().numberBetween(1, 2)), "NetworkSurveyRadioAnswer"));

        JSONArray jsonArray = createSurveyJsonArray(surveys);
        Response response = survey_module_helpers.CreateSurvey_V2(jsonArray.toString(), BearerToken, PincodeToken, UserId, context);

        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            logger.info("***Survey creation failed with duplicate fields***");
        } catch (AssertionError e) {
            logger.error("test_create_survey_with_duplicated_fields failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }



    /**
     * Test case to create Survey using the same number for both contact and alternate phone numbers
     */

    @TestRails(id = {"2541"})
    @Test(priority = 2, groups = {"regression", "smoke","survey"}, dependsOnGroups = "kyc")
    public void test_survey_using_same_contact_and_alternate_phone(ITestContext context) {
        skiptest_survey_using_same_contact_and_alternate_phoneTests();

        String phone_1 = generateFormattedPhoneNumber(country,faker);
        String phone_2 = phone_1;

        List<CreateSurveyV2_Payload> surveys = generate_kyc_Survey(phone_1, phone_2, country, faker);

        JSONArray jsonArray = createSurveyJsonArray(surveys);
        Response response = survey_module_helpers.CreateSurvey_V2(jsonArray.toString(), BearerToken, PincodeToken, UserId, context);
        JsonPath jsonPath = response.jsonPath();

        try {

            Assert.assertEquals(response.getStatusCode(), 422);

            // Common assertions
            Assert.assertEquals(jsonPath.getString("details"), "Contact phone is alternate phone number", "Details do not match!");
            Assert.assertEquals(jsonPath.getInt("error_code"), 1108, "Error code does not match!");

            logger.info("***Survey creation failed as contact numbers cannot be same as alternate numbers*******");
        } catch (AssertionError e) {
            logger.error("test_survey_using_same_contact_and_alternate_phone failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id = {"2563"})
    @Test( priority = 3, groups = {"regression", "smoke","survey"}, dependsOnGroups = "kyc")
    public void test_create_survey_with_required_fields_only(ITestContext context) {

        String phone_1 = generateFormattedPhoneNumber(country, faker);
        String phone_2 = generateFormattedPhoneNumber(country, faker);

        // Generate the initial list of survey payloads
        List<CreateSurveyV2_Payload> surveys = generate_kyc_Survey(phone_1, phone_2, country, faker);

        // Specify the question IDs to remove
        List<String> questionIdsToRemove = List.of("206","208","101");

        // Filter the survey payloads
        List<CreateSurveyV2_Payload> filteredSurveys = filterSurveyPayloadsByQuestionIds(surveys, questionIdsToRemove);

        // Convert the filtered surveys to JSON array
        JSONArray jsonArray = createSurveyJsonArray(filteredSurveys);
        Response response = survey_module_helpers.CreateSurvey_V2(jsonArray.toString(), BearerToken, PincodeToken, UserId, context);


        try {
            Assert.assertEquals(response.getStatusCode(), 202);
            logger.info("***Survey successfully created with required fields only***");
        } catch (AssertionError e) {
            logger.error("test_create_survey_with_required_fields_only failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    /**
     * Test case to successfully create a new Survey using the V2 endpoint.
     */

    @TestRails(id = {"2489"})
    @Test(priority = 4, groups = {"regression", "smoke", "survey"}, dependsOnGroups = "kyc")
    public void test_create_new_survey(ITestContext context) {

        String phone_1 = generateFormattedPhoneNumber(country,faker);
        String phone_2 = generateFormattedPhoneNumber(country,faker);

        List<CreateSurveyV2_Payload> surveys = generate_kyc_Survey(phone_1, phone_2, country, faker);

        JSONArray jsonArray = createSurveyJsonArray(surveys);
        Response response = survey_module_helpers.CreateSurvey_V2(jsonArray.toString(), BearerToken, PincodeToken, UserId, context);

        try {

            Assert.assertEquals(response.getStatusCode(),202);

            logger.info("***Survey successfully created and validated ***");
        } catch (AssertionError e) {
            logger.error("test_create_new_survey failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

}
