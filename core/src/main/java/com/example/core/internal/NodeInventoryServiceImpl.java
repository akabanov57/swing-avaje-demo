package com.example.core.internal;

import com.example.core.model.ServerNode;
import com.example.core.service.NodeInventoryService;
import jakarta.inject.Singleton;
import java.util.List;

@Singleton
final class NodeInventoryServiceImpl implements NodeInventoryService {

  NodeInventoryServiceImpl() {
  }

  @Override
  public List<ServerNode> loadNodes() throws InterruptedException {
    // Имитация долгого сетевого запроса (3 секунды).
    // Если поток прервут (interrupt), Thread.sleep мгновенно выбросит InterruptedException.
    Thread.sleep(3000);

    return List.of(
        new ServerNode("srv-01", "prod-eu-north-1", "Fedora Linux 42", "Online", 24),
        new ServerNode("srv-02", "prod-eu-central-2", "Debian 13", "Online", 67),
        new ServerNode("srv-03", "build-mac-01", "macOS Sequoia", "Busy", 89),
        new ServerNode("srv-04", "backup-storage-01", "Ubuntu 24.04 LTS", "Maintenance", 5)
    );
  }
}
