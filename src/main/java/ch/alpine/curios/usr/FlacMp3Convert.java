// code by jph
package ch.alpine.curios.usr;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import ch.alpine.tensor.ext.HomeDirectory;
import ch.alpine.tensor.ext.PathName;

enum FlacMp3Convert {
  ;
  static void main() throws IOException, InterruptedException {
    Path src = HomeDirectory.Music.resolve("Venom The Last Dance (2024)");
    Path dst = HomeDirectory.Music.resolve("mp3", src.getFileName().toString());
    Files.createDirectories(dst);
    for (Path path : Files.list(src).toList())
      if (PathName.of(path).hasExtension("FLAC")) {
        // String fi = file.getAbsolutePath();
        Path fo = dst.resolve(path.getFileName() + ".mp3");
        System.out.println(fo);
        List<String> list = List.of("ffmpeg", "-i", path.toString(), "-q:a", "0", "-map", "a", fo.toString());
        ProcessBuilder processBuilder = new ProcessBuilder(list);
        Process process = processBuilder.start();
        process.waitFor();
      }
  }
}
