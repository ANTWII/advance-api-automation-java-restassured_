package test.user_management_service;

import config.BaseConfig;
import helpers.UserManagement_Helpers.score_module_helpers;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.io.File;
import java.util.Map;

import static utilities.GetFileForDocumentCategory.*;

public class ScoreTests  extends BaseConfig {

    // Helper method to check the loan level and throw SkipException if necessary
    private void skipCreatescoredocumentsTests() {
        if ("zm".equalsIgnoreCase(country)) {
            throw new SkipException("Skipping test_create_valid_score_documents for Zambia.");
        }
    }



    /**
     * Data Provider for valid document categories.
     */
    @DataProvider(name = "valid_document_category")
    public Object[][] valid_document_category() {
        return new Object[][]{
                {Map.of("doctype", "MTN")},
                {Map.of("doctype", "AIRTEL")},
                {Map.of("doctype", "POE")},
                {Map.of("doctype", "POA")},
                {Map.of("doctype", "BS")}
        };
    }


    /**
     *Test case get Score state using the user ID
     * this test case will run 4 times , invocationCount set to 4
     */


    @TestRails(id={"2520","2607"})
    @Test(priority = 2,groups ={"regression","smoke","score"}, dependsOnMethods = "test_create_new_survey")
    public void test_get_score_state(ITestContext context){

        Response response= score_module_helpers.GetScoreState(context,BearerToken,PincodeToken,UserId);

        Assert.assertEquals(response.getStatusCode(), 200, "Unexpected status code");

        String userScore = response.jsonPath().getString("user_score");

// Poll for user score with exponential backoff and fresh API calls
        for (int wait = 1, elapsed = 0; elapsed < 100 && (userScore == null || userScore.isEmpty() || "null".equals(userScore)); elapsed += wait, wait = Math.min(wait * 2, 10)) {
            try {
                Thread.sleep(wait * 1000);
                response = score_module_helpers.GetScoreState(context,BearerToken,PincodeToken,UserId);
                userScore = response.jsonPath().getString("user_score");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }


        try {
            Assert.assertTrue(userScore != null && !userScore.isEmpty() && !"null".equals(userScore),
                    "🔴 Score Generation Failed - Expected valid user_score within 3 minutes but received: " + (userScore == null ? "null" : "'" + userScore + "'"));

            Assert.assertEquals(response.getStatusCode(),200);

            // Schema validation
            response.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("getKyc_scorestateSchema.json"));
            logger.info("***Score State information successfully retrieved and validated ****");
        } catch (AssertionError e) {
            logger.error("test_get_score_state failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    /**
     * Test case to create valid score documents.
     */
    @TestRails(id = {"2548"})
    @Test(priority = 4, groups = {"regression", "smoke", "score"}, dataProvider = "valid_document_category", dependsOnMethods = "test_get_score_state")
    public void test_create_score_using_valid_score_documents(ITestContext context, Map<String, String> data) {
      //  skipCreatescoredocumentsTests();

        String documentCategory = data.get("doctype");

        if ("GH".equalsIgnoreCase(country) && ("AIRTEL".equals(documentCategory))||("zm".equalsIgnoreCase(country) && ("MTN".equals(documentCategory)))) {
            logger.info("Skipping test_create_valid_score_documents for Airtel document type in GH.");
            throw new SkipException("Skipping test for airtel document type in GH.");
        }


        File fileToUpload = getFileForDocumentCategory(documentCategory,country);

        Response response = score_module_helpers.UpdateScoreDocuments(BearerToken, PincodeToken, UserId, documentCategory, fileToUpload);
        Response getscoreresponse= score_module_helpers.GetScoreState(context,BearerToken,PincodeToken,UserId);


        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            logger.info("*** " + documentCategory.toUpperCase() + " score documents successfully updated and validated ***");
        } catch (AssertionError e) {
            logger.error("Test test_create_valid_score_documents failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }



    /**
     * Test case to handle too_many_files invalid document categories.
     */
    @TestRails(id = {"2629"})
    @Test(priority = 3, groups = {"regression","score"},dataProvider = "valid_document_category", dependsOnMethods = "test_create_new_survey")

    public void test_create_score_using_invalid_score_too_many_files(ITestContext context, Map<String, String> data) {
       // skipCreatescoredocumentsTests();

        String documentName = data.get("doctype");
        String documentType ="too_many_files";

        if ("GH".equalsIgnoreCase(country) && ("AIRTEL".equals(documentName))||("zm".equalsIgnoreCase(country) && ("MTN".equals(documentName)))) {
            logger.info("Skipping test_create_valid_score_documents for  Airtel document type in GH.");
            throw new SkipException("Skipping test for airtel document type in GH.");
        }



        File fileToUpload = get_invalid_score_Documents(country,documentType);
        Response response = score_module_helpers.UpdateScoreDocuments(BearerToken, PincodeToken, UserId, documentName, fileToUpload);
        Response getscoreresponse= score_module_helpers.GetScoreState(context,BearerToken,PincodeToken,UserId);

        // Parse JSON response
        JsonPath jsonPath = response.jsonPath();

        try {
            SoftAssert sa = new SoftAssert();
            Assert.assertEquals(response.getStatusCode(), 400, "⚠️ ***Unexpected document status for :*** *%s* ⚠️".formatted(documentType));
            sa.assertEquals(jsonPath.getString("details"), "Too many pages were loaded, only 2 pages are supported in total");
            sa.assertEquals(jsonPath.getString("error_code"), "1053");
            sa.assertAll();

            logger.info("*** " + documentName + " score document creation failed as expected ***");
        } catch (AssertionError e) {
            logger.error("Test test_create_invalid_score_too_many_files failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    /**
     * Test case to handle no_docs.zip invalid document categories.
     */
    @TestRails(id = {"2628"})
    @Test(priority = 3, groups = {"regression","score"},dataProvider = "valid_document_category", dependsOnMethods = "test_create_new_survey")

    public void test_create_score_using_invalid_score_no_docs(ITestContext context, Map<String, String> data) {
       // skipCreatescoredocumentsTests();

        String documentName = data.get("doctype");
        String documentType ="no_docs";

        if ("GH".equalsIgnoreCase(country) && ("AIRTEL".equals(documentName))||("zm".equalsIgnoreCase(country) && ("MTN".equals(documentName)))) {
            logger.info("Skipping test_create_valid_score_documents for BS and Airtel document type in GH.");
            throw new SkipException("Skipping test for BS document type in GH.");
        }

        File fileToUpload = get_invalid_score_Documents(country,documentType);
        Response response = score_module_helpers.UpdateScoreDocuments(BearerToken, PincodeToken, UserId, documentName, fileToUpload);
        Response getscoreresponse= score_module_helpers.GetScoreState(context,BearerToken,PincodeToken,UserId);

        // Parse JSON response
        JsonPath jsonPath = response.jsonPath();

        try {
            SoftAssert sa = new SoftAssert();
            Assert.assertEquals(response.getStatusCode(), 400, "⚠️ ***Unexpected document status for :*** *%s* ⚠️".formatted(documentType));
            sa.assertEquals(jsonPath.getString("details"), "File signature does not match its extension");
            sa.assertEquals(jsonPath.getString("error_code"), "1055");
            sa.assertAll();

            logger.info("*** " + documentName + " score document creation failed as expected ***");
        } catch (AssertionError e) {
            logger.error("Test test_create_invalid_score_no_docs failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    /**
     * Test case to handle no_docs.zip invalid document categories.
     */
    @TestRails(id = {"2627"})
    @Test(priority = 3, groups = {"regression","score"},dataProvider = "valid_document_category", dependsOnMethods = "test_create_new_survey")

    public void test_create_score_using_invalid_not_a_zip_lol(ITestContext context, Map<String, String> data) {
      //  skipCreatescoredocumentsTests();

        String documentName = data.get("doctype");
        String documentType ="not_a_zip_lol";

        if ("GH".equalsIgnoreCase(country) && ("AIRTEL".equals(documentName))||("zm".equalsIgnoreCase(country) && ("MTN".equals(documentName)))) {
            logger.info("Skipping test_create_valid_score_documents for BS and Airtel document type in GH.");
            throw new SkipException("Skipping test for BS document type in GH.");
        }

        File fileToUpload = get_invalid_score_Documents(country,documentType);
        Response response = score_module_helpers.UpdateScoreDocuments(BearerToken, PincodeToken, UserId, documentName, fileToUpload);
        Response getscoreresponse= score_module_helpers.GetScoreState(context,BearerToken,PincodeToken,UserId);

        // Parse JSON response
        JsonPath jsonPath = response.jsonPath();

        try {
            SoftAssert sa = new SoftAssert();
            Assert.assertEquals(response.getStatusCode(), 400, "⚠️ ***Unexpected document status for :*** *%s* ⚠️".formatted(documentType));
            sa.assertEquals(jsonPath.getString("details"), "could not extract document archive");
            sa.assertEquals(jsonPath.getString("error_code"), "1054");
            sa.assertAll();

            logger.info("*** " + documentName + " score document creation failed as expected ***");
        } catch (AssertionError e) {
            logger.error("Test test_create_invalid_not_a_zip_lol failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    /**
     * Test case to handle largeFileSize invalid document categories.
     */
    @TestRails(id = {"2626"})
    @Test(priority = 3, groups = {"regression","score"},dataProvider = "valid_document_category", dependsOnMethods = "test_create_new_survey")

    public void test_create_score_using_invalid_largeFileSize(ITestContext context, Map<String, String> data) {
       // skipCreatescoredocumentsTests();

        String documentName = data.get("doctype");
        String documentType ="largeFileSize";

        if ("GH".equalsIgnoreCase(country) && ("AIRTEL".equals(documentName))||("zm".equalsIgnoreCase(country) && ("MTN".equals(documentName)))) {
            logger.info("Skipping test_create_valid_score_documents for BS and Airtel document type in GH.");
            throw new SkipException("Skipping test for BS document type in GH.");
        }

        File fileToUpload = get_invalid_score_Documents(country,documentType);
        Response response = score_module_helpers.UpdateScoreDocuments(BearerToken, PincodeToken, UserId, documentName, fileToUpload);
        Response getscoreresponse= score_module_helpers.GetScoreState(context,BearerToken,PincodeToken,UserId);

        // Parse JSON response
        JsonPath jsonPath = response.jsonPath();

        try {
            SoftAssert sa = new SoftAssert();
            Assert.assertEquals(response.getStatusCode(), 400, "⚠️ ***Unexpected document status for :*** *%s* ⚠️".formatted(documentType));
            sa.assertEquals(jsonPath.getString("details"), "one or more of the uploaded document size is larger than supported");
            sa.assertEquals(jsonPath.getString("error_code"), "1052");
            sa.assertAll();

            logger.info("*** " + documentName + " score document creation failed as expected ***");
        } catch (AssertionError e) {
            logger.error("Test test_create_invalid_largeFileSize failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }





}
