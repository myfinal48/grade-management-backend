package com._projects.grade.util;

import com._projects.grade.model.core.MockNote;
import java.util.List;


public class MockDataGenerator {

    public static List<MockNote> generateMockNotes() {
        return List.of(
                new MockNote(1L, "INF301", "Algorithmique avancée", 16.0, 6),
                new MockNote(2L, "INF302", "Bases de données", 14.0, 6),
                new MockNote(3L, "INF303", "Développement Web", 18.0, 6),
                new MockNote(4L, "MATH205", "Maths discrètes", 12.0, 3),
                new MockNote(5L, "ANG101", "Anglais technique", 15.0, 3),
                new MockNote(6L, "PROJ401", "Projet intégrateur", 17.0, 6)
        );
    }
}
