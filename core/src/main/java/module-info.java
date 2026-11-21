module swing.avaje.demo.core {
  requires io.avaje.inject;
  requires jakarta.inject;
  exports com.example.core.model;
  exports com.example.core.service;
  provides io.avaje.inject.spi.InjectExtension with com.example.core.internal.InternalModule;
}