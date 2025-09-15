package utilities;

import org.testng.ISuite;
import org.testng.ISuiteListener;
import config.BaseConfig;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;

public class BaseConfigListener implements ISuiteListener {

    @Override
    public void onFinish(ISuite suite) {
        try {
            BaseConfig baseConfig = BaseConfig.getInstance();
            Field[] fields = BaseConfig.class.getDeclaredFields();

            String directoryPath = "testData";
            String filePath = directoryPath + File.separator + "base_config_values.yaml";

            File directory = new File(directoryPath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            FileWriter writer = new FileWriter(filePath);

            for (Field field : fields) {
                if (java.lang.reflect.Modifier.isProtected(field.getModifiers())) {
                    field.setAccessible(true);
                    Object value = field.get(baseConfig);

                    // Convert field name to lowercase and remove underscores and spaces
                    String cleanedFieldName = field.getName()
                            .toLowerCase()
                            .replaceAll("[_\\s]", "");

                    writer.write(cleanedFieldName + ": " + value + "\n");
                }
            }

            writer.close();
            System.out.println("BaseConfig values have been written to: " + filePath);
        } catch (IllegalAccessException | IOException e) {
            e.printStackTrace();
        }
}}
