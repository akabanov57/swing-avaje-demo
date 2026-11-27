package com.example.ui;

import com.example.core.model.ServerNode;
import com.example.core.service.NodeInventoryService;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import io.avaje.inject.External;
import io.avaje.inject.Prototype;
import jakarta.inject.Inject;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.JLabel;
import net.miginfocom.swing.MigLayout;

@Prototype
final class MainFrame {

  private final JFrame frame;
  private final NodeInventoryService nodeInventoryService;
  private final DialogManager dialogManager;
  private final NodeTableModel tableModel = new NodeTableModel();

  private final AtomicReference<Thread> activeLoadThread = new AtomicReference<>();

  private JButton refreshBtn;
  private JButton cancelBtn;
  private JLabel statusLabel;

  private boolean darkTheme = true;

  @Inject
  MainFrame(@External NodeInventoryService nodeInventoryService, DialogManager dialogManager) {
    this.nodeInventoryService = nodeInventoryService;
    this.dialogManager = dialogManager;
    this.frame = new JFrame();

    initWindow();
    initMenuBar();
    initContent();
    reloadData();
  }

  void show() {
    frame.setVisible(true);
  }

  void dispose() {
    cancelLoading();
    frame.dispose();
  }

  void addWindowListener(WindowAdapter listener) {
    frame.addWindowListener(listener);
  }

  private void initWindow() {
    frame.setTitle("Управление инфраструктурой");
    frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    frame.setSize(820, 480);
    frame.setLocationRelativeTo(null);

    frame.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        cancelLoading();
      }
    });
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
    diagnosticsItem.addActionListener(_ -> dialogManager.showDiagnostics(frame));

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

    statusLabel = new JLabel("Готово");

    cancelBtn = new JButton("Отмена");
    cancelBtn.setVisible(false);
    cancelBtn.addActionListener(_ -> cancelLoading());

    refreshBtn = new JButton("Обновить");
    refreshBtn.addActionListener(_ -> reloadData());

    JButton diagBtn = new JButton("Диагностика...");
    diagBtn.addActionListener(_ -> dialogManager.showDiagnostics(frame));

    rootPanel.add(statusLabel, "split 4, growx");
    rootPanel.add(cancelBtn);
    rootPanel.add(refreshBtn, "split 2, right");
    rootPanel.add(diagBtn);

    frame.setContentPane(rootPanel);
  }

  private void reloadData() {
    cancelLoading();

    refreshBtn.setEnabled(false);
    cancelBtn.setVisible(true);
    statusLabel.setText("Загрузка данных (3 сек)...");

    Thread worker = Thread.startVirtualThread(() -> {
      try {
        List<ServerNode> nodes = nodeInventoryService.loadNodes();
        SwingUtilities.invokeLater(() -> {
          tableModel.setNodes(nodes);
          statusLabel.setText("Загружено узлов: " + nodes.size());
          finishLoadingUI();
        });
      } catch (InterruptedException ex) {
        SwingUtilities.invokeLater(() -> {
          statusLabel.setText("Загрузка отменена");
          finishLoadingUI();
        });
      } catch (Exception ex) {
          SwingUtilities.invokeLater(() -> {
            statusLabel.setText("Ошибка загрузки");
            finishLoadingUI();
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
          });
        }
    });

    activeLoadThread.set(worker);
  }

  private void cancelLoading() {
    Thread current = activeLoadThread.getAndSet(null);
    if (current != null && current.isAlive()) {
      current.interrupt();
    }
  }

  private void finishLoadingUI() {
    activeLoadThread.set(null);
    refreshBtn.setEnabled(true);
    cancelBtn.setVisible(false);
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
