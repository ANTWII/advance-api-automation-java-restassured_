package test.user_management_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import helpers.UserManagement_Helpers.kyb_modules_helpers;

import helpers.UserManagement_Helpers.users_module_helpers;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.SkipException;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;
import payload.CreateSurveyV2_Payload;

import java.io.File;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.FileAssert.fail;
import static utilities.CreateSurvey.*;
import static utilities.GetFileForDocumentCategory.*;
import static utilities.WalletNetworkHelper.generateFormattedPhoneNumber;

public class KybTests extends BaseConfig {

    private final Faker faker = new Faker();


    // Helper method to check the loan level and throw SkipException if necessary
    private void skipPersonalLoanTests() {
        if (!"wrib_BIZ".equalsIgnoreCase(LoanLevelToTest)) {
            throw new SkipException("Skipping KybTests because loan_let is not wribbiz.");
        }
    }




    /**
     * Data Provider for valid document categories per country.
     */
    @DataProvider(name = "valid_document_name")
    public Object[][] valid_document_name(ITestContext context) {
        String country = (String) context.getSuite().getAttribute("country");

        // Document types for Ghana (GH)
        List<Map<String, String>> ghDocuments = List.of(
                Map.of("doctype", "mtn_statement"),
                Map.of("doctype", "certificate_of_registration"),
                Map.of("doctype", "operating_permit"),
                Map.of("doctype", "district_assembly_certificate"),
                Map.of("doctype", "form_a"),
                Map.of("doctype", "receipt_for_permit"),
                Map.of("doctype", "property_rate"),
                Map.of("doctype", "business_utility_bill"),
                Map.of("doctype", "gra_vat_certificate"),
                Map.of("doctype", "tin_certificate"),
                Map.of("doctype", "ama_stickers"),
                Map.of("doctype", "ride_hailing_app_profile"),
                Map.of("doctype", "fda_certificate"),
                Map.of("doctype", "rent_receipt"),
                Map.of("doctype", "business_vocation_certificate"),
                Map.of("doctype", "social_media_accounts_or_catalogs"),
                Map.of("doctype", "sales_receipt_or_invoice"),
                Map.of("doctype", "purchase_receipt_or_invoice"),
                Map.of("doctype", "pictures_of_the_business")
        );

        // Document types for Uganda (UG)
        List<Map<String, String>> ugDocuments = List.of(
               // Map.of("doctype", "mtn_statement"),
               Map.of("doctype", "financial_document"),
                Map.of("doctype", "trade_license"),
                Map.of("doctype", "business_registration_form"),
                Map.of("doctype", "market_letter"),
                Map.of("doctype", "certificate_of_registration"),
                Map.of("doctype", "operating_permit"),
                Map.of("doctype", "receipt_for_permit"),
                Map.of("doctype", "property_rate"),
                Map.of("doctype", "business_utility_bill"),
                Map.of("doctype", "receipt_for_trade_license"),
                Map.of("doctype", "tin_certificate"),
                Map.of("doctype", "ama_stickers"),
                Map.of("doctype", "rent_receipt"),
                Map.of("doctype", "sales_receipt_or_invoice"),
                Map.of("doctype", "purchase_receipt_or_invoice"),
                Map.of("doctype", "pictures_of_the_business")
        );

        List<Map<String, String>> selectedDocs;

        if ("gh".equalsIgnoreCase(country)) {
            selectedDocs = ghDocuments;
        } else if ("ug".equalsIgnoreCase(country)) {
            selectedDocs = ugDocuments;
        } else {
            throw new IllegalArgumentException("Invalid country: " + country);
        }

        return selectedDocs.stream()
                .map(doc -> new Object[]{doc})
                .toArray(Object[][]::new);
    }



    @DataProvider(name = "telco_documents")
    public Object[][] telco_documents(ITestContext context) {
        String country = (String) context.getSuite().getAttribute("country");

        if ("gh".equalsIgnoreCase(country)) {
            return new Object[][] {
                    {Map.of("doctype", "mtn_statement")}
            };
        } else if ("ug".equalsIgnoreCase(country)) {
            return new Object[][] {
                   // {Map.of("doctype", "mtn_statement")},
                    {Map.of("doctype", "financial_document")}
            };
        }
        throw new IllegalArgumentException("Invalid country: " + country);
    }

    /**
     * Test case get KYB Survey using the user ID
     */
    @BaseConfig.TestRails(id = {"2591"})
    @Test(priority = 1, groups = {"regression", "smoke","kyb"}, dependsOnGroups = "paymentmethod")
    public void test_get_kyb_survey(ITestContext context) {

        skipPersonalLoanTests();

        logger.info("*** getting Survey using the user id*******");
        Response response = kyb_modules_helpers.GetKybSurvey(BearerToken, PincodeToken, UserId);

        try {
            assertEquals(response.getStatusCode(), 200);
            logger.info("***Survey information successfully retrieved and validated ****");
        } catch (AssertionError e) {
            logger.error("test_get_survey failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }


    /**
     * Test case to successfully create a new Survey using the V2 endpoint.
     */

    @TestRails(id = {"2592"})
    @Test(priority = 3, groups = {"regression", "smoke", "kyb"}, dependsOnGroups = "paymentmethod")
    public void test_create_new_kyb_survey(ITestContext context) {

        skipPersonalLoanTests();

        String phone_1 = generateFormattedPhoneNumber(country, faker);

        List<CreateSurveyV2_Payload> surveys = generate_kyb_Survey(phone_1, country);

        JSONArray surveyResponses = createSurveyJsonArray(surveys);
/*
        // Check if the country is "gh"
        if ("gh".equalsIgnoreCase(country)) {
            // Extract the last digit of the bankingPlatform_id
            int lastDigit = Character.getNumericValue(bankingPlatform_id.charAt(bankingPlatform_id.length() - 1));

            // Check if the last digit is 0 or an even number
            if (lastDigit % 2 != 0) {
                // Iterate through the surveyResponses and remove entries with question_id "1013" or "1014"
                for (int i = surveyResponses.length() - 1; i >= 0; i--) {
                    JSONObject response = surveyResponses.getJSONObject(i);
                    String questionId = response.getString("question_id");
                    if ("1013".equals(questionId) || "1014".equals(questionId)) {
                        surveyResponses.remove(i);
                    }
                }
            }
        }

 */

        Response response = kyb_modules_helpers.CreateKybSurvey(surveyResponses.toString(), BearerToken, PincodeToken, UserId, context);

        try {
            assertEquals(response.getStatusCode(), 201);
            logger.info("***KYB Survey successfully created and validated ***");
        } catch (AssertionError e) {
            logger.error("test_create_new_kyb_survey failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    /**
     * Test case to handle document status validation for MTN and Airtel statements with Name not matching KYC
     *
     */
    @TestRails(id = {""})
    @Test(priority = 3, groups = {"regression","kyb"}, dataProvider = "telco_documents", dependsOnMethods = "test_create_new_kyb_survey")
    public void test_submit_kyb_with_mtn_and_airtel_user_name_mismatch(ITestContext context, Map<String, String> data) throws InterruptedException {
        skipPersonalLoanTests();

        String documentName = data.get("doctype");

        int pageNumber = 1;
        File fileToUpload = getkybinvalidDocuments(country,documentName);


        // Step 1: Submit the document
        Response response = kyb_modules_helpers.CreateSubmitKybScoreDocuments(BearerToken, PincodeToken, UserId, pageNumber, documentName, fileToUpload);
        JsonPath kybjsonPath = response.jsonPath();
        assertEquals(response.getStatusCode(), 200, "⚠️ ***unable to uploads :*** *%s* ⚠️".formatted(documentName));




        // Step 2: Fetch document status
        String status = null;
        String expectedStatus="REJECTED";
        Response getScoreResponse = kyb_modules_helpers.GetKybScoreDocuments(BearerToken, PincodeToken, UserId);

        if (getScoreResponse.getStatusCode() == 200) {
            JSONArray documents = new JSONObject(getScoreResponse.getBody().asString()).getJSONArray("documents");

            for (int i = 0; i < documents.length(); i++) {
                JSONObject document = documents.getJSONObject(i);
                if (documentName.equalsIgnoreCase(document.getString("document_name"))) {
                    status = document.getString("status");
                    break;
                }
            }
        }


        try {
            // Step 3: Validate the result
            SoftAssert sa = new SoftAssert();
            sa.assertNotNull(status, "Document status is null.");
            sa.assertEquals(status, expectedStatus, "⚠️ ***Unexpected document status for :*** *%s* ⚠️".formatted(documentName));
            sa.assertAll();
            logger.info("*** {} INVALID Files KYB documents NOT submitted and validated as {} ***", documentName.toUpperCase(), status);
        } catch (AssertionError e) {
            logger.error("test_submit_kyb_with_mtn_and_airtel_user_name_mismatch failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }



    /**
     * Test case to handle document status validation for exceeding maximum PDF pages.
     * this test case has been disabled due to bug :ENG-3505
     *
     */
    @TestRails(id = {"2604"})
    @Test(enabled = true, priority = 3, groups = {"regression","kyb"}, dataProvider = "valid_document_name", dependsOnMethods = "test_create_new_kyb_survey")
    public void test_submit__kyb_with_invalidFileFormats(ITestContext context, Map<String, String> data) throws InterruptedException {
        skipPersonalLoanTests();

        String documentName = data.get("doctype");
        String documentType ="invalidImageFormat";

        int pageNumber = 1;
        File fileToUpload = getkybinvalidDocuments(country,documentType);

        // Step 1: Submit the document
        Response response = kyb_modules_helpers.CreateSubmitKybScoreDocuments(BearerToken, PincodeToken, UserId, pageNumber, documentName, fileToUpload);
        JsonPath kybjsonPath = response.jsonPath();
        assertEquals(response.getStatusCode(), 400, "⚠️ ***Invalid uploads of:*** *%s* ⚠️".formatted(documentName));


        assertEquals(kybjsonPath.getString("details"), "wrib biz document invalid type", "invalid document with more than 20 pages passed for wribbiz.");


        // Step 2: Fetch document status
        String status = null;
        String expectedStatus="UPLOAD_AVAILABLE";
        Response getScoreResponse = kyb_modules_helpers.GetKybScoreDocuments(BearerToken, PincodeToken, UserId);

        if (getScoreResponse.getStatusCode() == 200) {
            JSONArray documents = new JSONObject(getScoreResponse.getBody().asString()).getJSONArray("documents");

            for (int i = 0; i < documents.length(); i++) {
                JSONObject document = documents.getJSONObject(i);
                if (documentName.equalsIgnoreCase(document.getString("document_name"))) {
                    status = document.getString("status");
                    break;
                }
            }
        }


        try {
            // Step 3: Validate the result
            SoftAssert sa = new SoftAssert();
            sa.assertNotNull(status, "Document status is null.");
            sa.assertEquals(status, expectedStatus, "⚠️ ***Unexpected document status for :*** *%s* ⚠️".formatted(documentName));
            sa.assertAll();
            logger.info("*** {} INVALID Files KYB documents NOT submitted and validated as {} ***", documentName.toUpperCase(), status);
        } catch (AssertionError e) {
            logger.error("test_submit__kyb_with_invalidFileFormats failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }


    /**
     * Test case to handle document status validation for exceeding maximum PDF pages.
     */
    @TestRails(id = {"2600"})
    @Test( priority = 3, groups = {"regression","kyb"}, dataProvider = "valid_document_name", dependsOnMethods = "test_create_new_kyb_survey")
    public void test_submit__kyb_exceeding_max_pdf_pages(ITestContext context, Map<String, String> data) throws InterruptedException {
        skipPersonalLoanTests();

        if (!"wrib_BIZ".equalsIgnoreCase(LoanLevelToTest)) {
            throw new SkipException("Skipping KybTests because loan_let is not wribbiz.");
        }

        String documentName = data.get("doctype");
        String documentType ="maxnumberPages-"+country;

        int pageNumber = 1;
        File fileToUpload = getkybinvalidDocuments(country,documentType);

        // Step 1: Submit the document
        Response response = kyb_modules_helpers.CreateSubmitKybScoreDocuments(BearerToken, PincodeToken, UserId, pageNumber, documentName, fileToUpload);
        JsonPath kybjsonPath = response.jsonPath();
        assertEquals(response.getStatusCode(), 400, "⚠️ ***Invalid uploads of:*** *%s* ⚠️".formatted(documentName));

        assertEquals(kybjsonPath.getString("details"), "wrib Biz document number of pages is greater than the maximum allowed", "invalid document with more than 20 pages passed for wribbiz.");


        // Step 2: Fetch document status
        String status = null;
        String expectedStatus="UPLOAD_AVAILABLE";
            Response getScoreResponse = kyb_modules_helpers.GetKybScoreDocuments(BearerToken, PincodeToken, UserId);

            if (getScoreResponse.getStatusCode() == 200) {
                JSONArray documents = new JSONObject(getScoreResponse.getBody().asString()).getJSONArray("documents");

                for (int i = 0; i < documents.length(); i++) {
                    JSONObject document = documents.getJSONObject(i);
                    if (documentName.equalsIgnoreCase(document.getString("document_name"))) {
                        status = document.getString("status");
                     break;
                    }
                }
            }


        try {
            // Step 3: Validate the result
            SoftAssert sa = new SoftAssert();
            sa.assertNotNull(status, "Document status is null.");
            sa.assertEquals(status, expectedStatus, "⚠️ ***Unexpected document status for :*** *%s* ⚠️".formatted(documentName));

            sa.assertAll();
            logger.info("*** {} INVALID KYB documents NOT submitted and validated as {} ***", documentName.toUpperCase(), status);
        } catch (AssertionError e) {

            logger.error("test_submit_kyb_exceeding_max_pdf_pages failed. Document: {} | Response: {}",
                    documentName.toUpperCase(), response.getBody().asPrettyString());

            throw e;
        }


    }

    /**
     * Test case to handle document status validation for exceeding maximum PDF pages.
     * this test case has been disabled due to bug :ENG-3506
     */
    @TestRails(id = {"2599"})
    @Test(priority = 3, groups = { "regression","kyb"}, dataProvider = "valid_document_name", dependsOnMethods = "test_create_new_kyb_survey")
    public void test_submit__kyb_with_large_pdf_size(ITestContext context, Map<String, String> data) throws InterruptedException {
        skipPersonalLoanTests();

        if (!"wrib_BIZ".equalsIgnoreCase(LoanLevelToTest)) {
            throw new SkipException("Skipping KybTests because loan_let is not wribbiz.");
        }

        String documentName = data.get("doctype");
        String documentType ="largeFileSize";

        int pageNumber = 1;
        File fileToUpload = getkybinvalidDocuments(country,documentType);

        // Step 1: Submit the document
        Response response = kyb_modules_helpers.CreateSubmitKybScoreDocuments(BearerToken, PincodeToken, UserId, pageNumber, documentName, fileToUpload);
        JsonPath kybjsonPath = response.jsonPath();
        assertEquals(response.getStatusCode(), 400, "⚠️ ***Invalid uploads of:*** *%s* ⚠️".formatted(documentName));
        assertEquals(kybjsonPath.getString("details"), "wrib biz documents invalid size", "invalid document file size exceed recommended file size.");


        // Step 2: Fetch document status
        String status = null;
        String expectedStatus="UPLOAD_AVAILABLE";
        Response getScoreResponse = kyb_modules_helpers.GetKybScoreDocuments(BearerToken, PincodeToken, UserId);

        if (getScoreResponse.getStatusCode() == 200) {
            JSONArray documents = new JSONObject(getScoreResponse.getBody().asString()).getJSONArray("documents");

            for (int i = 0; i < documents.length(); i++) {
                JSONObject document = documents.getJSONObject(i);
                if (documentName.equalsIgnoreCase(document.getString("document_name"))) {
                    status = document.getString("status");
                    break;
                }
            }
        }


        try {
            // Step 3: Validate the result
            SoftAssert sa = new SoftAssert();
            sa.assertNotNull(status, "Document status is null.");
            sa.assertEquals(status, expectedStatus, "⚠️ ***Unexpected document status for :*** *%s* ⚠️".formatted(documentName));

            sa.assertAll();
            logger.info("*** {} INVALID Large KYB documents NOT submitted and validated as {} ***", documentName.toUpperCase(), status);
        } catch (AssertionError e) {
            logger.error("test_submit__kyb_with_large_pdf_size failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }



    /**
     * Test case to handle document status validation.
     */
    @TestRails(id = {"2593"})
    @Test(priority = 4, groups = {"smoke", "regression","kyb"}, dataProvider = "valid_document_name", dependsOnMethods = "test_create_new_kyb_survey")
    public void test_submit_valid_kyb_score_documents(ITestContext context, Map<String, String> data) throws InterruptedException {
        skipPersonalLoanTests();

        if (!"wrib_BIZ".equalsIgnoreCase(LoanLevelToTest)) {
            throw new SkipException("Skipping KybTests because loan_let is not wribbiz.");
        }

        String documentName = data.get("doctype");
        int pageNumber = 1;
        File fileToUpload = getkybFileForCategory(documentName,country);

        // Step 1: Submit the document
        Response response = kyb_modules_helpers.CreateSubmitKybScoreDocuments(BearerToken, PincodeToken, UserId, pageNumber, documentName, fileToUpload);
        assertEquals(response.getStatusCode(), 200, "⚠️ ***Failed to submit:*** *%s* ⚠️".formatted(documentName));


        // Determine expected status
        boolean requiresPolling = "mtn_statement".equalsIgnoreCase(documentName) || "airtel_statement".equalsIgnoreCase(documentName)||"financial_document".equalsIgnoreCase(documentName);
        String expectedStatus = requiresPolling ? "APPROVED" : "IN_REVIEW";

        // Step 2: Fetch document status
        String status = null;
        int maxAttempts = requiresPolling ? 10 : 1; // Only poll if needed
        int pollInterval = 1000; // 1 second
        Response getScoreResponse=null;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
             getScoreResponse = kyb_modules_helpers.GetKybScoreDocuments(BearerToken, PincodeToken, UserId);

            if (getScoreResponse.getStatusCode() == 200) {
                JSONArray documents = new JSONObject(getScoreResponse.getBody().asString()).getJSONArray("documents");

                for (int i = 0; i < documents.length(); i++) {
                    JSONObject document = documents.getJSONObject(i);
                    if (documentName.equalsIgnoreCase(document.getString("document_name"))) {
                        status = document.getString("status");

                        // If the expected status is reached, exit polling
                        if (expectedStatus.equalsIgnoreCase(status)||status.equalsIgnoreCase("REJECTED")) {
                            break;
                        }
                    }
                }
            }

            if (expectedStatus.equalsIgnoreCase(status)||status.equalsIgnoreCase("REJECTED")) {
                break;
            }

            Thread.sleep(pollInterval);

        }


        try {
            // Step 3: Validate the result
            SoftAssert sa = new SoftAssert();
            sa.assertNotNull(status, "Document status is null.");
            sa.assertEquals(status, expectedStatus, "⚠️ ***Unexpected document status for :*** *%s* ⚠️".formatted(documentName));
            sa.assertAll();
            logger.info("*** {} KYB documents successfully submitted and validated as {} ***", documentName.toUpperCase(), status);
        } catch (AssertionError e) {
            logger.error("test_submit_valid_kyb_score_documents failed. Response: {}",response.getBody().asPrettyString());


            throw e;
        }


    }


    /**
     * this test case test the following
     * get kyb score state
     * tests the wrib_biz_state and type in the users-me endpoint
     * json schema validation of the get score state
     */
    @TestRails(id = {"2594","2605"})
    @Test(priority = 5, groups = {"regression", "smoke","kyb"}, dependsOnMethods = "test_create_new_kyb_survey")
    public void test_confirm_user_kyb_score_state(ITestContext context) throws InterruptedException {
        skipPersonalLoanTests();

        // Step 1: Fetch KYB score documents
        Response response = kyb_modules_helpers.GetKybScoreDocuments(BearerToken, PincodeToken, UserId);
        assertEquals(response.getStatusCode(), 200, "Failed to fetch KYB score documents");

        JSONArray documents = new JSONObject(response.getBody().asString()).getJSONArray("documents");
        boolean isDocumentApproved = false;

        // Step 2: Check if any document is approved
        for (int i = 0; i < documents.length(); i++) {
            JSONObject document = documents.getJSONObject(i);
            if (document.getString("status").equalsIgnoreCase("APPROVED")) {
                isDocumentApproved = true;
                break;
            }
        }

        if (!isDocumentApproved) {
            fail("No document with status 'APPROVED' found");
        }

        // Step 3: Polling wait for KYB verification
        int maxAttempts = 100;
        int pollInterval = 1;
        int elapsedTime = 0;
        String kybVerified = "";
        Response confirmKYCverified = null;

        while (elapsedTime < maxAttempts) {
            confirmKYCverified = users_module_helpers.GetUserByJwt(BearerToken, PincodeToken, context);
            if (confirmKYCverified.getStatusCode() == 200) {
                kybVerified = confirmKYCverified.jsonPath().getString("type");
                if ("wrib_BIZ".equals(kybVerified)) {
                    break;
                }
            }
            Thread.sleep(pollInterval * 1000);
            elapsedTime += pollInterval;
            pollInterval = Math.min(pollInterval * 2, 10); // Exponential backoff with a cap
        }

        if (elapsedTime >= maxAttempts) {
            //fail("KYB verification failed after " + maxAttempts + " attempts");
            fail("user wrib_biz_state did not transition from personal to wribBiz after " + maxAttempts + " attempts");

        }

        // Step 4: Fetch user details and validate
        Response getUserResponse = users_module_helpers.GetUserByJwt(BearerToken, PincodeToken, context);
        JsonPath jsonPath = getUserResponse.jsonPath();

        try {
            assertEquals(getUserResponse.getStatusCode(), 200, "Failed to fetch user details");
            assertEquals(jsonPath.getString("wrib_biz_state"), "APPROVED", "wrib BIZ WAS NOT APPROVED.");
            assertEquals(jsonPath.getString("type"), "wrib_BIZ", "USER wribBIZ WAS NOT CREATED");

            // Schema validation
            response.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("getKyb_scorestateSchema.json"));


            logger.info("***KYB Score State information successfully retrieved and validated ****");
        } catch (AssertionError e) {
            logger.error("test_get_kyb_score_documents_state failed. Response: {}", getUserResponse.getBody().asPrettyString());
            throw e;
        }
    }


    }