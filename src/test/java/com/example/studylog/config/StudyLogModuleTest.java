package com.example.studylog.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

import com.example.studylog.cli.StudyLogCommandRunner;
import com.google.inject.Guice;
import com.google.inject.Injector;

public class StudyLogModuleTest {

  @Test
  public void injectorCreatesStudyLogCommandRunner() {
    Injector injector = Guice.createInjector(new StudyLogModule());
    StudyLogCommandRunner runner = injector.getInstance(StudyLogCommandRunner.class);

    assertNotNull(runner);
  }
}
