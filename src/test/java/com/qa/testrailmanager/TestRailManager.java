package com.qa.testrailmanager;

import com.gurock.testrail.APIClient;
import com.gurock.testrail.APIException;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;
import org.testng.annotations.Parameters;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestRailManager {


    public static int TEST_CASE_PASS_STATUS=1;
    public static int TEST_CASE_Fail_STATUS=5;
public static void addResultsForTestCase(List<String> testCaseIds, int status, String error,String TEST_RUN_ID,String TEST_RAIL_USERNAME ,String TEST_RAIL_PASSWORD ,String TEST_RAIL_ENGINE_URL) throws APIException, IOException {
        String testRunID = TEST_RUN_ID;
        APIClient client = new APIClient(TEST_RAIL_ENGINE_URL);
        client.setUser(TEST_RAIL_USERNAME);
        client.setPassword(TEST_RAIL_PASSWORD);

        for (String testCaseId : testCaseIds) {
            Map<String, Object> data = new HashMap<>();
            data.put("status_id", status);
            data.put("comment", "Executed via Ghana wrib API test Automation" + error);

            client.sendPost("add_result_for_case/" + testRunID + "/" + testCaseId, data);
        }
    }

}
