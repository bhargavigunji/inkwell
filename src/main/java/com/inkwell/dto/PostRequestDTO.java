package com.inkwell.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostRequestDTO {

    @NotBlank(message = " is required")
    @Size(max = 200, message = " must be at most 200 characters")
    private String title;
    @NotBlank(message = " is required")
    private String content;
    private String coverImage;
    @NotNull(message = " is required")
    private Long categoryId;
    private List<Long> tagIds;
}
