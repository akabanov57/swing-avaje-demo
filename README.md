# Swing + Avaje Inject Demo

A demonstration multi-module desktop application on **Java 21+** showcasing how to build a
modern cross-platform GUI (Linux, macOS) without dependencies on system GTK 3 /
GTK 4 libraries, with an eye toward reusing business logic on Android.

---
## Motivation
Challenges in maintaining JavaFX and its prolonged transition to GTK 4—if such a transition happens at all—led to a search for alternatives.


## What Is Demonstrated in the Project

### 1. Clean Multi-Module Architecture (`core-api` / `core` / `desktop-ui`)

* **`core-api`** — pure contracts: data models (`record`) and service interfaces with no dependencies
  on DI frameworks or UI toolkits.
* **`core`** — synchronous implementation of business logic (including gathering real system metrics via
  `java.lang.management`) and bean registration using **Avaje Inject**. Attached to the UI module
  strictly as `runtimeOnly`, which speeds up incremental builds and prevents implementation details from leaking
  into the UI.
* **`desktop-ui`** — a graphical user interface built on **Swing**, **FlatLaf**, and **MiGLayout**, depending
  exclusively on `core-api` at compile time.

### 2. Reflection-Free Compile-Time Dependency Injection (Avaje Inject)

* **Compile-time dependency graph generation** via `avaje-inject-generator` (zero
  classpath scanning overhead at startup).
* **Cross-module wiring** using `@InjectModule` in `package-info.java`.
* **Lazy creation of UI components** with `@Prototype` and `DialogManager`:
    * The main window (`MainFrame`) is created strictly on the Event Dispatch Thread (**EDT**) only
      after the `FlatLightLaf.setup()` theme has been initialized.
    * Dialog windows (`DiagnosticsDialog`) are instantiated only when opened and are reclaimed
      by the garbage collector after closing.
* **Proper container lifecycle:** closing `BeanScope` on application shutdown
  via `try-with-resources`, `CountDownLatch`, and macOS system menu interception
  (`Desktop.setQuitHandler`).

### 3. Modern Swing Without GTK Dependencies

* **FlatLaf** — a modern look-and-feel (light and dark themes with on-the-fly switching), vector
  scaling (HiDPI / Retina), and integration with the macOS system menu bar
  (`apple.laf.useScreenMenuBar`). Rendering is performed via Java2D, completely eliminating
  GTK 3 / GTK 4 version conflicts on modern Linux distributions.
* **Composition over inheritance from `JFrame`** — `MainFrame` encapsulates `JFrame` internally
  without polluting the class's public API with hundreds of AWT/Swing methods.
* **MiGLayout** — declarative grid-based layout with automatic adaptation of spacing and
  button ordering to OS guidelines.

### 4. Non-Blocking UI on Virtual Threads and Cooperative Cancellation

* **Synchronous `core` + asynchronous UI calls:** services remain simple and synchronous, while the UI
  runs long-running operations on virtual threads (`Thread.startVirtualThread`) and returns results
  to the EDT via `SwingUtilities.invokeLater`.
* **Cancellation of long-running operations:** while data is loading in the table or diagnostics are being gathered in a dialog,
  the user can click **Cancel** or close the window—`Thread.interrupt()` is triggered,
  and the service cleanly aborts execution by checking `Thread.currentThread().isInterrupted()` and
  throwing `InterruptedException`.

---

## Project Structure

```text
swing-avaje-demo/
├── settings.gradle.kts
├── build.gradle.kts
├── core-api/                       # Contracts (models and service interfaces)
│   └── src/main/java/com/example/core/
│       ├── model/
│       │   ├── ServerNode.java
│       │   └── SystemSummary.java
│       └── service/
│           ├── NodeInventoryService.java
│           └── DiagnosticsService.java
├── core/                           # Service implementations and CoreModule DI module
│   └── src/main/java/com/example/core/
│       └── service/
│           ├── DefaultNodeInventoryService.java
│           └── DefaultDiagnosticsService.java
└── desktop-ui/                     # Desktop UI (Swing + FlatLaf + MiGLayout)
    └── src/main/java/com/example/ui/
        ├── AppLauncher.java        # Entry point, EDT management, and BeanScope lifecycle
        ├── DialogManager.java      # Lazy dialog launching from the DI container
        ├── MainFrame.java          # Main window with menu, table, and load cancellation
        ├── NodeTableModel.java     # Table model for nodes
        └── DiagnosticsDialog.java  # Modal dialog with real JVM/OS metrics
```

---

## Requirements and Running

* **JDK 21** or newer (uses `record`, `switch` expressions, and virtual threads).
* **Gradle 8.5+** (or the included Gradle Wrapper `./gradlew`).

### Running from the Terminal

```bash
./gradlew :desktop-ui:run
```

### Clean Build (to regenerate DI modules)

```bash
./gradlew clean :desktop-ui:run
```

---

## Testing Application Scenarios

1. **Asynchronous loading and cancellation in the table:** on startup or when clicking **Refresh**,
   a background load of the node list (3 seconds) begins. While loading is in progress, the UI remains
   responsive and the **Cancel** button interrupts the virtual thread.
2. **Real diagnostics and cancellation upon closing the dialog:** selecting **Tools → Diagnostics
   Summary...** from the menu (or clicking **Diagnostics...**) opens a dialog that collects
   real data about the host, OS, thread count, and JVM memory in the background. Closing the dialog before collection finishes
   cleanly interrupts the background task.
3. **Theme switching:** the **Tools → Toggle Theme** menu item instantly switches
   the interface between `FlatLightLaf` and `FlatDarkLaf`.
