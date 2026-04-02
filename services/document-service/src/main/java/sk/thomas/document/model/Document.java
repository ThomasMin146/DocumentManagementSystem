package sk.thomas.document.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import sk.thomas.document.enumeration.DocumentStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String name;
    private String description;
    private String fileName;
    private String contentType;
    private long size;
    private String storagePath;
    private String checksum;
    @Enumerated(EnumType.STRING)
    private DocumentStatus status;
//    private Integer version;
//    private Boolean isLatestVersion;

    // audit
//    @CreatedBy
//    private UUID createdBy;
//    @LastModifiedBy
//    private UUID updatedBy;
//    @CreatedDate
//    private LocalDateTime createdAt;
//    @LastModifiedDate
//    private LocalDateTime updatedAt;
//    private LocalDateTime deletedAt; // soft delete

//    public void markAsDeleted() {
//        if (this.deletedAt != null) {
//            throw new IllegalStateException("Document already deleted");
//        }
//        this.deletedAt = LocalDateTime.now();
//        this.status = DocumentStatus.DELETED;
//    }

    public void updateContent(String fileName, String contentType, long size) {
        if (size <= 0) {
            throw new IllegalArgumentException("File size must be positive");
        }
        this.fileName = fileName;
        this.contentType = contentType;
        this.size = size;
    }
}
