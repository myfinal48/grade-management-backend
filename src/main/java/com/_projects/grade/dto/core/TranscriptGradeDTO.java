package com._projects.grade.dto.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TranscriptGradeDTO {
    private String code;
    private String majorName;
    private Double value;
    private Integer credit;
    private String mention; // Mention par matière
} 