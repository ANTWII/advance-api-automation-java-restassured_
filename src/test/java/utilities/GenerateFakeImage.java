package utilities;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class GenerateFakeImage {

    // Create a method to generate fake image file


    public static void generateFakeImage(String fileName, String directoryPath) {
        String fullPath = directoryPath + fileName;

        int width = 100;
        int height = 100;

        BufferedImage fakeImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                fakeImage.setRGB(x, y, 0xFF0000); // Setting color to red (RGB: 255, 0, 0)
            }
        }

        File fakeImageFile = new File(fullPath);
        try {
            ImageIO.write(fakeImage, "png", fakeImageFile);
            System.out.println("Image file created at: " + fullPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public static void generateFakeImage(String fileName, String directoryPath, String format) {
        String fullPath = directoryPath + File.separator + fileName + "." + format;

        int width = 100;
        int height = 100;

        // Create a blank image
        BufferedImage fakeImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                fakeImage.setRGB(x, y, 0xFF0000); // Setting color to red (RGB: 255, 0, 0)
            }
        }

        // Save the image in the specified format
        File fakeImageFile = new File(fullPath);
        try {
            boolean result = ImageIO.write(fakeImage, format, fakeImageFile);
            if (result) {
                System.out.println("Image file created at: " + fullPath);
            } else {
                System.out.println("No appropriate writer found for the format: " + format);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }




}
