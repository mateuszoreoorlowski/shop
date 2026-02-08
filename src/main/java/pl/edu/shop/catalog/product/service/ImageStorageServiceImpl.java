package pl.edu.shop.catalog.product.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.edu.shop.config.AppProperties;
import pl.edu.shop.exception.BadRequestException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageStorageServiceImpl implements ImageStorageService {

    private final AppProperties props;

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BadRequestException("File is empty");

        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (!contentType.startsWith("image/")) throw new BadRequestException("Only image uploads are allowed");

        String ext = guessExt(file.getOriginalFilename());
        String name = UUID.randomUUID() + ext;

        Path dir = Paths.get(props.getStorage().getUploadDir());
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(name);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new BadRequestException("Cannot store file");
        }

        return "/uploads/" + name;
    }

    private String guessExt(String filename) {
        if (filename == null) return ".bin";
        int idx = filename.lastIndexOf('.');
        if (idx < 0) return ".bin";
        String ext = filename.substring(idx).toLowerCase();
        if (ext.length() > 6) return ".bin";
        return ext;
    }
}
