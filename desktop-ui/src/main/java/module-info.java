module swing.avaje.demo.desktop.ui {
  requires com.formdev.flatlaf;
  requires com.miglayout.swing;
  requires io.avaje.inject;
  requires jakarta.inject;
  requires java.datatransfer;
  requires java.desktop;
  requires swing.avaje.demo.core.api;
  provides io.avaje.inject.spi.InjectExtension with com.example.ui.UiModule;
}