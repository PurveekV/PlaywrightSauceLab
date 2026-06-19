package com.saucedemo.utils;
import java.nio.file.*;

public final class ArtifactPaths {
    private ArtifactPaths() { }

    private static Path ensure(String name) {
        try {
            Path path = Paths.get("target", name);
            Files.createDirectories(path);
            return path;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
    public static Path screenshots() { return ensure("screenshots"); }
    public static Path traces() { return ensure("traces"); }
    public static Path videos() { return ensure("videos"); }
    public static Path extent() { return ensure("extent"); }
}
