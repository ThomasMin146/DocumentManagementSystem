package sk.thomas.document.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import sk.thomas.document.dto.DocumentRequest;
import sk.thomas.document.dto.DocumentResponse;
import sk.thomas.document.model.Document;
import sk.thomas.document.service.DocumentService;

import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
public class DocumentController {

    @Value("${app.storage.path}")
    private String rootPath;

    private final DocumentService documentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> create(
            @RequestPart("file") MultipartFile file,
            @RequestPart("metadata") DocumentRequest request
    ) {
        Document document = documentService.create(file, request);

        URI location = URI.create("/documents/" + document.getId());

        return ResponseEntity
                .created(location)
                .body(mapToResponse(document));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getById(@PathVariable UUID id) {
        Document document = documentService.getById(id);

        return ResponseEntity.ok(mapToResponse(document));
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getAll() {
        List<Document> documents = documentService.getAll();

        List<DocumentResponse> response = documents.stream()
                .map(this::mapToResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        documentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable UUID id) {
        Document document = documentService.getById(id);


        Path path = Paths.get(rootPath)
                .resolve(document.getStoragePath());
        Resource resource = new FileSystemResource(path);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + document.getFileName() + "\"")
                .body(resource);
    }

    private DocumentResponse mapToResponse(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getName(),
                document.getDescription(),
                document.getFileName(),
                document.getContentType(),
                document.getSize(),
                document.getStatus().toString()
        );
    }


}
