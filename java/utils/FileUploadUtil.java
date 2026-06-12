package utils;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class FileUploadUtil {

    public static String uploadFile(InputStream fileContent, String uploadPath, String fileName) {

        try {

            File dir = new File(uploadPath);

            if (!dir.exists()) {
                dir.mkdirs();
            }

            String finalPath = uploadPath + System.currentTimeMillis() + "_" + fileName;

            Files.copy(fileContent, Paths.get(finalPath), StandardCopyOption.REPLACE_EXISTING);

            return finalPath;

        }
        catch (Exception e) {

            e.printStackTrace();
        }

        return null;
    }
}