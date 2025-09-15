package helpers.BankingServices_Helpers;

import io.restassured.http.Headers;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.ITestContext;
import payload.CreateLoan_Payload;
import payload.DisburseLoan_Payload;
import payload.LoanInstallmentSchedule_Payload;
import payload.Repay_loan_Payload;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class loans_module_helpers {

    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("BankingServicesApi");//Load Properties file
        return routes;
    }

    /*
     * this is the beginning of Methods created for Loan Endpoints
     * ************************************************************
     */

    /**
     * this method will handle all get Loan Limits test cases
     */
/**
     * @param bearerToken - The Bearer token for authorization
     * @param pincodeToken - The pincode token for additional security
     * @param userId - The user ID for which the loan limits are being fetched
     * @param deviceID - The device ID from which the request is made
     * @param context - The ITestContext to store global attributes
     * @param limits - Dynamic default repay date limits
     * @return Response object containing the loan limits
     */



    public static Response GetLoanLimits(String bearerToken, String pincodeToken, String userId, String deviceID, ITestContext context, String limits) {
        String get_GetLoanLimits = getURL().getString("get_GetLoanLimits");
        Response response = given()
                .header("Authorization", "Bearer " + bearerToken)
                .header("pincode-token", pincodeToken)
                .header("device-id", deviceID)
                .pathParam("user_id", userId)
                .queryParam("dynamic_default_repay_date", limits)
                .redirects().follow(true)
                .when()
                .get(get_GetLoanLimits);

        try {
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



            // Handling default_loan_amount
            Integer default_loan_amountObj = response.jsonPath().get("default_loan_amount");
            if (default_loan_amountObj != null && default_loan_amountObj != 0) {
                System.out.println("Setting default loan amount: " + default_loan_amountObj);
                context.getSuite().setAttribute("default_loan_amount", default_loan_amountObj);
            } else {
                System.out.println("Default loan amount is null or zero");
            }

            // Handling max_loan_amount
            Integer max_loan_amountObj = response.jsonPath().get("max_loan_amount");
            if (max_loan_amountObj != null && max_loan_amountObj != 0) {
                System.out.println("Setting maximum loan amount: " + max_loan_amountObj);
                context.getSuite().setAttribute("max_loan_amount", max_loan_amountObj);
            } else {
                System.out.println("Maximum loan amount is null or zero");
            }

            // Handling min_loan_amount
            Integer min_loan_amountObj = response.jsonPath().get("min_loan_amount");
            if (min_loan_amountObj != null && min_loan_amountObj != 0) {
                System.out.println("Setting minimum loan amount: " + min_loan_amountObj);
                context.getSuite().setAttribute("min_loan_amount", min_loan_amountObj);
            } else {
                System.out.println("Minimum loan amount is null or zero");
            }

            // Handling max_ladder_amount
            Integer max_ladder_amountObj = response.jsonPath().get("max_ladder_amount");
            if (max_ladder_amountObj != null && max_ladder_amountObj != 0) {
                System.out.println("Setting maximum ladder amount: " + max_ladder_amountObj);
                context.getSuite().setAttribute("max_ladder_amount", max_ladder_amountObj);
            } else {
                System.out.println("Maximum ladder amount is null or zero");
            }

            // Handling max_biz_ladder_amount
            Integer max_biz_ladder_amountObj = response.jsonPath().get("max_biz_ladder_amount");
            if (max_biz_ladder_amountObj != null && max_biz_ladder_amountObj != 0) {
                System.out.println("Setting maximum business ladder amount: " + max_biz_ladder_amountObj);
                context.getSuite().setAttribute("max_biz_ladder_amount", max_biz_ladder_amountObj);
            } else {
                System.out.println("Maximum business ladder amount is null or zero");
            }

            // Handling commitment_fee_rate
            Float commitment_fee_rateObj = response.jsonPath().get("commitment_fee_rate");
            if (commitment_fee_rateObj != null && commitment_fee_rateObj != 0.0) {
                System.out.println("Setting commitment fee rate: " + commitment_fee_rateObj);
                context.getSuite().setAttribute("commitment_fee_rate", commitment_fee_rateObj);
            } else {
                System.out.println("Commitment fee rate is null or zero");
            }

            // Handling max_repay_days
            Integer max_repay_days = response.jsonPath().get("max_repay_days");
            if (max_repay_days != null && max_repay_days != 0) {
                System.out.println("Setting maximum repay days: " + max_repay_days);
                context.getSuite().setAttribute("max_repay_days", max_repay_days);
            } else {
                System.out.println("Maximum repay days is null or zero");
            }

            // Handling min_repay_days
            Integer min_repay_days = response.jsonPath().get("min_repay_days");
            if (min_repay_days != null && min_repay_days != 0) {
                System.out.println("Setting minimum repay days: " + min_repay_days);
                context.getSuite().setAttribute("min_repay_days", min_repay_days);
            } else {
                System.out.println("Minimum repay days is null or zero");
            }

            // Handling min_repay_date
            String min_repay_date = response.jsonPath().get("min_repay_date");
            if (min_repay_date != null) {
                System.out.println("Setting minimum repay date: " + min_repay_date);
                context.getSuite().setAttribute("min_repay_date", min_repay_date);
            } else {
                System.out.println("Minimum repay date is null");
            }

            // Handling max_repay_date
            String max_repay_date = response.jsonPath().get("max_repay_date");
            if (max_repay_date != null) {
                System.out.println("Setting maximum repay date: " + max_repay_date);
                context.getSuite().setAttribute("max_repay_date", max_repay_date);
            } else {
                System.out.println("Maximum repay date is null");
            }

            // Handling forbidden_repay_dates
            List<String> forbiddenRepayDates = new ArrayList<>();
            List<String> forbiddenDates = response.jsonPath().getList("forbidden_repay_dates");
            if (forbiddenDates != null && !forbiddenDates.isEmpty()) {
                System.out.println("Storing forbidden repay dates globally: " + forbiddenDates);
                forbiddenRepayDates.addAll(forbiddenDates);
                context.getSuite().setAttribute("forbidden_repay_dates", forbiddenRepayDates);
            } else {
                System.out.println("No forbidden repay dates found.");
            }

            // Handling suggested_repay_dates
            List<String> suggestedRepayDates = new ArrayList<>();
            List<String> suggestedDates = response.jsonPath().getList("suggested_repay_dates");
            if (suggestedDates != null && !suggestedDates.isEmpty()) {
                System.out.println("Storing suggested repay dates globally: " + suggestedDates);
                suggestedRepayDates.addAll(suggestedDates);
                context.getSuite().setAttribute("suggested_repay_dates", suggestedRepayDates);
            } else {
                System.out.println("No suggested repay dates found.");
            }

            // Handling interest_rate
            Float interest_rateObj = response.jsonPath().get("interest_rate");
            if (interest_rateObj != null && interest_rateObj != 0.0) {
                System.out.println("Setting interest rate: " + interest_rateObj);
                context.getSuite().setAttribute("interest_rate", interest_rateObj);
            } else {
                System.out.println("Interest rate is null or zero");
            }

            // Handling administration_fee
            Integer administration_feeObj = response.jsonPath().get("administration_fee");
            if (administration_feeObj != null && administration_feeObj != 0) {
                System.out.println("Setting administration fee: " + administration_feeObj);
                context.getSuite().setAttribute("administration_fee", administration_feeObj);
            } else {
                System.out.println("Administration fee is null or zero");
            }

            // Handling third_party_fee
            Integer third_party_feeObj = response.jsonPath().get("third_party_fee");
            if (third_party_feeObj != null && third_party_feeObj != 0) {
                System.out.println("Setting third party fee: " + third_party_feeObj);
                context.getSuite().setAttribute("third_party_fee", third_party_feeObj);
            } else {
                System.out.println("Third party fee is null or zero");
            }

            // Handling penalty_fee
            Integer penalty_feeObj = response.jsonPath().get("penalty_fee");
            if (penalty_feeObj != null && penalty_feeObj != 0) {
                System.out.println("Setting penalty fee: " + penalty_feeObj);
                context.getSuite().setAttribute("penalty_fee", penalty_feeObj);
            } else {
                System.out.println("Penalty fee is null or zero");
            }

            // Handling penalty_rate
            Float penalty_rateObj = response.jsonPath().get("penalty_rate");
            if (penalty_rateObj != null && penalty_rateObj != 0.0) {
                System.out.println("Setting penalty rate: " + penalty_rateObj);
                context.getSuite().setAttribute("penalty_rate", penalty_rateObj);
            } else {
                System.out.println("Penalty rate is null or zero");
            }

            // Handling product_name
            String product_name = response.jsonPath().get("product_name");
            if (product_name != null) {
                System.out.println("Setting product_name: " + product_name);
                context.getSuite().setAttribute("product_name", product_name);
            } else {
                System.out.println("Product name is null");
            }

            // Handling product_type
            String product_type = response.jsonPath().get("product_type");
            if (product_type != null) {
                System.out.println("Setting product_type: " + product_type);
                context.getSuite().setAttribute("product_type", product_type);
            } else {
                System.out.println("Product type is null");
            }

            // Handling installments_count
            Integer installments_count = response.jsonPath().get("installments_count");
            if (installments_count != null && installments_count != 0) {
                System.out.println("Setting installments_count: " + installments_count);
                context.getSuite().setAttribute("installments_count", installments_count);
            } else {
                System.out.println("Installments count is null or zero");
            }

            // Handling min_installments
            Integer min_installments = response.jsonPath().get("min_installments");
            if (min_installments != null && min_installments != 0) {
                System.out.println("Setting min_installments: " + min_installments);
                context.getSuite().setAttribute("min_installments", min_installments);
            } else {
                System.out.println("Min installments is null or zero");
            }

            // Handling max_installments
            Integer max_installments = response.jsonPath().get("max_installments");
            if (max_installments != null && max_installments != 0) {
                System.out.println("Setting max_installments: " + max_installments);
                context.getSuite().setAttribute("max_installments", max_installments);
            } else {
                System.out.println("Max installments is null or zero");
            }

            // Handling default_installments
            Integer default_installments = response.jsonPath().get("default_installments");
            if (default_installments != null && default_installments != 0) {
                System.out.println("Setting default_installments: " + default_installments);
                context.getSuite().setAttribute("default_installments", default_installments);
            } else {
                System.out.println("Default installments is null or zero");
            }

            // Handling default_repay_days
            Integer default_repay_days = response.jsonPath().get("default_repay_days");
            if (default_repay_days != null && default_repay_days != 0) {
                System.out.println("Setting default_repay_days: " + default_repay_days);
                context.getSuite().setAttribute("default_repay_days", default_repay_days);
            } else {
                System.out.println("Default repay days is null or zero");
            }

            // Handling default_repay_date
            String default_repay_date = response.jsonPath().get("default_repay_date");
            if (default_repay_date != null) {
                System.out.println("Setting default_repay_date: " + default_repay_date);
                context.getSuite().setAttribute("default_repay_date", default_repay_date);
            } else {
                System.out.println("Default repay date is null");
            }

            // Handling currency (storing as a Map object)
            Map<String, Object> currency = response.jsonPath().get("currency");
            if (currency != null) {
                System.out.println("Setting currency: " + currency);
                context.getSuite().setAttribute("currency", currency);
            } else {
                System.out.println("Currency is null");
            }

            // Handling is_control_group
            Boolean is_control_group = response.jsonPath().get("is_control_group");
            if (is_control_group != null) {
                System.out.println("Setting is_control_group: " + is_control_group);
                context.getSuite().setAttribute("is_control_group", is_control_group);
            } else {
                System.out.println("Is control group is null");
            }

            // Handling loan_adjustment_rate
            Float loan_adjustment_rate = response.jsonPath().get("loan_adjustment_rate");
            if (loan_adjustment_rate != null && loan_adjustment_rate != 0.0) {
                System.out.println("Setting loan_adjustment_rate: " + loan_adjustment_rate);
                context.getSuite().setAttribute("loan_adjustment_rate", loan_adjustment_rate);
            } else {
                System.out.println("Loan adjustment rate is null or zero");
            }

        } catch (Exception e) {
            System.err.println("An exception occurred while processing the response: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }





    public static Response CreateLoan_V1(CreateLoan_Payload payload, String bearerToken, String pincodeToken, String userId, ITestContext context) {


        String post_CreateLoan= getURL().getString("post_CreateLoan");
        if (post_CreateLoan == null || post_CreateLoan.isEmpty()) {
            throw new RuntimeException("CreateLoan URL is missing or invalid");
        }

        Response response = given()
                .header("Authorization", "Bearer " + bearerToken)
                .header("pincode-token", pincodeToken)
                .contentType("application/json")
                .pathParam("user_id", userId)
                .body(payload)
                .redirects().follow(true)
                .when()
                .post(post_CreateLoan);

        // Handle redirect manually if needed
        if (response.getStatusCode() == 302) {
            String location = response.getHeader("Location");
            if (location == null || location.isEmpty()) {
                throw new RuntimeException("Redirect location is null or empty");
            }
            response = given().when().get(location);
        }


        // Set Loan ID as global variable
        String loanID = response.jsonPath().getString("id");
        if (loanID != null && !loanID.isEmpty()) {
            System.out.println("Setting Loan ID: " + loanID);
            context.getSuite().setAttribute("loanID", loanID);
        } else {
            System.out.println("Loan ID is null or empty");
        }

        // Set repayment amount
        Object repayAmountObj = response.jsonPath().get("total_to_pay");
        if (repayAmountObj != null) {
            try {
                BigDecimal repayAmount = new BigDecimal(repayAmountObj.toString());
                if (repayAmount.compareTo(BigDecimal.ZERO) > 0) {
                    System.out.println("Setting repayment amount: " + repayAmount);
                    context.getSuite().setAttribute("repayAmount", repayAmount);
                } else {
                    System.out.println("Repayment amount is zero or negative: " + repayAmount);
                }
            } catch (NumberFormatException e) {
                System.out.println("Could not parse repayment amount: " + repayAmountObj);
            }
        } else {
            System.out.println("Repayment amount is null");
        }


        return response;
    }

    /**
     * this method will handle all get Loan using Loan ID   test cases
     */

    public static Response GetLoanByLoanID(String details,String LoanID,String bearerToken, String pincodeToken, String userId){

        String get_GetLoan_LoanID= getURL().getString("get_GetLoan_LoanID");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .pathParam("loan_id",LoanID)
                        .queryParam("details_level",details)
                        .when()
                        .get(get_GetLoan_LoanID);

        return response;
    }

    /**
     * this method will handle all get Loan using Loan ID   test cases
     */

    public static Response WithdrawLoan(String LoanID,String bearerToken, String pincodeToken, String userId){

        String put_WithdrawLoan= getURL().getString("put_WithdrawLoan");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .pathParam("loan_id",LoanID)
                        .redirects().follow(true)
                        .when()
                        .put(put_WithdrawLoan);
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
     * this method will handle all get Loan using user ID  test cases
     */

    public static Response GetLoans(String details,String bearerToken, String pincodeToken, String userId){

        String get_GetLoans= getURL().getString("get_GetLoans");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .queryParam("details_level",details)
                        .when()
                        .get(get_GetLoans);

        return response;
    }



    /**
     * this method will handle all get Loan Config  test cases
     */

    public static Response GetLoanConfig(String bearerToken, String pincodeToken, String userId){

        String get_GetLoanConfig= getURL().getString("get_GetLoanConfig");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .get(get_GetLoanConfig);

        return response;
    }

    /**
     * this method will handle all get Loan Agreements Loan ID   test cases
     */

    public static Response GetLoanAgreement(String LoanID,String bearerToken, String pincodeToken, String userId){

        String get_GetLoanAgreement= getURL().getString("get_GetLoanAgreement");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .pathParam("loan_id",LoanID)
                        .when()
                        .get(get_GetLoanAgreement);

        return response;
    }

    /**
     * this method will handle all Disburse  Loans using  Loan ID   test cases
     */

    public static Response DisburseLoan_LoanID(DisburseLoan_Payload Payload, String LoanID, String bearerToken, String pincodeToken, String userId){

        String post_DisburseLoan_LoanID= getURL().getString("post_DisburseLoan_LoanID");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .contentType("application/json")
                        .pathParam("user_id",userId)
                        .pathParam("loan_id",LoanID)
                        .body(Payload)
                        .redirects().follow(true)
                        .when()
                        .post(post_DisburseLoan_LoanID);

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
     * this method will handle all the schedule loan test cases
     */

    public static Response InstallmentsSchedule(LoanInstallmentSchedule_Payload Payload, String bearerToken, String pincodeToken, String userId){

        String post_InstallmentsSchedule= getURL().getString("post_InstallmentsSchedule");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .contentType("application/json")
                        .pathParam("user_id",userId)
                        .body(Payload)
                        .when()
                        .post(post_InstallmentsSchedule);

        return response;
    }

    /**
     * this method will handle all Disburse using client ID   test cases
     */

    public static Response DisburseLoan_Client(String Payload,String bearerToken, String pincodeToken){

        String post_DisburseLoan_Clients= getURL().getString("");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .contentType("application/json")
                        .body(Payload)
                        .when()
                        .post(post_DisburseLoan_Clients);

        return response;
    }


    /**
     * this method will handle all Disburse  Loans using  Loan ID   test cases
     */

    public static Response Repay_Loan(Repay_loan_Payload Payload, String LoanID, String bearerToken, String pincodeToken, String userId){
        String post_RepayLoan = getURL().getString("post_RepayLoan");

        // Use RequestSpecification to build the request
        Response response = given()
                .header("Authorization", "Bearer " + bearerToken)
                .header("pincode-token", pincodeToken)
                .contentType("application/json")
                .pathParam("user_id", userId)
                .pathParam("loan_id", LoanID)
                .body(Payload)
                .redirects().follow(true)
                .when()
                .post(post_RepayLoan);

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
