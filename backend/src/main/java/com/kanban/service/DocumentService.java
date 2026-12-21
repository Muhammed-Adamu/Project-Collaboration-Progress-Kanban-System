package com.kanban.service;

import com.kanban.dto.DocumentResponse;
import com.kanban.entity.ProjectDocument;
import com.kanban.entity.ProjectMember;
import com.kanban.entity.ProjectRole;
import com.kanban.entity.User;
import com.kanban.exception.ForbiddenException;
import com.kanban.exception.ProjectNotFoundException;
import com.kanban.repository.ProjectDocumentRepository;
import com.kanban.repository.ProjectMemberRepository;
import com.kanban.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentService {

    private final ProjectDocumentRepository documentRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final Path uploadRoot;

    public DocumentService(ProjectDocumentRepository documentRepository,
                           ProjectMemberRepository memberRepository,
                           UserRepository userRepository,
                           @Value("${app.upload-dir:uploads}") String uploadDir) {
        this.documentRepository = documentRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional
    public DocumentResponse upload(Long projectId, Long uploaderId, MultipartFile file, String category) {
        requireRole(projectId, uploaderId, Set.of(ProjectRole.LEADER, ProjectRole.MEMBER));
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        String original = Objects.requireNonNull(file.getOriginalFilename(), "File name is required");
        if (original.contains("..") || original.contains("/") || original.contains("\\")) {
            throw new IllegalArgumentException("Invalid file name");
        }
        String storedName = UUID.randomUUID() + "_" + original;
        Path projectDir = uploadRoot.resolve(String.valueOf(projectId));
        Path target = projectDir.resolve(storedName);
        try {
            Files.createDirectories(projectDir);
            file.transferTo(target.toAbsolutePath().toFile());
        } catch (IOException e) {
            throw new IllegalStateException("Could not store file", e);
        }

        ProjectDocument doc = new ProjectDocument();
        doc.setProjectId(projectId);
        doc.setUploaderId(uploaderId);
        doc.setFileName(original);
        doc.setStoredName(storedName);
        doc.setFilePath(target.toString());
        doc.setFileSize(file.getSize());
        doc.setCategory(category == null || category.isBlank() ? "General" : category);
        documentRepository.save(doc);
        return toResponse(doc);
    }

    public List<DocumentResponse> list(Long projectId, Long userId) {
        requireMembership(projectId, userId);
        return documentRepository.findByProjectIdOrderByUploadedAtDesc(projectId).stream()
                .map(this::toResponse)
                .toList();
    }

    public DocumentResponse metadata(Long projectId, Long documentId, Long userId) {
        requireMembership(projectId, userId);
        ProjectDocument doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ProjectNotFoundException("Document not found"));
        return toResponse(doc);
    }

    public Resource download(Long projectId, Long documentId, Long userId) {
        requireMembership(projectId, userId);
        ProjectDocument doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ProjectNotFoundException("Document not found"));
        Path file = uploadRoot.resolve(String.valueOf(projectId)).resolve(doc.getStoredName());
        if (!Files.exists(file)) {
            throw new ProjectNotFoundException("File is missing on the server");
        }
        return new FileSystemResource(file);
    }

    @Transactional
    public void delete(Long projectId, Long documentId, Long userId) {
        ProjectDocument doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ProjectNotFoundException("Document not found"));
        boolean leader = isLeader(projectId, userId);
        if (!leader && !doc.getUploaderId().equals(userId)) {
            throw new ForbiddenException("Only the uploader or team leader can delete this document");
        }
        try {
            Files.deleteIfExists(uploadRoot.resolve(String.valueOf(projectId)).resolve(doc.getStoredName()));
        } catch (IOException ignored) {
        }
        documentRepository.delete(doc);
    }

    private void requireRole(Long projectId, Long userId, Set<ProjectRole> roles) {
        ProjectMember membership = memberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this project"));
        if (!roles.contains(membership.getRole())) {
            throw new ForbiddenException("You do not have permission to upload documents");
        }
    }

    private void requireMembership(Long projectId, Long userId) {
        if (!memberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new ForbiddenException("You are not a member of this project");
        }
    }

    private boolean isLeader(Long projectId, Long userId) {
        return memberRepository.findByProjectIdAndUserId(projectId, userId)
                .map(ProjectMember::getRole)
                .filter(role -> role == ProjectRole.LEADER)
                .isPresent();
    }

    private DocumentResponse toResponse(ProjectDocument doc) {
        String uploaderName = userRepository.findById(doc.getUploaderId())
                .map(User::getRealName)
                .orElse("Unknown");
        return new DocumentResponse(
                doc.getId(),
                doc.getUploaderId(),
                doc.getFileName(),
                doc.getFileSize(),
                doc.getCategory(),
                uploaderName,
                doc.getUploadedAt()
        );
    }
}
