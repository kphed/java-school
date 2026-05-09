package com.example.studylog.config;

import java.io.PrintWriter;
import java.nio.file.Path;

import com.example.studylog.config.annotations.SessionsFilePath;
import com.example.studylog.config.annotations.StderrPrintWriter;
import com.example.studylog.config.annotations.StdoutPrintWriter;
import com.example.studylog.config.annotations.TopicsFilePath;
import com.example.studylog.storage.JsonStudyLogRepository;
import com.example.studylog.storage.StudyLogRepository;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;

public class StudyLogModule extends AbstractModule {
  @Override
  protected void configure() {
    bind(StudyLogRepository.class).to(JsonStudyLogRepository.class);
  }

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

  @Provides
  @StdoutPrintWriter
  static PrintWriter provideStdoutPrintWriter() {
    return new PrintWriter(System.out, true);
  }

  @Provides
  @StderrPrintWriter
  static PrintWriter provideStderrPrintWriter() {
    return new PrintWriter(System.err, true);
  }
}
