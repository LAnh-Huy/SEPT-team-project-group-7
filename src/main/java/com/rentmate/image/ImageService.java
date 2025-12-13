package com.rentmate.image;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface ImageService {
    String saveImage( MultipartFile file) throws IOException;

    String updateImage(MultipartFile file, String currentImageUrl) throws IOException;

    List<String> saveMultipleImages(List<MultipartFile> files) throws IOException;

    void deleteImage(String name) throws IOException;

    String findImage(String imageName);

    default String generateFileName(String originalFileName) {
        return UUID.randomUUID() + "." + StringUtils.getFilenameExtension(originalFileName);
    }
    /* 
    default String getImageUrl(String bucketName, String name) {
        return String.format("https://firebasestorage.googleapis.com/v0/b/%s/o/%s?alt=media", bucketName, name);
    }*/

    default String getFileNameFromUrl(String imageUrl) {
        return imageUrl.substring(imageUrl.lastIndexOf("/") + 1).split("\\?")[0];
    }

}
