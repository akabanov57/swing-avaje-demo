module swing.avaje.demo.core {
  requires io.avaje.inject;
  requires jakarta.inject;
  requires swing.avaje.demo.core.api;
  requires java.management;
  provides io.avaje.inject.spi.InjectExtension with com.example.core.internal.InternalModule;
}