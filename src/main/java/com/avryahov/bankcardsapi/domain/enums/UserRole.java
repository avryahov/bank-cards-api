package com.avryahov.bankcardsapi.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserRole {
  ADMIN("Администратор"),
  USER("Пользователь");

  private final String value;
}
