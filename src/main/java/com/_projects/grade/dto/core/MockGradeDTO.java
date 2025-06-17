package com._projects.grade.dto.core;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MockGradeDTO {
    private String codeUe;
    private String majorName;
    private Double value;
    private Integer credit;
    private String mention; // Mention par matière
}
