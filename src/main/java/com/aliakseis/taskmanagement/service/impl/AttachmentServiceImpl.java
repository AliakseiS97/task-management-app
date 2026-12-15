package com.aliakseis.taskmanagement.service.impl;

import com.aliakseis.taskmanagement.dto.attachment.AttachmentFileDto;
import com.aliakseis.taskmanagement.dto.attachment.AttachmentResponseDto;
import com.aliakseis.taskmanagement.exception.BadRequestException;
import com.aliakseis.taskmanagement.exception.EntityNotFoundException;
import com.aliakseis.taskmanagement.mapper.AttachmentMapper;
import com.aliakseis.taskmanagement.model.Attachment;
import com.aliakseis.taskmanagement.model.Task;
import com.aliakseis.taskmanagement.repository.AttachmentRepository;
import com.aliakseis.taskmanagement.repository.TaskRepository;
import com.aliakseis.taskmanagement.service.AttachmentService;
import com.aliakseis.taskmanagement.service.DropboxService;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttachmentServiceImpl implements AttachmentService {
    private static final String DEFAULT_FILENAME = "file";
    private static final int MAX_FILENAME_LENGTH = 255;
    private static final int MAX_PATH_NAME_LENGTH = 100;

    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final DropboxService dropboxService;
    private final AttachmentMapper attachmentMapper;

    @Override
    @Transactional
    public AttachmentResponseDto upload(String email, Long taskId, MultipartFile file) {
        Task task = taskRepository.findByIdAndProjectOwnerEmail(taskId, email)
                .orElseThrow(() -> taskNotFound(taskId));
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File must not be empty");
        }
        String filename = toFilename(file.getOriginalFilename());
        String fileId = uploadToDropbox(taskId, filename, file);
        try {
            Attachment attachment = new Attachment();
            attachment.setTask(task);
            attachment.setDropboxFileId(fileId);
            attachment.setFilename(filename);
            attachment.setContentType(file.getContentType());
            attachment.setSize(file.getSize());
            return attachmentMapper.toDto(attachmentRepository.saveAndFlush(attachment));
        } catch (RuntimeException e) {
            deleteQuietly(fileId);
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttachmentResponseDto> getAllByTask(String email, Long taskId, Pageable pageable) {
        if (!taskRepository.existsByIdAndProjectOwnerEmail(taskId, email)) {
            throw taskNotFound(taskId);
        }
        return attachmentRepository.findAllByTaskId(taskId, pageable).stream()
                .map(attachmentMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AttachmentFileDto download(String email, Long id) {
        Attachment attachment = findOwnAttachment(email, id);
        byte[] content = dropboxService.download(attachment.getDropboxFileId());
        return new AttachmentFileDto(attachment.getFilename(), attachment.getContentType(),
                content);
    }

    @Override
    @Transactional
    public void delete(String email, Long id) {
        Attachment attachment = findOwnAttachment(email, id);
        dropboxService.delete(attachment.getDropboxFileId());
        attachmentRepository.delete(attachment);
    }

    private String uploadToDropbox(Long taskId, String filename, MultipartFile file) {
        String path = "/tasks/" + taskId + "/" + UUID.randomUUID() + "-" + toPathName(filename);
        try (InputStream content = file.getInputStream()) {
            return dropboxService.upload(path, content);
        } catch (IOException e) {
            throw new BadRequestException("Could not read uploaded file");
        }
    }

    private void deleteQuietly(String fileId) {
        try {
            dropboxService.delete(fileId);
        } catch (RuntimeException e) {
            log.error("Could not remove orphaned Dropbox file {}", fileId, e);
        }
    }

    private Attachment findOwnAttachment(String email, Long id) {
        return attachmentRepository.findByIdAndTaskProjectOwnerEmail(id, email)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Attachment not found with id: " + id));
    }

    private String toFilename(String originalFilename) {
        String name = StringUtils.getFilename(StringUtils.cleanPath(
                originalFilename == null ? "" : originalFilename));
        if (!StringUtils.hasText(name)) {
            return DEFAULT_FILENAME;
        }
        return name.length() > MAX_FILENAME_LENGTH
                ? name.substring(name.length() - MAX_FILENAME_LENGTH)
                : name;
    }

    private String toPathName(String filename) {
        String safe = filename.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_");
        return safe.length() > MAX_PATH_NAME_LENGTH
                ? safe.substring(safe.length() - MAX_PATH_NAME_LENGTH)
                : safe;
    }

    private EntityNotFoundException taskNotFound(Long taskId) {
        return new EntityNotFoundException("Task not found with id: " + taskId);
    }
}
