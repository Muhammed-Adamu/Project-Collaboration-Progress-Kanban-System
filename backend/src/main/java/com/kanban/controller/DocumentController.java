package com.kanban.controller;

import com.kanban.dto.DocumentResponse;
import com.kanban.entity.User;
import com.kanban.repository.UserRepository;
import com.kanban.service.DocumentService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final UserRepository userRepository;

    public DocumentController(DocumentService documentService, UserRepository userRepository) {
        this.documentService = documentService;
        this.userRepository = userRepository;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> upload(@PathVariable Long projectId,
                                                   @RequestParam("file") MultipartFile file,
                                                   @RequestParam(value = "category", required = false) String category,
                                                   Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.upload(projectId, currentUserId(authentication), file, category));
    }

    @GetMapping
    public List<DocumentResponse> list(@PathVariable Long projectId, Authentication authentication) {
        return documentService.list(projectId, currentUserId(authentication));
    }

    @GetMapping("/{documentId}/download")
    public ResponseEntity<Resource> download(@PathVariable Long projectId,
                                             @PathVariable Long documentId,
                                             Authentication authentication) {
        Long userId = currentUserId(authentication);
        DocumentResponse meta = documentService.metadata(projectId, documentId, userId);
        Resource resource = documentService.download(projectId, documentId, userId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(meta.fileName()).build().toString())
                .body(resource);
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> delete(@PathVariable Long projectId,
                                       @PathVariable Long documentId,
                                       Authentication authentication) {
        documentService.delete(projectId, documentId, currentUserId(authentication));
        return ResponseEntity.noContent().build();
    }

    private Long currentUserId(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        return user.getId();
    }
}
