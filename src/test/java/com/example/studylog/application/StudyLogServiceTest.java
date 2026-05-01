package com.example.studylog.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.example.studylog.storage.InMemoryStudyLogRepository;

public class StudyLogServiceTest {

    @Test
    public void repositoryReturnsValueSetAtConstruction() {
        InMemoryStudyLogRepository repository = new InMemoryStudyLogRepository();
        StudyLogService service = new StudyLogService(repository);

        assertEquals(repository, service.repository());
    }
}
