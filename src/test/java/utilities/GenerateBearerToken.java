package utilities;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;



public class GenerateBearerToken {
    public static String generateBearerToken(String token,String enviroment) {
        String command = new String();
        //generating bearer token from the refresh token
        String BearerToken = "";
        try {
            // Command to be executed
            if(enviroment.equals("stg")){
                // Execute command
                command = " node main.js --profile stg --token " + token;

            }


            else if (enviroment.equals("dev"))
            {
                command = " node main.js --profile dev --token " + token;

            }
            Process process = Runtime.getRuntime().exec(command);

            // Optional: Read output from the command
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder(); // Create a StringBuilder to store the output

            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n"); // Append each line to the StringBuilder
            }

            String commandOutput = output.toString(); // Store the output in a variable
            // Extracting the value enclosed in single quotes after "accessToken: '"
            String AToken = commandOutput;
            int start = AToken.indexOf("accessToken: '") + "accessToken: '".length();
            int end = AToken.indexOf("'", start);

            BearerToken = AToken.substring(start, end);

            // Display the output if needed
            System.out.println(BearerToken);
            // Wait for the command to complete
            process.waitFor();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        return BearerToken;

    }
}
