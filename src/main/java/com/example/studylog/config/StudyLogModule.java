package com.example.studylog.config;

import java.nio.file.Path;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;

public class StudyLogModule extends AbstractModule {
  @Provides
  @TopicsFilePath
  static Path provideTopicsFilePath() {
    return Path.of("logs", "topics.json");
  }

  @Provides
  @SessionsFilePath
  static Path provideSessionsFilePath() {
    return Path.of("logs", "sessions.json");
  }
}
