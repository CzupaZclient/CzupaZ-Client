package czupaz;

import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.zip.*;
import javax.imageio.ImageIO;

public class ArtTest {
  public static void main(String[] args) throws Exception {
    Path base = Files.createTempDirectory("czpreview"), folder = base.resolve("pack");
    Files.createDirectories(folder.resolve(PackArt.root));
    Files.writeString(folder.resolve("pack.mcmeta"), "{}");
    BufferedImage img = new BufferedImage(16, 32, BufferedImage.TYPE_INT_ARGB);
    img.setRGB(0, 0, 0xff449922);
    img.setRGB(0, 16, 0xffff0033);
    ImageIO.write(img, "png", folder.resolve("pack.png").toFile());
    for (int i = 0; i < 8; i++)
      ImageIO.write(
          img,
          "png",
          folder
              .resolve(PackArt.root + (i < 5 ? "diamond_" : "") + PackArt.items[i] + ".png")
              .toFile());
    try (var f = new PackArt(folder)) {
      var data = f.sheet();
      assert data.icon() != null;
      for (var t : data.sets()[0]) {
        assert t.custom();
        assert t.image().getRGB(0, 0) == 0xff449922;
        assert t.image().getRGB(0, 63) == 0;
      }
      for (int i = 0; i < 5; i++) {
        assert !data.sets()[1][i].custom();
        assert data.sets()[1][i].image() != null;
      }
    }
    var tmp = base.resolve("test.zip");
    try (var z = new ZipOutputStream(Files.newOutputStream(tmp))) {
      for (String name :
          new String[] {"pack.mcmeta", "pack.png", PackArt.root + "totem_of_undying.png"}) {
        z.putNextEntry(new ZipEntry(name));
        Files.copy(folder.resolve(name), z);
        z.closeEntry();
      }
      z.putNextEntry(new ZipEntry(PackArt.root + "diamond_sword.png"));
      z.write(new byte[] {1, 2, 3});
    }
    try (var f = new PackArt(tmp)) {
      var s = f.sheet();
      assert s.icon() != null;
      for (int k = 0; k < 2; k++)
        for (int i = 0; i < 8; i++) {
          var tile = s.sets()[k][i];
          assert tile.custom() == (i == 7);
          assert tile.image() != null;
        }
    }
    Files.delete(tmp);
    System.out.println(
        "OK icon, 8 items, 2 materials, first frame, missing and corrupt PNG, ZIP and directory");
  }
}
