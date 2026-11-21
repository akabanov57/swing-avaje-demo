package com.example.ui;

import com.example.core.model.ServerNode;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

final class NodeTableModel extends AbstractTableModel {

  private final String[] columns = {"ID", "Хост", "ОС", "Статус", "Загрузка CPU (%)"};
  private List<ServerNode> rows = new ArrayList<>();

  public void setNodes(List<ServerNode> nodes) {
    this.rows = new ArrayList<>(nodes);
    fireTableDataChanged();
  }

  @Override
  public int getRowCount() {
    return rows.size();
  }

  @Override
  public int getColumnCount() {
    return columns.length;
  }

  @Override
  public String getColumnName(int column) {
    return columns[column];
  }

  @Override
  public Class<?> getColumnClass(int columnIndex) {
    return columnIndex == 4 ? Integer.class : String.class;
  }

  @Override
  public Object getValueAt(int rowIndex, int columnIndex) {
    ServerNode node = rows.get(rowIndex);
    return switch (columnIndex) {
      case 0 -> node.id();
      case 1 -> node.hostname();
      case 2 -> node.os();
      case 3 -> node.status();
      case 4 -> node.cpuLoadPercent();
      default -> "";
    };
  }
}
