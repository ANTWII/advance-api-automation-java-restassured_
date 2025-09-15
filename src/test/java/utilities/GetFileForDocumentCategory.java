package utilities;

import org.testng.ITestContext;
import org.testng.annotations.Parameters;

import java.io.File;
import java.util.Optional;

import static utilities.GenerateFakeImage.generateFakeImage;

public class GetFileForDocumentCategory {

    /**
     * Helper method to retrieve file based on document category.
     * @param documentCategory
     * @param country
     * @return
     */
    public static File getFileForDocumentCategory(String documentCategory,String country) {
        String directoryPath = "testData/score/";
        File directory = new File(directoryPath);

        if (!directory.exists()) {
            directory.mkdir();
        }

        switch (documentCategory) {
            case "MTN":
            return new File(directoryPath + "mtn_statement-" + country + ".zip");
            case "AIRTEL":
                return new File(directoryPath + "airtel_statement.zip");
            case "POE":
                return new File(directoryPath + "POE.zip");
            case "POA":
                return new File(directoryPath + "POA.zip");
            case "BS":
                return new File(directoryPath + "financial_information-bank_statement-ug-v1.pdf.zip");
            case "empty":
                return new File(directoryPath + "empty.zip");
            case "no_docs.zip":
                return new File(directoryPath + "no_docs.zip");
            case "not_a_zip_lol.zip":
                return new File(directoryPath + "not_a_zip_lol.zip");
            case "not_an_image_lol.wrong.jpg":
                return new File(directoryPath + "not_an_image_lol.wrong.jpg");
            case "Too_large_photo.zip":
                return new File(directoryPath + "Too_large_photo.zip");
            case "too_many_files.zip":
                return new File(directoryPath + "too_many_files.zip");
            case "zip_file_with_jpg_ext.jpg.zip":
                return new File(directoryPath + "zip_file_with_jpg_ext.jpg.zip");
            case "zip_with_illegal_image_file.zip":
                return new File(directoryPath + "zip_with_illegal_image_file.zip");

            default:
                return null; // Return null for invalid categories
        }
    }



    public static  File get_invalid_score_Documents(String country, String invalidfilecategory) {

        String directoryPath = "testData/score/";
        File directory = new File(directoryPath);

        if (!directory.exists()) {
            directory.mkdir();
        }

        switch (invalidfilecategory) {
            case "too_many_files":
                return new File(directoryPath + "too_many_files.zip");
            case "no_docs":
                return new File(directoryPath + "no_docs.zip");
            case "not_a_zip_lol":
                return new File(directoryPath + "not_a_zip_lol.zip");
            case "largeFileSize":
                return new File(directoryPath + "Too_large_files.zip");
            case "zip_file_with_jpg_ext.jpg":
                return new File(directoryPath + "zip_file_with_jpg_ext.jpg.zip");
            case "zip_with_illegal_image_file":
                return new File(directoryPath + "zip_with_illegal_image_file.zip");
            case "mtn_statement":
                return new File(directoryPath + "mtn_statement_name_mismatch-" + country + ".pdf");
            case "airtel_statement":
                return new File(directoryPath + "airtel_statement_name_mismatch-" + country + ".pdf");

            default:
                return new File(directoryPath + "");

        }
    }



    /**
     * Helper method to retrieve file based on document category.
     */


        public static  File getkybFileForCategory(String documentCategory, String country) {

            String directoryPath = "testData/kyb/";
            File directory = new File(directoryPath);

        if (!directory.exists()) {
            directory.mkdir();
        }

        switch (documentCategory) {
            case "mtn_statement":
                return new File(directoryPath + "mtn_statement-" + country + ".pdf");
            case "financial_document":
                return new File(directoryPath + "financial_document-ug.pdf");

            default:
                return new File(directoryPath + "valid_document.pdf");

        }
    }




    /**
     * Helper method to retrieve file based on document category.
     */


    public static  File getkybinvalidDocuments(String country, String invalidfilecategory) {

        String directoryPath = "testData/kyb/";
        File directory = new File(directoryPath);

        if (!directory.exists()) {
            directory.mkdir();
        }

        switch (invalidfilecategory) {
            case "maxnumberPages-gh":
                return new File(directoryPath + "300-pages-TESTFILE.pdf");
            case "maxnumberPages-ug":
                return new File(directoryPath + "300-pages-TESTFILE.pdf");
            case "largeFileSize":
                return new File(directoryPath + "11MB-TESTFILE.pdf");

            case "invalidImageFormat":
                return new File(directoryPath + "badimageformat.tiff");

            case "mtn_statement":
                return new File(directoryPath + "mtn_statement_name_mismatch-" + country + ".pdf");
            case "financial_document":
                return new File(directoryPath + "airtel_statement_name_mismatch-" + country + ".pdf");

            default:
                return new File(directoryPath + "");

        }
    }


    /**
     * Helper method to retrieve a file based on a category or generate one if necessary.
     */
    public static File uploadkycfile(String fileType) {
        String directoryPath = "testData/kyc/";
        File directory = new File(directoryPath);

        if (!directory.exists()) {
            directory.mkdir();
        }

        switch (fileType) {

            case "png":
                generateFakeImage("valid_image_png", directoryPath,"png");

                return new File(directoryPath + "valid_image_png.png");

            case "jpg":
                generateFakeImage("valid_image_jpg", directoryPath,"jpg");
                return new File(directoryPath + "valid_image_jpg.jpg");

            case "gif":
                generateFakeImage("image_gif", directoryPath,"gif");
                return new File(directoryPath + "image_gif.gif");

            case "bmp":
                generateFakeImage("image_bmp", directoryPath,"bmp");
                return new File(directoryPath + "image_bmp.bmp");
            case "pdf":
                return new File(directoryPath + "dummypdf.pdf");
            case "txt":
                return new File(directoryPath + "dummytxt.txt");
            case "emptyzip":
                return new File(directoryPath + "empty.zip");
            case "illegalzip":
                return new File(directoryPath + "zip_with_illegal_image_file.zip");



            default:
                return null; // Return null for invalid categories
        }
    }



}

