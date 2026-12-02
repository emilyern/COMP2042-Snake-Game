
package com.comp2042.util;

import javafx.scene.image.Image;

import java.net.URL;

public final class ResourceLoader {

    private ResourceLoader() {

    }

    public static URL requireUrl(String path) {

        // B21 - Preserve basic resource lookup
        // before implementing validation.
        return ResourceLoader.class.getResource(path);
    }

    public static Image loadImage(String path) {

        // B21 - Preserve original image-loading behaviour
        // during preparation for regression testing.
        return new Image(path);
    }
}
