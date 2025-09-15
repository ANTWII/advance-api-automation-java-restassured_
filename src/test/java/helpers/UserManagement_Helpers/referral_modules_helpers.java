package helpers.UserManagement_Helpers;

import io.restassured.response.Response;
import org.testng.ITestContext;

import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class referral_modules_helpers {
    private   static String referralCode;

    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }
    /*
     * this is the beginning of Methods created for Referrals  Endpoints
     * ************************************************************
     */

    /**
     * this method will handle Get Referral Details test cases
     */
    public static Response GetReferralDetails(String bearerToken, String pincodeToken, String userId, ITestContext context){
        String get_GetReferralDetails=   getURL().getString("get_GetReferralDetails");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParams("user_id",userId)
                        .when()
                        .get(get_GetReferralDetails);

        referralCode = response.jsonPath().get("ref_code");
        if (referralCode != null){
            System.out.println("Setting referral code: " + referralCode);
            context.getSuite().setAttribute("referralCode",referralCode);
        }

        return response;
    }
    /**
     * this method will handle Get reward for validated referral code
     */
    public static Response GetRewardForValidatedRefCode(String bearerToken,String referralCode){
        String get_GetRewardForValidatedRefCode=   getURL().getString("get_GetRewardForValidatedRefCode");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .queryParam("ref_code",referralCode)
                        .when()
                        .get(get_GetRewardForValidatedRefCode);

        return response;
    }

}
