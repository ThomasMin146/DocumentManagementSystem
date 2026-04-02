package sk.thomas.document.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import sk.thomas.document.dto.DocumentRequest;
import sk.thomas.document.enumeration.DocumentStatus;
import sk.thomas.document.model.Document;
import sk.thomas.document.repository.DocumentRepository;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {

    @Value("${app.storage.path}")
    private String rootPath;
    private final DocumentRepository repository;

    @Transactional
    public Document create(MultipartFile file, DocumentRequest request) {

        // 1. store file
        String storagePath = saveFile(file);

        // 2. calculate checksum
        String checksum = calculateChecksum(file);

        // 3. build entity
        Document document = Document.builder()
                .name(request.name())
                .description(request.description())
                .fileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .size(file.getSize())
                .storagePath(storagePath)
                .checksum(checksum)
                .status(DocumentStatus.ACTIVE)
                .build();

        // 4. persist
        return repository.save(document);
    }

    public Document getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));
    }

    public List<Document> getAll() {
        return repository.findAll();
    }

    public void delete(UUID id) {
        Document document = getById(id);

        // optional: also delete file from storage
        deleteFile(document.getStoragePath());

        repository.delete(document);
    }

    private String saveFile(MultipartFile file) {
        try {
            Path root = Paths.get(rootPath);
            Files.createDirectories(root);

            String original = Paths.get(file.getOriginalFilename())
                    .getFileName()
                    .toString();

            String fileName = UUID.randomUUID() + "_" + original;
            Path path = root.resolve(fileName);

            try (InputStream is = file.getInputStream()) {
                Files.copy(is, path, StandardCopyOption.REPLACE_EXISTING);
            }

            return root.relativize(path).toString();

        } catch (Exception e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    private void deleteFile(String path) {
        try {
            Files.deleteIfExists(Path.of(path));
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete file", e);
        }
    }

    private String calculateChecksum(MultipartFile file) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] bytes = digest.digest(file.getInputStream().readAllBytes());

            return HexFormat.of().formatHex(bytes);

        } catch (Exception e) {
            throw new RuntimeException("Checksum calculation failed", e);
        }
    }
}
