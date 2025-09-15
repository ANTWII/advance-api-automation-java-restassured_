package test.topup_service;

import config.BaseConfig;
import helpers.Topup_Helpers.topup_type_helpers;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

public class topupTypeTests  extends BaseConfig {


    private void skip_Topup_Tests() {
        if ("zm".equalsIgnoreCase(country)|| "ug".equalsIgnoreCase(country)) {
            throw new SkipException("Skipping topup tests .");
        }
    }



    //Data Driven tests  getting Topup Details
    @DataProvider(name="topupType")
    public Object[][] topup_type() {

        return new Object[][]{
                {Map.of("topup_type","airtime")} ,
                {Map.of("topup_type","data")} ,
                {Map.of("topup_type","bills")} ,

        };

    }



    @TestRails(id={"2568"})
    @Test(priority = 1,groups ={"regression","smoke","topup"},dataProvider = "topupType")
    public void test_get_topup_details(Map<String, String> data,ITestContext context){
        skip_Topup_Tests();

        String topupType=data.get("topup_type");
        logger.info("*** getting Topup details  using the user id*******");
        Response response= topup_type_helpers.GetTopUpDetails(topupType,BearerToken,PincodeToken,UserId);


        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            logger.info("*** Topup details  successfully retrieved and validated *******");
        } catch (AssertionError e) {
            logger.error(" test_get_topup_details failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

}
