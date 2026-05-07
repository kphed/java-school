package com.example.studylog.storage.dto;

final class DataHelper {
  private DataHelper() {
  }

  public static boolean isValidUUID(String uuid) {
    try {
      java.util.UUID.fromString(uuid);

      return true;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }
}
