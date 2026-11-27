package com.example.core.service;

import com.example.core.model.ServerNode;
import java.util.List;

public interface NodeInventoryService {

  /**
   * Любой долго выполняющийся метод должен учитывать, что может быть прерван.
   *
   * @return множество узлов.
   * @throws InterruptedException если поток выполнения прерван.
   */
  List<ServerNode> loadNodes() throws InterruptedException;
}
