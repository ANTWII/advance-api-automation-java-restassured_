package test.user_management_service;

import config.BaseConfig;
import helpers.UserManagement_Helpers.questions_modules_helpers;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.Test;


public class QuestionTests extends BaseConfig {

    @TestRails(id={"2479"})
    @Test(enabled = true,priority = 1,groups ={"regression","smoke","init","question"},dependsOnMethods = "test_verify_otp")
    public void test_get_questions(ITestContext context){
        Response response= questions_modules_helpers.GetQuestions(context);
        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***question successfully retrieved and validated ****");
        } catch (AssertionError e) {
            logger.error("test_get_questions failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }
}
