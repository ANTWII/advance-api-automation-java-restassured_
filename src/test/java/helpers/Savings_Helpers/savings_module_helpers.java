package helpers.Savings_Helpers;

import io.restassured.response.Response;
import org.testng.ITestContext;
import payload.CreateSavings_Payload;
import payload.Repay_loan_Payload;

import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class savings_module_helpers {


    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("SavingsServices");//Load Properties file
        return routes;
    }


    /*
     * this is the beginning of Methods created for savings-controller Endpoints
     * ************************************************************
     */

    /**
     * this method will handle get savings config test cases
     */
    public static Response getSavings_Config( String bearerToken, String pincodeToken,String userId){
        String get_getSavings_Config=   getURL().getString("get_getSavings_Config");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("userId",userId)
                        .when()
                        .get(get_getSavings_Config);
        return response;
    }


    /**
     * this method will handle get savings with user id test cases
     */
    public static Response getSavings_user_ID( String bearerToken, String pincodeToken,String userId,ITestContext context){
        String get_getSavings_user_ID=   getURL().getString("get_getSavings_user_ID");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("userId",userId)
                        .queryParam("page_size",1000)
                        .when()
                        .get(get_getSavings_user_ID);
        // Setting Savings ID as a global Variable
        String savingsID = response.jsonPath().get("saving_accounts[0].id");
        if (savingsID != null) {
            System.out.println("Setting Savings ID: " + savingsID);
            context.getSuite().setAttribute("savingsID", savingsID);
        }
        return response;
    }


    /**
     * this method will handle get savings Limits test cases
     */
    public static Response getSavings_Limits(String bearerToken, String pincodeToken, String userId, ITestContext context){
        String get_getSavings_Limits=   getURL().getString("get_getSavings_Limits");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("userId",userId)
                        .when()
                        .get(get_getSavings_Limits);
        Float min_deposit_amount = response.jsonPath().get("min_deposit_amount");
        if (min_deposit_amount != null) {
            float minimum_deposit_amount = min_deposit_amount;
            if (minimum_deposit_amount != 0.0) {
                System.out.println("Setting minimum deposit amount: " + minimum_deposit_amount);
                context.getSuite().setAttribute("minimum_deposit_amount", minimum_deposit_amount);
            }
        } else {
            System.out.println("minimum deposit  amount is null");
        }


        Float daily_deposit_limit = response.jsonPath().get("daily_deposit_limit");
        if (daily_deposit_limit != null) {
            float maximum_deposit_amount = daily_deposit_limit;
            if (maximum_deposit_amount != 0.0) {
                System.out.println("Setting maximum deposit limit amount: " + maximum_deposit_amount);
                context.getSuite().setAttribute("maximum_deposit_amount", maximum_deposit_amount);
            }
        } else {
            System.out.println("maximum deposit  amount is null");
        }


        Float min_deposit_transaction_amount = response.jsonPath().get("min_deposit_transaction_amount");
        if (min_deposit_transaction_amount != null) {
            float minimum_deposit_amount = min_deposit_transaction_amount;
            if (minimum_deposit_amount != 0.0) {
                System.out.println("Setting minimum deposit transaction amount: " + minimum_deposit_amount);
                context.getSuite().setAttribute("min_deposit_transaction_amount", minimum_deposit_amount);
            }
        } else {
            System.out.println("minimum deposit transaction  amount is null");
        }

        Float max_deposit_transaction_amount = response.jsonPath().get("max_deposit_transaction_amount");
        if (max_deposit_transaction_amount != null) {
            float max_deposit_tran_amount = max_deposit_transaction_amount;
            if (max_deposit_tran_amount != 0.0) {
                System.out.println("Setting minimum deposit transaction amount: " + max_deposit_tran_amount);
                context.getSuite().setAttribute("max_deposit_transaction_amount", max_deposit_tran_amount);
            }
        } else {
            System.out.println("Maximum deposit transaction  amount is null");
        }



        Float min_withdrawal_transaction_amount = response.jsonPath().get("min_withdrawal_transaction_amount");
        if (min_withdrawal_transaction_amount != null) {
            float minimum_withdrawal_amount = min_withdrawal_transaction_amount;
            if (minimum_withdrawal_amount != 0.0) {
                System.out.println("Setting minimum withdrawal transaction amount: " + minimum_withdrawal_amount);
                context.getSuite().setAttribute("min_withdrawal_transaction_amount", minimum_withdrawal_amount);
            }
        } else {
            System.out.println("minimum withdrawal amount is null");
        }


        Float max_withdrawal_amount = response.jsonPath().get("daily_withdrawal_limit");
        if (max_withdrawal_amount != null) {
            float daily_withdrawal_limit = max_withdrawal_amount;
            if (daily_withdrawal_limit != 0.0) {
                System.out.println("Setting maximum withdrawal transaction amount: " + daily_withdrawal_limit);
                context.getSuite().setAttribute("daily_withdrawal_limit", daily_withdrawal_limit);
            }
        } else {
            System.out.println("daily withdrawal limit amount is null");
        }





        return response;
    }
    /**
     * this method will handle create savings account test cases
     */
    public static Response createSavingsAccount( String bearerToken, String pincodeToken,String userId){
        String post_createSavingsAccount=   getURL().getString("post_createSavingsAccount");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .contentType("application/json")
                        .pathParam("userId",userId)
                        .redirects().follow(true)
                        .when()
                        .post(post_createSavingsAccount);

        // If still getting redirect, handle manually
        if (response.getStatusCode() == 302) {
            String location = response.getHeader("Location");
            if (location == null || location.isEmpty()) {
                throw new RuntimeException("Redirect location is null or empty");
            }
            response = given()
                    .when()
                    .get(location);
        }
        return response;
    }

    /**
     * this method will handle all create savings   test cases
     */

    public static Response CreateSavings(CreateSavings_Payload Payload, String bearerToken, String pincodeToken, String userId){

        String post_CreateSavings= getURL().getString("post_CreateSavings");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .contentType("application/json")
                        .pathParam("userId",userId)
                        .body(Payload)
                        .redirects().follow(true)
                        .when()
                        .post(post_CreateSavings);

        // If still getting redirect, handle manually
        if (response.getStatusCode() == 302) {
            String location = response.getHeader("Location");
            if (location == null || location.isEmpty()) {
                throw new RuntimeException("Redirect location is null or empty");
            }
            response = given()
                    .when()
                    .get(location);
        }

        return response;
    }

    /**
     * this method will handle all create savings   test cases
     */

    public static Response CreateDeposit(CreateSavings_Payload Payload, String bearerToken, String pincodeToken, String userId, String savingsid){

        String post_DepositSavings= getURL().getString("post_DepositSavings");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .contentType("application/json")
                        .pathParam("userId",userId)
                        .pathParam("savingsId",savingsid)
                        .body(Payload)
                        .redirects().follow(true)
                        .when()
                        .post(post_DepositSavings);

        // If still getting redirect, handle manually
        if (response.getStatusCode() == 302) {
            String location = response.getHeader("Location");
            if (location == null || location.isEmpty()) {
                throw new RuntimeException("Redirect location is null or empty");
            }
            response = given()
                    .when()
                    .get(location);
        }


        return response;
    }



    public static Response WithdrawSavings(CreateSavings_Payload Payload, String bearerToken, String pincodeToken, String userId, String savingsid){

        String post_WithdrawSavings= getURL().getString("post_WithdrawSavings");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .contentType("application/json")
                        .pathParam("userId",userId)
                        .pathParam("savingsId",savingsid)
                        .body(Payload)
                        .redirects().follow(true)
                        .when()
                        .post(post_WithdrawSavings);

        // If still getting redirect, handle manually
        if (response.getStatusCode() == 302) {
            String location = response.getHeader("Location");
            if (location == null || location.isEmpty()) {
                throw new RuntimeException("Redirect location is null or empty");
            }
            response = given()
                    .when()
                    .get(location);
        }


        return response;
    }
}
