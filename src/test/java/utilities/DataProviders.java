package utilities;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;

import org.testng.ITestContext;
import org.testng.annotations.DataProvider;

public class DataProviders {





    /**
     * DataProvider for wrib_BIZ KYC names by country
     * Returns country-specific names for KYC tests
     */
    @DataProvider(name = "wribBizKycNames")
    public Object[][] getwribBizKycNames() {
        ResourceBundle routes = ResourceBundle.getBundle("DynamicData_storage");
        
        return new Object[][]{
            {Map.of(
                "country", "ug",
                "first_name", routes.getString("ug.wrib_biz.first_name"),
                "middle_name", routes.getString("ug.wrib_biz.middle_name"),
                "last_name", routes.getString("ug.wrib_biz.last_name")
            )},
            {Map.of(
                "country", "gh", 
                "first_name", routes.getString("gh.wrib_biz.first_name"),
                "middle_name", routes.getString("gh.wrib_biz.middle_name"),
                "last_name", routes.getString("gh.wrib_biz.last_name")
            )},
            {Map.of(
                "country", "zm",
                "first_name", routes.getString("zm.wrib_biz.first_name"),
                "middle_name", routes.getString("zm.wrib_biz.middle_name"),
                "last_name", routes.getString("zm.wrib_biz.last_name")
            )}
        };
    }
    
    /**
     * Get wrib_BIZ KYC names for a specific country
     * @param country Country code (ug, gh, zm)
     * @return Map containing first_name, middle_name, last_name
     */
    public static Map<String, String> getwribBizKycNamesForCountry(String country) {
        ResourceBundle routes = ResourceBundle.getBundle("DynamicData_storage");
        String countryLower = country.toLowerCase();
        
        return Map.of(
            "first_name", routes.getString(countryLower + ".wrib_biz.first_name"),
            "middle_name", routes.getString(countryLower + ".wrib_biz.middle_name"),
            "last_name", routes.getString(countryLower + ".wrib_biz.last_name")
        );
    }
    


    //Data provider for User management services -User_Ussd
    @DataProvider(name="USSDTestData")
    public Object[][] USSDTestData() {

        return new Object[][]{
                {Map.of("phone_number","233 577553195","pincode","7755","nationalId","GHA-001526417-0","callerPhoneNumber","233 247439693")} ,

        };




    }

    //Data provider for existing user tests Services
    @DataProvider(name="existingUserTestData")
    public Object[][] existingUserTestData() {

        return new Object[][]{
                //l1 to l15 customer
              //  {Map.of("phoneNumber", "233 547336890", "pincode", "0000","kyc_id","65f96a6276274c1eb8c9cbbe","payment_method_id","65f96dbabff7b642642d8bc2")},
                {Map.of("phoneNumber", "233 247249176", "pincode", "2450","kyc_id","672be6afdf97fe4480af6be8","payment_method_id","672be755df97fe4480af6bf0")},

        };
    }


    @DataProvider(name="loan_levels")
    public Object[][] loan_levels(ITestContext context) {
        String Country = (String) context.getSuite().getAttribute("country");

        // Define loan levels data for different countries
        Map<String, Object[][]> countryLoanData = new HashMap<>();

        // Data for Ghana (gh)
        countryLoanData.put("gh", new Object[][]{
                {Map.of("loanLevel", "L2", "phoneNumber", "233 566460239", "pincode", "0138")},
                {Map.of("loanLevel", "L3", "phoneNumber", "233 546818235", "pincode", "7755")},
                {Map.of("loanLevel", "L4", "phoneNumber", "233 272847601", "pincode", "6157")},
              //  {Map.of("loanLevel", "wrib_BIZ", "phoneNumber", "233 546818235", "pincode", "7755")},
                // Add more levels (L6 to L16) for Ghana if needed
        });

        // Data for Uganda (ug)
        countryLoanData.put("ug", new Object[][]{
                {Map.of("loanLevel", "L2", "phoneNumber", "256 778607927", "pincode", "8545")},
                {Map.of("loanLevel", "L3", "phoneNumber", "233 546818235", "pincode", "7755")},
                {Map.of("loanLevel", "L4", "phoneNumber", "233 247333176", "pincode", "2230")},
             //   {Map.of("loanLevel", "wrib_BIZ", "phoneNumber", "233 247444176", "pincode", "2320")},
        });

        /// Data for Zambia (zm)
        countryLoanData.put("zm", new Object[][]{
                {Map.of("loanLevel", "L2", "phoneNumber", "260 750619707", "pincode", "2190")},
                {Map.of("loanLevel", "L3", "phoneNumber", "233 546818235", "pincode", "7755")},
                {Map.of("loanLevel", "L4", "phoneNumber", "233 247333176", "pincode", "2230")},
                //   {Map.of("loanLevel", "wrib_BIZ", "phoneNumber", "233 247444176", "pincode", "2320")},
        });

        // Ensure the country exists in the map and fetch its loan data
        Object[][] loanLevels = countryLoanData.get(Country);

        // If the country is not found in the map, throw an exception
        if (loanLevels == null) {
            throw new IllegalArgumentException("No loan data found for country: " + Country);
        }

        return loanLevels;
    }


    @DataProvider(name="old_loan_levels")
    public Object[][] old_loan_levels(ITestContext context) {
        String Country = (String) context.getSuite().getAttribute("country");
        ;
        if (Objects.equals(Country, "ug")) {
            return new Object[][]{
                    {Map.of("phoneNumber", "233 247249176", "pincode", "2450","kyc_id","672be6afdf97fe4480af6be8","payment_method_id","672be755df97fe4480af6bf0")},
            };
        } else {
            return new Object[][]{
                    {Map.of("phoneNumber", "233 247249176", "pincode", "2450","kyc_id","672be6afdf97fe4480af6be8","payment_method_id","672be755df97fe4480af6bf0")},
            };
        }
    }



    @DataProvider(name="Data")
    public Object[][] getAllData() throws IOException
    {
        String path=System.getProperty("user.dir")+"//testData//Userdata.xlsx";
        XLUtility xl=new XLUtility(path);

        int rownum=xl.getRowCount("Sheet1");
        int colcount=xl.getCellCount("Sheet1",1);

        String apidata[][]=new String[rownum][colcount];

        for(int i=1;i<=rownum;i++)
        {
            for(int j=0;j<colcount;j++)
            {
                apidata[i-1][j]= xl.getCellData("Sheet1",i, j);
            }
        }

        return apidata;
    }

    @DataProvider(name="UserNames")
    public Object[] getUserNames() throws IOException
    {
        String path=System.getProperty("user.dir")+"//testData//Userdata.xlsx";
        XLUtility xl=new XLUtility(path);

        int rownum=xl.getRowCount("Sheet1");

        String apidata[]=new String[rownum];

        for(int i=1;i<=rownum;i++)
        {
            apidata[i-1]= xl.getCellData("Sheet1",i, 1);

        }

        return apidata;
    }

}