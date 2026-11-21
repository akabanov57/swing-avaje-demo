package com.example.ui;

import com.example.core.service.NodeInventoryService;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import io.avaje.inject.Prototype;
import jakarta.inject.Inject;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.WindowConstants;
import javax.swing.JLabel;
import net.miginfocom.swing.MigLayout;

@Prototype
final class MainFrame {

  private final JFrame frame;
  private final NodeInventoryService nodeInventoryService;
  private final DiagnosticsDialog diagnosticsDialog;
  private final NodeTableModel tableModel = new NodeTableModel();
  private boolean darkTheme = true;

  @Inject
  MainFrame(NodeInventoryService nodeInventoryService, DiagnosticsDialog diagnosticsDialog) {
    this.nodeInventoryService = nodeInventoryService;
    this.diagnosticsDialog = diagnosticsDialog;
    this.frame = new JFrame();

    initWindow();
    initMenuBar();
    initContent();
    reloadData();
  }

  public void show() {
    frame.setVisible(true);
  }

  public void dispose() {
    frame.dispose();
  }

  public void addWindowListener(WindowAdapter listener) {
    frame.addWindowListener(listener);
  }

  private void initWindow() {
    frame.setTitle("Управление инфраструктурой");
    frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    frame.setSize(820, 480);
    frame.setLocationRelativeTo(null);
  }

  private void initMenuBar() {
    JMenuBar menuBar = new JMenuBar();

    JMenu fileMenu = new JMenu("Файл");
    JMenuItem refreshItem = new JMenuItem("Обновить таблицу");
    refreshItem.addActionListener(_ -> reloadData());

    JMenuItem exitItem = new JMenuItem("Выход");
    exitItem.addActionListener(_ ->
        frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING))
    );

    fileMenu.add(refreshItem);
    fileMenu.addSeparator();
    fileMenu.add(exitItem);

    JMenu toolsMenu = new JMenu("Инструменты");
    JMenuItem diagnosticsItem = new JMenuItem("Сводка диагностики...");
    diagnosticsItem.addActionListener(_ -> diagnosticsDialog.showDialog(frame));

    JMenuItem toggleThemeItem = new JMenuItem("Переключить тему (Светлая / Тёмная)");
    toggleThemeItem.addActionListener(_ -> toggleTheme());

    toolsMenu.add(diagnosticsItem);
    toolsMenu.add(toggleThemeItem);

    menuBar.add(fileMenu);
    menuBar.add(toolsMenu);
    frame.setJMenuBar(menuBar);
  }

  private void initContent() {
    JPanel rootPanel = new JPanel(new MigLayout("fill, insets 16", "[grow]", "[][grow][]"));

    JLabel headerLabel = new JLabel("Узлы инфраструктуры");
    headerLabel.putClientProperty("FlatLaf.styleClass", "h2");
    rootPanel.add(headerLabel, "wrap");

    JTable table = new JTable(tableModel);
    table.setAutoCreateRowSorter(true);
    table.setRowHeight(28);
    table.setShowHorizontalLines(true);

    JScrollPane scrollPane = new JScrollPane(table);
    rootPanel.add(scrollPane, "grow, wrap");

    JButton refreshBtn = new JButton("Обновить");
    refreshBtn.addActionListener(_ -> reloadData());

    JButton diagBtn = new JButton("Диагностика...");
    diagBtn.addActionListener(_ -> diagnosticsDialog.showDialog(frame));

    rootPanel.add(refreshBtn, "split 2, right");
    rootPanel.add(diagBtn);

    frame.setContentPane(rootPanel);
  }

  private void reloadData() {
    tableModel.setNodes(nodeInventoryService.loadNodes());
  }

  private void toggleTheme() {
    darkTheme = !darkTheme;
    if (darkTheme) {
      FlatDarkLaf.setup();
    } else {
      FlatLightLaf.setup();
    }
    FlatLaf.updateUI();
  }
}
