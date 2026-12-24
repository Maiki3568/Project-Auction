package vn.daugia.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

@Service
public class MediaStorageService {
    private static final Set<String> ALLOWED_EXT = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");
    private static final String URL_PREFIX = "/media/vat-pham/";
    private final Path uploadDir;

    public MediaStorageService(@Value("${app.media-dir:media}") String mediaDir) {
        this.uploadDir = Path.of(mediaDir).toAbsolutePath().normalize().resolve("vat-pham");
    }

    public void validateImages(MultipartFile[] files) {
        if (files == null || files.length == 0) return;
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) continue;
            String ext = extractExt(file.getOriginalFilename());
            if (!ALLOWED_EXT.contains(ext)) {
                throw new BizException("Chỉ chấp nhận ảnh định dạng JPG, JPEG, PNG, WEBP hoặc GIF.");
            }
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new BizException("Tệp tải lên không phải là hình ảnh hợp lệ.");
            }
            if (!hasValidMagicBytes(file, ext)) {
                throw new BizException("Nội dung tệp tải lên không khớp định dạng hình ảnh hợp lệ.");
            }
        }
    }

    public List<String> storeImages(MultipartFile[] files) {
        if (files == null || files.length == 0) return List.of();
        validateImages(files);
        List<String> urls = new ArrayList<>();
        try {
            Files.createDirectories(uploadDir);
            for (MultipartFile file : files) {
                if (file == null || file.isEmpty()) continue;
                String ext = extractExt(file.getOriginalFilename());
                String name = UUID.randomUUID().toString().replace("-", "") + ext;
                Path target = uploadDir.resolve(name).normalize();
                if (!target.startsWith(uploadDir)) {
                    throw new BizException("Đường dẫn tệp không hợp lệ.");
                }
                try (InputStream in = file.getInputStream()) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                urls.add(URL_PREFIX + name);
            }
            return urls;
        } catch (IOException ex) {
            deleteStoredImages(urls);
            throw new BizException("Không thể lưu tệp hình ảnh. Vui lòng thử lại.");
        } catch (RuntimeException ex) {
            deleteStoredImages(urls);
            throw ex;
        }
    }

    public void deleteStoredImages(List<String> urls) {
        if (urls == null || urls.isEmpty()) return;
        for (String url : urls) {
            if (url == null || !url.startsWith(URL_PREFIX)) continue;
            String name = url.substring(URL_PREFIX.length());
            if (name.isEmpty() || name.contains("/") || name.contains("\\")) continue;
            Path target = uploadDir.resolve(name).normalize();
            if (!target.startsWith(uploadDir)) continue;
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
                // Best-effort cleanup of orphan upload
            }
        }
    }

    private static String extractExt(String orig) {
        if (orig == null) return "";
        int dot = orig.lastIndexOf('.');
        return dot >= 0 ? orig.substring(dot).toLowerCase(Locale.ROOT) : "";
    }

    private static boolean hasValidMagicBytes(MultipartFile file, String ext) {
        byte[] head = new byte[12];
        int read;
        try (InputStream in = file.getInputStream()) {
            read = in.read(head);
        } catch (IOException ex) {
            return false;
        }
        if (read < 6) return false;
        return switch (ext) {
            case ".jpg", ".jpeg" -> read >= 3
                    && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF;
            case ".png" -> read >= 8
                    && (head[0] & 0xFF) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G'
                    && head[4] == 0x0D && head[5] == 0x0A && head[6] == 0x1A && head[7] == 0x0A;
            case ".gif" -> {
                String sig = new String(head, 0, 6, StandardCharsets.US_ASCII);
                yield "GIF87a".equals(sig) || "GIF89a".equals(sig);
            }
            case ".webp" -> read >= 12
                    && "RIFF".equals(new String(head, 0, 4, StandardCharsets.US_ASCII))
                    && "WEBP".equals(new String(head, 8, 4, StandardCharsets.US_ASCII));
            default -> false;
        };
    }
}
