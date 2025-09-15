package helpers.UserManagement_Helpers;

import io.restassured.response.Response;
import org.testng.ITestContext;

import java.io.File;
import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class score_module_helpers {

    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }
    /*
     * this is the beginning of Methods created for Score  Endpoints
     * ****************************************************************
     *



    /**
     * this method will handle the Get Score State test cases
     */

    public static Response GetScoreState(ITestContext context, String bearerToken, String pincodeToken, String userId){
        String get_GetScoreState=   getURL().getString("get_GetScoreState");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .get(get_GetScoreState);
        //setting Phone number  as a global Variable
        /**
         *Method created for getting URL's from properties file
         */
        Integer user_score = response.jsonPath().get("user_score");
        ;

        if (user_score != null) {
            System.out.println("Setting user_score: " + user_score);
            context.getSuite().setAttribute("user_score", user_score);
        }


        return response;
    }
    /**
     * this method will handle create Score Document test cases
     */

    public static Response UpdateScoreDocuments(String bearerToken, String pincodeToken, String userId,String document_category,File fileToUpload){
        String post_UpdateScoreDocuments=   getURL().getString("post_UpdateScoreDocuments");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .queryParam("document_category",document_category)
                        .multiPart("score_files_archive", fileToUpload, "multipart/form-data")
                        .when()
                        .post(post_UpdateScoreDocuments);

        return response;
    }


    /**
     * this method will handle update Score Action  test cases
     */

    public static Response UpdateScoreAction(String bearerToken, String pincodeToken, String userId, String notify, File fileToUpload){
        String put_UpdateScoreAction=   getURL().getString("put_UpdateScoreAction");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .header("notify",notify )
                        .pathParam("user_id",userId)
                        .body("")
                        .when()
                        .put(put_UpdateScoreAction);

        return response;
    }
}
