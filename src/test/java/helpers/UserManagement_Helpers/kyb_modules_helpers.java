package helpers.UserManagement_Helpers;

import io.restassured.response.Response;
import org.testng.ITestContext;

import java.io.File;
import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class kyb_modules_helpers {



    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }

    /*
     * this is the beginning of Methods created for KYB Survey method Endpoints
     * ****************************************************************
     */
    /**
     * this method will handle the Get User  KYB survey test cases
     */

    public static Response GetKybSurvey(String bearerToken, String pincodeToken, String userId){
        String get_GetKybSurvey=   getURL().getString("get_GetKybSurvey");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .get(get_GetKybSurvey);

        return response;
    }
    /**
     * this method will handle create KYB survey test cases
     */

    public static Response CreateKybSurvey(String Payload, String bearerToken, String pincodeToken, String userId, ITestContext context){
        String post_CreateKybSurvey=   getURL().getString("post_CreateKybSurvey");


        Response response=
                given()
                        .contentType("application/json")
                        .body(Payload)
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .post(post_CreateKybSurvey);

        return response;
    }
    /**
     * this method will handle create Score Document test cases
     */

    public static Response CreateSubmitKybScoreDocuments(String bearerToken, String pincodeToken, String userId,int page_number, String document_name, File fileToUpload){
        String post_CreateSubmitKybScoreDocuments=   getURL().getString("post_CreateSubmitKybScoreDocuments");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .pathParam("document_name",document_name)
                        .pathParam("page_number",page_number)
                        .multiPart("file", fileToUpload, "multipart/form-data")
                        .when()
                        .post(post_CreateSubmitKybScoreDocuments);

        return response;
    }

    /**
     * this method will handle the get KYB Score Document test cases
     */

    public static Response GetKybScoreDocuments(String bearerToken, String pincodeToken, String userId){
        String get_GetKybScoreDocuments=   getURL().getString("get_GetKybScoreDocuments");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .get(get_GetKybScoreDocuments);

        return response;
    }
}
