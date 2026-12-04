package com.comp2042.util;

import javafx.scene.image.Image;

import java.net.URL;
import java.util.logging.Logger;

public final class ResourceLoader {

    // R16 - Centralised resource-loading diagnostics.
    private static final Logger LOGGER =
            GameLogger.getLogger(ResourceLoader.class);

    private ResourceLoader() {
    }

    public static String normalisePath(String path) {

        if (path == null || path.isBlank()) {

            throw new IllegalArgumentException(
                    "Resource path must not be null or blank"
            );
        }

        String trimmedPath = path.trim();

        String normalisedPath =
                trimmedPath.startsWith("/")
                        ? trimmedPath
                        : "/" + trimmedPath;

        if (normalisedPath.equals("/")) {

            throw new IllegalArgumentException(
                    "Resource path must identify a resource"
            );
        }

        return normalisedPath;
    }

    public static URL requireUrl(String path) {

        String normalisedPath =
                normalisePath(path);

        URL resource = ResourceLoader.class.getResource(
                normalisedPath
        );

        if (resource == null) {

            IllegalStateException exception =
                    new IllegalStateException(
                            "Required resource not found: "
                                    + normalisedPath
                    );

            // R16 - Report missing resources.
            GameLogger.warning(
                    LOGGER,
                    exception.getMessage(),
                    exception
            );

            throw exception;
        }

        return resource;
    }

    public static Image loadImage(String path) {

        URL resource = requireUrl(path);

        Image image = new Image(
                resource.toExternalForm(),
                false
        );

        if (image.isError()) {

            IllegalStateException exception =
                    new IllegalStateException(
                            "Failed to load image resource: "
                                    + path,
                            image.getException()
                    );

            // R16 - Preserve the original exception cause.
            GameLogger.error(
                    LOGGER,
                    exception.getMessage(),
                    exception
            );

            throw exception;
        }

        if (image.getWidth() <= 0
                || image.getHeight() <= 0) {

            IllegalStateException exception =
                    new IllegalStateException(
                            "Invalid image dimensions: "
                                    + path
                    );

            GameLogger.error(
                    LOGGER,
                    exception.getMessage(),
                    exception
            );

            throw exception;
        }

        return image;
    }
}