// src/main/java/com/shop/service/FileStorageService.java
package com.shop.service.file;

import com.shop.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path rootLocation; // Đường dẫn đến thư mục 'uploads'

    // Lấy đường dẫn từ file application.properties
    public FileStorageService(@Value("${file.upload-dir}") String uploadDir) {
        this.rootLocation = Paths.get(uploadDir);

        // Khởi tạo thư mục 'uploads' nếu nó chưa tồn tại
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Không thể khởi tạo thư mục lưu trữ", e);
        }
    }

    /**
     * Lưu file
     * @param file File được upload
     * @return Tên file (duy nhất) đã được lưu
     */
    public String store(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("File rỗng.");
            }

            // Lấy đuôi file (ví dụ: .jpg, .png)
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // Tạo tên file duy nhất (UUID) để tránh trùng lặp
            String uniqueFilename = UUID.randomUUID().toString() + extension;

            // Đường dẫn đầy đủ đến file
            Path destinationFile = this.rootLocation.resolve(Paths.get(uniqueFilename))
                    .normalize().toAbsolutePath();

            // Lưu file
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            // Trả về TÊN FILE (không phải đường dẫn đầy đủ)
            return uniqueFilename;

        } catch (IOException e) {
            throw new RuntimeException("Lưu file thất bại.", e);
        }
    }

    /**
     * Tạo đường dẫn URL đầy đủ (http://localhost:8081/uploads/ten-file.jpg)
     * @param filename Tên file
     * @return URL
     */
    public String getFileUrl(String filename) {
        // Tạo URL dựa trên request hiện tại
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/")
                .path(filename)
                .toUriString();
    }
}