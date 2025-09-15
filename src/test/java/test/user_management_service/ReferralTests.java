package test.user_management_service;

import config.BaseConfig;
import helpers.UserManagement_Helpers.referral_modules_helpers;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class ReferralTests extends BaseConfig {
    private void skip_referrals_Tests() {
        if ("zm".equalsIgnoreCase(country)|| "ug".equalsIgnoreCase(country)) {
            throw new SkipException("Skipping test_survey_using_same_contact_and_alternate_phone for Zambia.");
        }
    }

    /**
     *Test case to test get referrals details
     */
    @TestRails(id={"2549","2550","2551","2554","2555"})
    @Test(enabled = true,priority = 1,groups ={"regression","smoke","referral"}, dependsOnMethods = "test_create_user_payment_method",description="this test depends on Create User PaymentMethod")
    public void test_get_referral_details(ITestContext context){
        skip_referrals_Tests();

        Response response= referral_modules_helpers.GetReferralDetails(BearerToken,PincodeToken,UserId,context);


        JsonPath jsonPath = response.jsonPath();

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            int expecteLimit = country.equalsIgnoreCase("gh") ? 10 : 0; // 15 for Ghana, 0 for Uganda
            Assert.assertEquals(jsonPath.getInt("limit"), expecteLimit, "Incorrect referral usage ");
            Assert.assertEquals(jsonPath.getInt("used"), 0, "Incorrect referral usage count");
            //Assert.assertEquals(jsonPath.getInt("referee_reward.amount"), 10, "Incorrect referee-reward amount for both countries");
            Assert.assertTrue(jsonPath.getString("ref_code").startsWith(country.toUpperCase()));
           // int expectedAmount = country.equalsIgnoreCase("gh") ? 15 : 0; // 15 for Ghana, 0 for Uganda
           // Assert.assertEquals(jsonPath.getInt("self_reward.amount"), expectedAmount, "Incorrect self-reward amount for " + country);

            logger.info("***referral code successfully retrieved *******");
        } catch (AssertionError e) {
            logger.error("Test get_referral_details failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    /**
     *Test case to test get referrals details
     */
    @TestRails(id={"2556"})
    @Test(enabled = true,priority = 2,groups ={"regression","smoke","referral"}, dependsOnMethods = "test_get_referral_details")
    public void test_get_reward_for_validated_referral_code(ITestContext context){
        skip_referrals_Tests();

        Response response= referral_modules_helpers.GetRewardForValidatedRefCode(BearerToken,referralCode);




        JsonPath jsonPath = response.jsonPath();

        try {

            Assert.assertEquals(response.getStatusCode(),200);
            Assert.assertEquals(jsonPath.getString("type"), "CASH_DISBURSEMENT", "Incorrect type");
           // Assert.assertEquals(jsonPath.getInt("amount"), 10, "Incorrect  amount for both countries");
            Assert.assertTrue(jsonPath.getString("currency.currency_code").startsWith(country.toUpperCase()));

            logger.info("***reward_for_validated_referral_code successfully retrieved *******");
        } catch (AssertionError e) {
            logger.error("get_reward_for_validated_referral_code failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }


}
