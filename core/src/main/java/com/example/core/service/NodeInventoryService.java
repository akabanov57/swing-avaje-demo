package com.example.core.service;

import com.example.core.model.ServerNode;
import java.util.List;

public interface NodeInventoryService {

  List<ServerNode> loadNodes();
}
