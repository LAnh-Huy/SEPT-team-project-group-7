package com.rentmate.services.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.services.ImageService;

@Service
public class ImageServiceImpl implements ImageService {

    private static final String UPLOAD_DIR = "src/main/resources/img/uploads/";
    
    private MyFilenameFilter myFilenameFilter = new MyFilenameFilter();
    private String[] fileList = myFilenameFilter.directory.list(myFilenameFilter);

    @Override
    public String saveImage(MultipartFile file) throws IOException {
        // Create upload directory if it doesn't exist - use absolute path
        Path uploadDirPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);
        File uploadDir = uploadDirPath.toFile();
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String uniqueFilename = UUID.randomUUID().toString() + extension;
        
        // Save file with absolute path
        Path path = uploadDirPath.resolve(uniqueFilename);
        byte[] bytes = file.getBytes();
        Files.write(path, bytes);
        
        // Return absolute path for consistency
        return path.toAbsolutePath().toString();
    }

    @Override
    public String updateImage(MultipartFile file, String currentImageUrl) throws IOException {
        String fileName = generateFileName(file.getOriginalFilename());
        try {
            String imageUrl = saveImage(file);

            if (currentImageUrl != null) {
                String oldFileName = findImage(currentImageUrl);
                deleteImage(oldFileName);
            }
            return imageUrl;
        } catch (IOException e) {
            deleteImage(fileName);
            throw new RuntimeException("Error uploading image, changes rolled back", e);
        }
    }

    @Override
    public List<String> saveMultipleImages(List<MultipartFile> files) throws IOException {
        List<String> imageNames = new ArrayList<>();
        List<String> savedFileNames = new ArrayList<>();
        try {
            for (MultipartFile file : files) {
                String fileName = generateFileName(file.getOriginalFilename());
                savedFileNames.add(fileName);

                String imageName = saveImage(file);
                imageNames.add(imageName);
            }
            return imageNames;
        } catch (IOException e) {
            for (String fileName : savedFileNames) {
                deleteImage(fileName);
            }
            throw new IOException("Error uploading images, changes rolled back", e);
        }
    }

    @Override
    public void deleteImage(String name) throws IOException {

        if (StringUtils.isEmpty(name)) {
            throw new IOException("Invalid file name");
        }
        String fileName = findImage(name);
        if (fileName != null) {
            File imageFile = new File(fileName);
            imageFile.delete();
        }
    }

    @Override
    public String findImage(String imageName) {
        String fileName = "";
        myFilenameFilter.setInitials(imageName);
        if (fileList == null) {
            return null;
        } else {
            for (String s : fileList) {
                fileName = s;
            }
        }
        return fileName;
    }

}
