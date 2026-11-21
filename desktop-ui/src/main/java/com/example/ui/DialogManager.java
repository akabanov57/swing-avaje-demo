package com.example.ui;

import io.avaje.inject.BeanScope;
import io.avaje.inject.Prototype;
import java.awt.Frame;

/**
 * Создаёт диалоги. Диалогов может быть много.
 * <p>
 * Сам сервис создаётся вместе с основным окном.
 *
 * @see MainFrame
 */
@Prototype
final class DialogManager {

  private final BeanScope beanScope;

  DialogManager(BeanScope beanScope) {
    this.beanScope = beanScope;
  }

  void showDiagnostics(Frame owner) {
    beanScope.get(DiagnosticsDialog.class).showDialog(owner);
  }
}
