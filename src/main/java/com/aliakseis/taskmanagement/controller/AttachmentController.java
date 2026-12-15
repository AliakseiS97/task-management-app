package com.aliakseis.taskmanagement.controller;

import com.aliakseis.taskmanagement.dto.attachment.AttachmentFileDto;
import com.aliakseis.taskmanagement.dto.attachment.AttachmentResponseDto;
import com.aliakseis.taskmanagement.service.AttachmentService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/attachments")
@RequiredArgsConstructor
public class AttachmentController {
    private final AttachmentService attachmentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AttachmentResponseDto upload(
            Authentication authentication,
            @RequestParam Long taskId,
            @RequestPart("file") MultipartFile file
    ) {
        return attachmentService.upload(authentication.getName(), taskId, file);
    }

    @GetMapping
    public List<AttachmentResponseDto> getAllByTask(
            Authentication authentication,
            @RequestParam Long taskId,
            @PageableDefault(size = 20, sort = "uploadDate") Pageable pageable
    ) {
        return attachmentService.getAllByTask(authentication.getName(), taskId, pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> download(Authentication authentication, @PathVariable Long id) {
        AttachmentFileDto file = attachmentService.download(authentication.getName(), id);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(file.filename(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(toMediaType(file.contentType()))
                .contentLength(file.content().length)
                .body(file.content());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication, @PathVariable Long id) {
        attachmentService.delete(authentication.getName(), id);
    }

    private MediaType toMediaType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        try {
            return MediaType.parseMediaType(contentType);
        } catch (InvalidMediaTypeException e) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}
