package test.user_management_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import helpers.UserManagement_Helpers.notification_module_helpers;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.Test;
import payload.notifications_Payload;

public class NotificationTests extends BaseConfig {
    notifications_Payload Notice_Payload;

    private final Faker faker = new Faker();


    /**
     *Test case to Create a new User
     */
    @TestRails(id={"2457"})
    @Test(dependsOnMethods = "test_validate_pincode_ussd",priority = 1,groups ={"regression","smoke","init","notifications"})
    public void test_update_notifications(ITestContext context){
        String  device_id=faker.number().digits(15);
        String notice_token=faker.lorem().sentence() +faker.number().digits(10);
        String appsflyer_id= faker.internet().ipV4Address();
        String kochava_id=faker.number().digits(30);

        Notice_Payload   = new notifications_Payload();
        Notice_Payload.setNotification_token(notice_token);
        Notice_Payload.setAppsflyer_id(appsflyer_id);
        Notice_Payload.setDevice_id(device_id);
        Notice_Payload.setKochava_id(kochava_id);


        Response response= notification_module_helpers.UpdateNotifications(Notice_Payload,BearerToken,PincodeToken,UserId,context);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***update notification successfully completed and validated *******");
        } catch (AssertionError e) {
            logger.error("test_update_notifications failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }

}
