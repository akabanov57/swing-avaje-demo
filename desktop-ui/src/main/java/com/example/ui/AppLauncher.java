package com.example.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import io.avaje.inject.BeanScope;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;
import javax.swing.SwingUtilities;

public class AppLauncher {

  static void main() throws InterruptedException {
    System.setProperty("apple.laf.useScreenMenuBar", "true");
    System.setProperty("apple.awt.application.name", "Infra Manager");

    CountDownLatch windowClosedLatch = new CountDownLatch(1);

    try (BeanScope beanScope = BeanScope.builder().shutdownHook(true).build()) {
      SwingUtilities.invokeLater(() -> {
        FlatDarkLaf.setup();

        MainFrame mainFrame = beanScope.get(MainFrame.class);
        mainFrame.addWindowListener(new WindowAdapter() {
          @Override
          public void windowClosing(WindowEvent e) {
            mainFrame.dispose();
            windowClosedLatch.countDown();
          }
        });

        mainFrame.show();
      });

      // Поток main ждёт закрытия окна, удерживая BeanScope открытым
      windowClosedLatch.await();
    }
  }
}
