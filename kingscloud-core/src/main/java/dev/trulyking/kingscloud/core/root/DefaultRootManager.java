package dev.trulyking.kingscloud.core.root;

import dev.trulyking.kingscloud.api.root.RootManager;
import dev.trulyking.kingscloud.api.root.RootNode;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class DefaultRootManager implements RootManager {
    private final Map<String, RootNode> roots = new ConcurrentHashMap<>();

    @Override
    public Collection<RootNode> roots() {
        return roots.values();
    }

    @Override
    public Optional<RootNode> root(String id) {
        return Optional.ofNullable(roots.get(id));
    }

    @Override
    public void upsert(RootNode root) {
        roots.put(root.id(), root);
    }

    @Override
    public void setActive(String id, boolean active) {
        roots.computeIfPresent(id, (ignored, current) -> new RootNode(
                current.id(),
                current.host(),
                current.managerPort(),
                current.wrapperPort(),
                current.weight(),
                active
        ));
    }

    @Override
    public Optional<RootNode> selectForService() {
        return roots.values()
                .stream()
                .filter(RootNode::active)
                .min(Comparator.comparingInt(RootNode::weight));
    }
}

