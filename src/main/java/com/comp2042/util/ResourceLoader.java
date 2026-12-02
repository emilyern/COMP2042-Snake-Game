
package com.comp2042.util;

import javafx.scene.image.Image;

import java.net.URL;

public final class ResourceLoader {

    private ResourceLoader() {

    }

    // B21 - Resolve and validate classpath resources.
    public static URL requireUrl(String path) {

        String normalisedPath = normalisePath(path);

        URL resource = ResourceLoader.class.getResource(
                normalisedPath
        );

        if (resource == null) {

            throw new IllegalStateException(
                    "Required resource not found: "
                            + normalisedPath
            );
        }

        return resource;
    }

    // B21 - Load and validate image resources.
    public static Image loadImage(String path) {

        URL resource = requireUrl(path);

        Image image = new Image(
                resource.toExternalForm(),
                false
        );

        if (image.isError()) {

            throw new IllegalStateException(
                    "Failed to load image resource: "
                            + path,
                    image.getException()
            );
        }

        if (image.getWidth() <= 0
                || image.getHeight() <= 0) {

            throw new IllegalStateException(
                    "Invalid image dimensions: "
                            + path
            );
        }

        return image;
    }

    // B21 - Normalise paths to the classpath root.
    private static String normalisePath(String path) {

        if (path == null || path.isBlank()) {

            throw new IllegalArgumentException(
                    "Resource path must not be null or blank"
            );
        }

        String normalisedPath = path.startsWith("/")
                ? path
                : "/" + path;

        if (normalisedPath.equals("/")) {

            throw new IllegalArgumentException(
                    "Resource path must identify a resource"
            );
        }

        return normalisedPath;
    }
}
