package vn.daugia.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

@Service
public class MediaStorageService {
    private static final Set<String> ALLOWED_EXT = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");
    private final Path uploadDir;

    public MediaStorageService(@Value("${app.media-dir:media}") String mediaDir) {
        this.uploadDir = Path.of(mediaDir).toAbsolutePath().normalize().resolve("vat-pham");
    }

    public List<String> storeImages(MultipartFile[] files) {
        if (files == null || files.length == 0) return List.of();
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) continue;
            String orig = file.getOriginalFilename();
            String ext = "";
            if (orig != null) {
                int dot = orig.lastIndexOf('.');
                if (dot >= 0) ext = orig.substring(dot).toLowerCase(Locale.ROOT);
            }
            if (!ALLOWED_EXT.contains(ext)) {
                throw new BizException("Chỉ chấp nhận ảnh định dạng JPG, JPEG, PNG, WEBP hoặc GIF.");
            }
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new BizException("Tệp tải lên không phải là hình ảnh hợp lệ.");
            }
            try {
                Files.createDirectories(uploadDir);
                String name = UUID.randomUUID().toString().replace("-", "") + ext;
                Path target = uploadDir.resolve(name).normalize();
                if (!target.startsWith(uploadDir)) {
                    throw new BizException("Đường dẫn tệp không hợp lệ.");
                }
                try (InputStream in = file.getInputStream()) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                urls.add("/media/vat-pham/" + name);
            } catch (IOException ex) {
                throw new BizException("Không thể lưu tệp hình ảnh. Vui lòng thử lại.");
            }
        }
        return urls;
    }
}
