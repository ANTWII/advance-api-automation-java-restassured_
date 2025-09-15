package utilities;
import java.util.HashMap;
import java.util.Map;
import io.github.cdimascio.dotenv.Dotenv;
public class credentialsUtility {

    private static final Dotenv dotenv = Dotenv.load();

    public static Map<String, String> getTestrailCredentials() {
        String TEST_RAIL_USERNAME = dotenv.get("TEST_RAIL_USERNAME");
        String TEST_RAIL_PASSWORD = dotenv.get("TEST_RAIL_PASSWORD");
        String TEST_RAIL_ENGINE_URL = dotenv.get("TEST_RAIL_ENGINE_URL");

        if (TEST_RAIL_USERNAME == null || TEST_RAIL_PASSWORD == null || TEST_RAIL_ENGINE_URL==null) {
            throw new RuntimeException("The API credentials 'TEST_RAIL_USERNAME' , 'TEST_RAIL_PASSWORD and Url ' must be in environment variables");
        } else {
            Map<String, String> testrailKeys = new HashMap<>();
            testrailKeys.put("TEST_RAIL_USERNAME", TEST_RAIL_USERNAME);
            testrailKeys.put("TEST_RAIL_PASSWORD", TEST_RAIL_PASSWORD);
            testrailKeys.put("TEST_RAIL_ENGINE_URL", TEST_RAIL_ENGINE_URL);
            return testrailKeys;
        }
    }

    public static Map<String, String> get_Xapikey() {
        String gh_xapi_key_stg = dotenv.get("x-api-key_gh_stg");
        String ug_xapi_key_stg = dotenv.get("x-api-key_ug_stg");
        String zm_xapi_key_stg = dotenv.get("x-api-key_zm_stg");
        String gh_xapi_key_dev = dotenv.get("x-api-key_gh_dev");
        String ug_xapi_key_dev = dotenv.get("x-api-key_ug_dev");
        String zm_xapi_key_dev = dotenv.get("x-api-key_zm_dev");

        if (gh_xapi_key_stg == null || ug_xapi_key_stg  == null ||zm_xapi_key_stg  == null ||gh_xapi_key_dev == null || ug_xapi_key_dev  == null ||zm_xapi_key_dev  == null) {
            throw new RuntimeException("The XAPI keys  must be in environment variables");
        } else {
            Map<String, String> Xapi_keys = new HashMap<>();
            Xapi_keys.put("gh_xapi_key_stg", gh_xapi_key_stg );
            Xapi_keys.put("zm_xapi_key_stg", zm_xapi_key_stg );
            Xapi_keys.put("ug_xapi_key_stg", ug_xapi_key_stg);
            Xapi_keys.put("gh_xapi_key_dev", gh_xapi_key_dev );
            Xapi_keys.put("ug_xapi_key_dev", ug_xapi_key_dev);
            Xapi_keys.put("zm_xapi_key_dev", zm_xapi_key_dev);


            return Xapi_keys;
        }
    }

    public static Map<String, String> baseURI() {
        String baseURI_gh_stg = dotenv.get("baseURI_gh_stg");
        String baseURI_zm_stg = dotenv.get("baseURI_zm_stg");
        String baseURI_ug_stg = dotenv.get("baseURI_ug_stg");
        String baseURI_gh_dev = dotenv.get("baseURI_gh_dev");
        String baseURI_ug_dev = dotenv.get("baseURI_ug_dev");
        String baseURI_zm_dev=dotenv.get("baseURI_zm_dev");

        if (baseURI_gh_stg == null ||baseURI_zm_stg == null || baseURI_ug_stg == null ||  baseURI_ug_dev == null ||baseURI_gh_dev == null ||baseURI_zm_dev == null) {
            throw new RuntimeException("The baseURI must be in environment variables");
        } else {
            Map<String, String> baseURI = new HashMap<>();
            baseURI.put("baseURI_gh_stg", baseURI_gh_stg );
            baseURI.put("baseURI_ug_stg", baseURI_ug_stg);
            baseURI.put("baseURI_zm_stg", baseURI_zm_stg);
            baseURI.put("baseURI_gh_dev", baseURI_gh_dev );
            baseURI.put("baseURI_ug_dev", baseURI_ug_dev);
            baseURI.put("baseURI_zm_dev", baseURI_zm_dev);


            return baseURI;
        }
    }


}