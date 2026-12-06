package com.comp2042.util;

import javafx.scene.image.Image;

import java.net.URL;
import java.util.logging.Logger;

/**
 * R15 / R16 - Centralised application resource loading
 * and diagnostic reporting.
 *
 * <p>Provides consistent classpath resource resolution,
 * path normalisation and synchronous image loading.</p>
 *
 * <p>Required resources are validated before being returned
 * to callers. Missing resources, image loading failures
 * and invalid image dimensions are reported explicitly.</p>
 *
 * <p>Resource failures are recorded through {@link GameLogger}
 * before the corresponding exceptions are propagated.</p>
 *
 * <p>Centralising these operations avoids duplicated
 * resource-loading and validation logic throughout
 * the presentation layer.</p>
 *
 * @see GameResources
 * @see GameLogger
 * @see Image
 */
public final class ResourceLoader {

    // R16 - Centralised resource-loading diagnostics.

    /** Logger used to report resource-loading failures. */
    private static final Logger LOGGER =
            GameLogger.getLogger(ResourceLoader.class);

    /**
     * Prevents instantiation of this utility class.
     */
    private ResourceLoader() {
    }

    /**
     * Normalises a classpath resource path.
     *
     * <p>Removes leading and trailing whitespace and
     * ensures that the path begins with a forward slash.</p>
     *
     * <p>The leading slash allows resource resolution
     * relative to the classpath root rather than the
     * package containing this utility.</p>
     *
     * <p>Null, blank and root-only paths are rejected.</p>
     *
     * @param path the resource path to normalise
     * @return the normalised absolute classpath resource path
     * @throws IllegalArgumentException if the path is null,
     *         blank or does not identify a resource
     */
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

    /**
     * Resolves the URL of a required classpath resource.
     *
     * <p>Normalises the supplied path before attempting
     * resource resolution.</p>
     *
     * <p>If the resource cannot be found, a warning is
     * logged and an exception is thrown instead of
     * returning a null reference.</p>
     *
     * @param path the classpath location of the resource
     * @return the resolved resource URL
     * @throws IllegalArgumentException if the resource path is invalid
     * @throws IllegalStateException if the required resource
     *         cannot be found
     */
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

    /**
     * Loads and validates an image from a classpath resource.
     *
     * <p>Resolves the required resource before constructing
     * the JavaFX image. Background loading is disabled,
     * allowing loading errors and image dimensions to be
     * checked immediately.</p>
     *
     * <p>Image-loading failures preserve the original
     * exception cause for diagnostic purposes.</p>
     *
     * <p>Images must have positive width and height
     * before they can be returned to the caller.</p>
     *
     * @param path the classpath location of the image
     * @return the successfully loaded and validated image
     * @throws IllegalArgumentException if the resource path is invalid
     * @throws IllegalStateException if the resource is missing,
     *         image loading fails or the image dimensions are invalid
     */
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