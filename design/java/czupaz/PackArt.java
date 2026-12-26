package czupaz;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

final class PackArt implements AutoCloseable {
  static final String[] items = {
    "sword",
    "helmet",
    "chestplate",
    "leggings",
    "boots",
    "golden_apple",
    "ender_pearl",
    "totem_of_undying"
  };
  static final String[] labels = {
    "Miecz", "Hełm", "Napierśnik", "Nogawice", "Buty", "Złote jabłko", "Perła Endu", "Totem"
  };
  static final String root = "assets/minecraft/textures/item/";
  final ZipFile zip;
  final Path dir;

  record Tile(BufferedImage image, boolean custom) {}

  record Sheet(BufferedImage icon, Tile[][] sets) {}

  PackArt(Path path) throws IOException {
    if (Files.isSymbolicLink(path)) throw new IOException();
    dir = Files.isDirectory(path) ? path.toRealPath() : null;
    zip = dir == null ? new ZipFile(path.toFile()) : null;
    if (!exists("pack.mcmeta")) {
      close();
      throw new IOException();
    }
  }

  boolean exists(String path) throws IOException {
    if (zip != null) return zip.getEntry(path) != null;
    var p = dir.resolve(path);
    return Files.isRegularFile(p) && p.toRealPath().startsWith(dir);
  }

  public void close() throws IOException {
    if (zip != null) zip.close();
  }

  static BufferedImage decode(InputStream stream, boolean item) throws IOException {
    if (stream == null) return null;
    byte[] bytes;
    try (stream) {
      bytes = stream.readNBytes(4194305);
    }
    if (bytes.length > 4194304) return null;
    try (var in = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
      if (in.length() > 4194304) return null;
      var readers = ImageIO.getImageReaders(in);
      if (!readers.hasNext()) return null;
      var r = readers.next();
      try {
        r.setInput(in, true, true);
        int w = r.getWidth(0), h = r.getHeight(0);
        if (w < 1 || h < 1 || w > 2048 || h > 16384 || (long) w * h > 8388608) return null;
        var param = r.getDefaultReadParam();
        if (item && h > w && h % w == 0) {
          h = w;
          param.setSourceRegion(new java.awt.Rectangle(0, 0, w, h));
        }
        var img = r.read(0, param);
        int size = item ? 64 : 80;
        var out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        var g = out.createGraphics();
        g.setRenderingHint(
            java.awt.RenderingHints.KEY_INTERPOLATION,
            item
                ? java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
                : java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double scale = size / (double) Math.max(w, h);
        int a = Math.max(1, (int) Math.round(w * scale)),
            b = Math.max(1, (int) Math.round(h * scale));
        g.drawImage(img, (size - a) / 2, (size - b) / 2, a, b, null);
        g.dispose();
        return out;
      } finally {
        r.dispose();
      }
    }
  }

  BufferedImage read(String path, boolean item) {
    try {
      if (!exists(path)) return null;
      return decode(
          zip == null
              ? Files.newInputStream(dir.resolve(path))
              : zip.getInputStream(zip.getEntry(path)),
          item);
    } catch (Exception e) {
      return null;
    }
  }

  Sheet sheet() {
    var sets = new Tile[2][8];
    for (int k = 0; k < 2; k++)
      for (int i = 0; i < 8; i++) {
        if (k == 1 && i >= 5) {
          sets[k][i] = sets[0][i];
          continue;
        }
        String path = root + (i >= 5 ? "" : k == 0 ? "diamond_" : "netherite_") + items[i] + ".png";
        var img = read(path, true);
        boolean custom = img != null;
        if (!custom)
          try {
            img = decode(PackArt.class.getResourceAsStream("/" + path), true);
          } catch (Exception ignored) {
          }
        sets[k][i] = new Tile(img, custom);
      }
    return new Sheet(read("pack.png", false), sets);
  }
}
