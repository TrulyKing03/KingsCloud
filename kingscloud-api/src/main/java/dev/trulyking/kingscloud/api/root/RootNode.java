package dev.trulyking.kingscloud.api.root;

public record RootNode(
        String id,
        String host,
        int managerPort,
        int wrapperPort,
        int weight,
        boolean active
) {
}

