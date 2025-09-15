package helpers.UserManagement_Helpers;

import io.restassured.response.Response;
import org.testng.ITestContext;

import java.io.File;
import java.util.Objects;
import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class kyc_module_helpers {

    /**
     *create variables to set global variables required for this user management  moddule
     */

    private static String  kyc_id;
    private static String  national_id;

    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }
    /*
     * this is the beginning of Methods created for KYC  Endpoints
     * ************************************************************
     */

    /**
     * this method will handle Get Kyc Template test cases
     */
    public static Response GetKycTemplate(String bearerToken, String pincodeToken, String userId){
        String get_GetKycTemplate=   getURL().getString("get_GetKycTemplate");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParams("user_id",userId)
                        .when()
                        .get(get_GetKycTemplate);

        return response;
    }

    /**
     * this method will handle Get Kyc List test cases
     */
    public static Response get_KycList( String bearerToken,String pincodeToken,String userId,ITestContext context){
        String get_ListKyc=   getURL().getString("get_ListKyc");
        String country=(String) context.getSuite().getAttribute("country");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParams("user_id",userId)
                        .when()
                        .get(get_ListKyc);

         kyc_id = response.jsonPath().getString("id[0]");
        if (kyc_id != null){
            System.out.println("Setting kyc ID: " + kyc_id);
            context.getSuite().setAttribute("kyc_id",kyc_id);
        }


        if(country.equalsIgnoreCase("gh")) {
            national_id = response.jsonPath().getString("country_fields.ghana_card[0]");
        } else if (country.equalsIgnoreCase("ug"))
            national_id = response.jsonPath().getString("country_fields.nin[0]");

        if (national_id != null){
            System.out.println("Setting national_id: " + national_id);
            context.getSuite().setAttribute("national_id",national_id);
        }
        return response;
    }
    /**
     * this method will handle Create User Kyc test cases
     */
    public static Response CreateUserKyc(String bearerToken,String pincodeToken,String userId, ITestContext context){
        String post_CreateUserKyc=   getURL().getString("post_CreateUserKyc");
        String country=(String) context.getSuite().getAttribute("country");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .queryParam("country",country.toUpperCase())
                        .when()
                        .post(post_CreateUserKyc);

        kyc_id = response.jsonPath().get("id");
        if (kyc_id != null){
            System.out.println("Setting kyc ID: " + kyc_id);
            context.getSuite().setAttribute("kyc_id",kyc_id);
        }

        return response;
    }
    /**
     * this method will handle Get User Kyc test cases
     */
    public static Response GetUserKyc(String bearerToken,String pincodeToken,String userId,String kycid,ITestContext context){
        String get_GetUserKyc= getURL().getString("get_GetUserKyc");
        String country=(String) context.getSuite().getAttribute("country");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParams("user_id",userId,"kyc_id",kycid)
                        .when()
                        .get(get_GetUserKyc);

        if(Objects.equals(country, "gh")) {
            national_id = response.jsonPath().getString("country_fields.ghana_card");
        } else if (Objects.equals(country, "ug"))
            national_id = response.jsonPath().getString("country_fields.nin");
        else if (Objects.equals(country, "zm"))
            national_id = response.jsonPath().getString("country_fields.national_id");

        if (national_id != null){
            System.out.println("Setting national_id: " + national_id);
            context.getSuite().setAttribute("national_id",national_id);
        }


        return response;
    }


    /**
     * this method will handle Update UserKyc -v2 endpoint  test cases
     */
    public static Response UpdateUserKyc_V2(String Payload,String submit, String bearerToken,String pincodeToken,String userId,String kycid, ITestContext context){
        String put_UpdateUserKyc_V2=   getURL().getString("put_UpdateUserKyc_V2");
        String country=(String) context.getSuite().getAttribute("country");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .contentType("application/json")
                        .pathParams("user_id",userId,"kyc_id",kycid)
                        .queryParam("submit",submit)
                        .body(Payload)
                        .when()
                        .put(put_UpdateUserKyc_V2);

        return response;
    }
    /**
     * this method will handle Upload KYC File test cases
     */
    public static Response UploadKycFile(String id, File fileToUpload, String bearerToken, String pincodeToken, String userId, String kycid, ITestContext context){
        String post_UploadKycFile=   getURL().getString("post_UploadKycFile");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParams("user_id",userId,"kyc_id",kycid)
                        .queryParam("file_type",id)
                        .multiPart("file", fileToUpload, "multipart/form-data")
                        .when()
                        .post(post_UploadKycFile);

        return response;
    }



    public static Response getChenosis(String userId, String gender, String chenosisPayload,String environment){
        String get_GetChenosis = null;
        if("stg".equalsIgnoreCase(environment)){
              get_GetChenosis =  getURL().getString("get_GetChenosis_stg");
        } else if ("dev".equalsIgnoreCase(environment)) {
              get_GetChenosis =  getURL().getString("get_GetChenosis_dev");
        }
        Response response=
                given()
                        .contentType("application/json")
                        .pathParams("user_id",userId)
                        .pathParams("gender",gender)
                        .when()
                        .body(chenosisPayload)
                        .post(get_GetChenosis);

        return response;
    }
}
