package helpers.UserManagement_Helpers;

import io.restassured.response.Response;
import org.json.JSONObject;
import org.testng.ITestContext;
import payload.Location_Payload;
import payload.Users_Payload;

import java.io.File;
import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class users_module_helpers {
    /**
     *create variables to set global variables required for this user management  moddule
     */

    private  static String  issuer;
    private   static String pincode;


    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }


    /*
     * this is the beginning of Methods created for USERS Endpoints
     * ************************************************************
     */


    /**
     * this method will handle get user by JWT test cases
     */
    public static Response GetUserByJwt(String bearerToken, String pincodeToken,ITestContext context){
        String get_GetUserByJwt=   getURL().getString("get_GetUserByJwt");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .when()
                        .get(get_GetUserByJwt);

        String firstName = response.jsonPath().getString("first_name");
        String middleName = response.jsonPath().getString("middle_name");
        String lastName = response.jsonPath().getString("last_name");
        String bankingPlatformID = response.jsonPath().getString("banking_platform_id");

// Handle null values and trim spaces
        String fullName = String.join(" ",
                firstName != null ? firstName : "",
                middleName != null ? middleName : "",
                lastName != null ? lastName : "").trim();

        if (fullName != null){
            System.out.println("Setting user full name: " + fullName);
            context.getSuite().setAttribute("fullName",fullName);
        }

        if (bankingPlatformID != null){
            System.out.println("Setting banking platform ID: " + bankingPlatformID);
            context.getSuite().setAttribute("bankingPlatformID",bankingPlatformID);
        }
        return response;
    }


    /**
     * this method will handle Create USer  test cases
     */
    public static Response CreateUser(Users_Payload Users_Payload, String bearerToken, ITestContext context){
        String post_CreateUser=   getURL().getString("post_CreateUser");



        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .contentType("application/json")
                        .body(Users_Payload)
                        .when()
                        .post(post_CreateUser);


        //setting issuer as a global Variable
        issuer = Users_Payload.getIssuer();
        pincode=Users_Payload.getPincode();
        if (issuer != null) {
            System.out.println("Setting issuer: " + issuer);
            context.getSuite().setAttribute("issuer",issuer);
        }
        //setting Pin code  as a global Variable
        if (pincode != null){
            System.out.println("Setting Pin code: " + pincode);
            context.getSuite().setAttribute("pincode",pincode);
        }

        return response;
    }
    /**
     * this method will handle get user with userID  test cases
     */
    public static Response GetUser_UserID(String bearerToken,String pincodeToken,String userId){
        String get_GetUser=   getURL().getString("get_GetUser");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .get(get_GetUser);
        return response;
    }
    /**
     * this method will handle update User  test cases
     */
    public static Response UpdateUser(JSONObject Users_Payload, String bearerToken, String pincodeToken, String userId){
        String put_UpdateUser=   getURL().getString("put_UpdateUser");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParams("user_id",userId)
                        .contentType("application/json")
                        .body(Users_Payload.toString())
                        .when()
                        .put(put_UpdateUser);

        return response;
    }
    /**
     * this method will handle Update profile Picture test cases
     */
    public static Response UpdateProfilePicture(File fileToUpload, String bearerToken, String pincodeToken, String userId){
        String post_UpdateProfilePicture=   getURL().getString("post_UpdateProfilePicture");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .multiPart("profile_picture_file", fileToUpload, "multipart/form-data")
                        .when()
                        .post(post_UpdateProfilePicture);

        return response;
    }
    /**
     * this method will handle Delete Profile Picture  test cases
     */
    public static Response DeleteProfilePicture(String bearerToken,String pincodeToken,String userId){
        String delete_DeleteProfilePicture=   getURL().getString("delete_DeleteProfilePicture");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParams("user_id",userId)
                        .when()
                        .delete(delete_DeleteProfilePicture);

        return response;
    }
    /**
     * this method will handle Get User Kyc-Verified  test cases
     */
    public static Response GetUserKycVerified(String bearerToken,String pincodeToken,String userId){
        String get_GetUserKycVerified=   getURL().getString("get_GetUserKycVerified");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParams("user_id",userId)
                        .when()
                        .get(get_GetUserKycVerified);

        return response;
    }

    /**
     * this method will Update User Location  test cases
     */
    public static Response UpdateUserLocation(Location_Payload Location, String bearerToken, String pincodeToken, String userId){
        String post_UpdateUserLocation=   getURL().getString("post_UpdateUserLocation");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .contentType("application/json")

                        .pathParams("user_id",userId)
                        .body(Location)
                        .when()
                        .post(post_UpdateUserLocation);

        return response;
    }
    /**
     * this method will handle Get User Type test cases
     */
    public static Response GetUserType(String bearerToken,String pincodeToken,String userId){
        String get_GetUserType=   getURL().getString("get_GetUserType");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .get(get_GetUserType);

        return response;
    }

    /**
     * this method will handle get wrib user from contacts  test cases
     */
    public static Response GetwribUsersFromContacts(String payload,String bearerToken,String pincodeToken,String userId){
        String post_GetwribUsersFromContacts=   getURL().getString("post_GetwribUsersFromContacts");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .contentType("application/json")
                        .body(payload)
                        .when()
                        .post(post_GetwribUsersFromContacts);
        return response;
    }
}
