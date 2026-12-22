package net.neoforged.neoforge.server.permission.nodes;

public record PermissionType<T>(Class<T> typeToken, String typeName) {
}
