package com._projects.grade.dto.core;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MockNoteDto {
    private String codeUe;
    private String matiereName;
    private Double valeur;
    private Integer credit;
    private String mention; // Mention par matière
}
