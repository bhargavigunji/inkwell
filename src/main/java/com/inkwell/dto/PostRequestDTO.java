package com.inkwell.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostRequestDTO {

    private String title;
    private String content;
    private String coverImage;
    private Long categoryId;
    private List<Long> tagIds;
}
