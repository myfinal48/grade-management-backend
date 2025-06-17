package com._projects.grade.util;

import com._projects.grade.model.core.MockGrade;
import java.util.List;


public class MockDataGenerator {

    public static List<MockGrade> generateMockNotes() {
        return List.of(
                new MockGrade(1L, "INF301", "Algorithmique avancée", 16.0, 6),
                new MockGrade(2L, "INF302", "Bases de données", 14.0, 6),
                new MockGrade(3L, "INF303", "Développement Web", 18.0, 6),
                new MockGrade(4L, "MATH205", "Maths discrètes", 12.0, 3),
                new MockGrade(5L, "ANG101", "Anglais technique", 15.0, 3),
                new MockGrade(6L, "PROJ401", "Projet intégrateur", 17.0, 6)
        );
    }
}
