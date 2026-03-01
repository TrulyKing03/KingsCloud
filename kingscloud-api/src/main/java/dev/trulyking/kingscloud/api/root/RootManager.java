package dev.trulyking.kingscloud.api.root;

import java.util.Collection;
import java.util.Optional;

public interface RootManager {
    Collection<RootNode> roots();

    Optional<RootNode> root(String id);

    void upsert(RootNode root);

    void setActive(String id, boolean active);

    Optional<RootNode> selectForService();
}

