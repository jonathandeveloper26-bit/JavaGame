package ripplepond.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

class SpriteCatalogTest {

    private static BufferedImage read(SpriteCatalog.Entry entry) throws IOException {
        try (InputStream in = SpriteCatalog.class.getResourceAsStream(entry.resourcePath())) {
            assertNotNull(in, "missing picture file " + entry.resourcePath());
            BufferedImage image = ImageIO.read(in);
            assertNotNull(image, "not a readable PNG: " + entry.resourcePath());
            return image;
        }
    }

    @Test
    void everyListedPictureExistsAndIsAReadablePng() throws IOException {
        for (SpriteCatalog.Entry entry : SpriteCatalog.all()) {
            BufferedImage image = read(entry);
            assertTrue(image.getWidth() > 0 && image.getHeight() > 0, entry.name());
        }
    }

    @Test
    void everyPictureHasATransparentBackground() throws IOException {
        for (SpriteCatalog.Entry entry : SpriteCatalog.all()) {
            BufferedImage image = read(entry);
            assertTrue(image.getColorModel().hasAlpha(), entry.name() + " has no transparency");
            int cornerAlpha = (image.getRGB(0, 0) >>> 24) & 0xff;
            assertEquals(0, cornerAlpha, entry.name() + " has a solid corner, so it has a box around it");
        }
    }

    @Test
    void creatureAndObjectSpritesAreSquareSoTheyFitTheirCircle() throws IOException {
        for (SpriteCatalog.Entry entry : SpriteCatalog.all()) {
            if (entry.folder().equals("sprites")) {
                BufferedImage image = read(entry);
                assertEquals(image.getWidth(), image.getHeight(), entry.name() + " should be square");
            }
        }
    }

    @Test
    void namesAreUniqueAndLabelsAreNotBlank() {
        Set<String> names = new HashSet<>();
        for (SpriteCatalog.Entry entry : SpriteCatalog.all()) {
            assertTrue(names.add(entry.name()), "duplicate name " + entry.name());
            assertFalse(entry.label().isBlank(), entry.name());
            assertFalse(entry.note().isBlank(), entry.name());
        }
    }

    @Test
    void everyGroupHasAtLeastOnePicture() {
        for (SpriteCatalog.Category category : SpriteCatalog.Category.values()) {
            assertFalse(SpriteCatalog.in(category).isEmpty(), category.label());
            assertFalse(category.label().isBlank());
        }
    }

    @Test
    void findLooksUpByName() {
        assertEquals("Frog", SpriteCatalog.find("frog").orElseThrow().label());
        assertTrue(SpriteCatalog.find("nothing-like-this").isEmpty());
    }

    @Test
    void resourcePathPointsIntoTheRightFolder() {
        assertEquals("/sprites/frog.png", SpriteCatalog.find("frog").orElseThrow().resourcePath());
        assertEquals("/ui/logo.png", SpriteCatalog.find("logo").orElseThrow().resourcePath());
    }

    @Test
    void noPictureFileIsMissingFromTheCatalog() throws IOException, URISyntaxException {
        // A new PNG dropped into the resources must also be listed, or the gallery would hide it.
        Set<String> listed = SpriteCatalog.all().stream()
                .map(e -> e.folder() + "/" + e.name() + ".png").collect(Collectors.toSet());
        for (String folder : List.of("sprites", "ui")) {
            Path dir = Path.of(SpriteCatalog.class.getResource("/" + folder + "/").toURI());
            try (Stream<Path> files = Files.list(dir)) {
                for (Path file : files.filter(f -> f.toString().endsWith(".png")).toList()) {
                    assertTrue(listed.contains(folder + "/" + file.getFileName()),
                            file.getFileName() + " is in resources/" + folder + " but not in SpriteCatalog");
                }
            }
        }
    }
}
