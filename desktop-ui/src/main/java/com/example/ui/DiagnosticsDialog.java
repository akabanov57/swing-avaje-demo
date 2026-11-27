package com.example.ui;

import com.example.core.model.SystemSummary;
import com.example.core.service.DiagnosticsService;
import io.avaje.inject.External;
import io.avaje.inject.Prototype;
import jakarta.inject.Inject;
import java.awt.Dimension;
import java.awt.Frame;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JTextField;
import net.miginfocom.swing.MigLayout;

@Prototype
final class DiagnosticsDialog {

  private final DiagnosticsService diagnosticsService;

  @Inject
  DiagnosticsDialog(@External DiagnosticsService diagnosticsService) {
    this.diagnosticsService = diagnosticsService;
  }

  void showDialog(Frame owner) {
    JDialog dialog = new JDialog(owner, "Диагностика кластера", true);
    dialog.setLayout(new MigLayout("wrap 2, insets 20, gap 12 10", "[right][grow, fill]"));

    SystemSummary summary = diagnosticsService.fetchDiagnostics();

    dialog.add(new JLabel("Окружение:"));
    dialog.add(createReadOnlyField(summary.environmentName()));

    dialog.add(new JLabel("Ядро / Графика:"));
    dialog.add(createReadOnlyField(summary.kernelVersion()));

    dialog.add(new JLabel("Активные потоки JVM:"));
    dialog.add(createReadOnlyField(String.valueOf(summary.activeConnections())));

    dialog.add(new JLabel("Память (RAM) JVM:"));
    dialog.add(createReadOnlyField(
        String.format("%.1f ГБ / %.1f ГБ", summary.memoryUsedGb(), summary.memoryTotalGb())
    ));

    JButton closeButton = new JButton("Закрыть");
    closeButton.addActionListener(_ -> dialog.dispose());
    dialog.add(closeButton, "span 2, tag ok, gaptop 10");

    dialog.pack();
    dialog.setMinimumSize(new Dimension(420, dialog.getHeight()));
    dialog.setLocationRelativeTo(owner);
    dialog.setVisible(true);
  }

  private JTextField createReadOnlyField(String value) {
    JTextField field = new JTextField(value);
    field.setEditable(false);
    return field;
  }
}
