package com.aliakseis.taskmanagement.dto.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommentRequestDto(
        @NotNull Long taskId,
        @NotBlank @Size(max = 1000) String text
) {
}
