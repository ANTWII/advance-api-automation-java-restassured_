package helpers.UserManagement_Helpers;

import io.restassured.response.Response;
import org.testng.ITestContext;

import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class survey_module_helpers {


    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }

    /*
     * this is the beginning of Methods created for Survey method Endpoints
     * ****************************************************************
     */
    /**
     * this method will handle the Get User  survey test cases
     */

    public static Response GetSurvey_UserID(String bearerToken, String pincodeToken, String userId){
        String get_GetSurvey_UserID=   getURL().getString("get_GetSurvey_UserID");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .get(get_GetSurvey_UserID);

        return response;
    }
    /**
     * this method will handle create survey test cases
     */

    public static Response CreateSurvey_V2(String Payload, String bearerToken, String pincodeToken, String userId, ITestContext context){
        String post_CreateSurvey_V2=   getURL().getString("post_CreateSurvey_V2");


        Response response=
                given()
                        .contentType("application/json")
                        .body(Payload)
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .post(post_CreateSurvey_V2);

        return response;
    }

}
