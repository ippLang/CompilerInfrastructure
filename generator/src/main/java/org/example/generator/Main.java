package org.example.generator;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Einstieg von {@code ippgen}. Befehle: {@code ippgen edit [--root <Ordner>] [--allow <Ordner>]… [--dry-run]
 * <Liste>} (Entwurf 3), {@code ippgen java [--root <Ordner>] [--check] [--dry-run] [--übernehme]} und
 * {@code ippgen cases [--root <Ordner>] <Java-Datei>} (Stufe 2) und
 * {@code ippgen beschreibe [--root <Ordner>] --ziel <Ordner> (--liste <Datei> | <Java-Datei>…)} (Entwurf Beschreibe).
 *
 * <h2>Umsetzung</h2>
 *
 * <p>{@link #run} liest die Argumente von links nach rechts: zuerst der Befehl, dann Optionen (alle beginnen mit
 * {@code --}), dann genau ein Pfad der Liste oder {@code -} für die Standardeingabe. Falsche Argumente melden
 * {@code ARGUMENTE  <Grund>}, ein Syntaxfehler der Liste {@code SYNTAX  Z. <n>  <Grund>}, beide mit Exit-Code 2.
 * Sonst übernimmt {@link EditCommand}. Die Rückmeldung geht als UTF-8 auf die Standardausgabe, jede Zeile mit
 * {@code \n} beendet.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://docs.gradle.org/current/userguide/application_plugin.html">Gradle – The Application
 *       Plugin</a> (Startskript {@code ippgen} bzw. {@code ippgen.bat} aus {@code installDist})
 *   <li><a href="https://clig.dev/#arguments-and-flags">Command Line Interface Guidelines – Arguments and
 *       flags</a> ({@code -} für die Standardeingabe, Exit-Codes)
 *   <li>Suchbegriffe: "java command line argument parsing without library", "exit code conventions"
 * </ul>
 */
public final class Main {
  private Main() {
  }

  /** Startet {@code ippgen} und beendet die JVM mit dem Exit-Code. */
  public static void main(String[] args) {
    PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
    int code = run(args, Path.of("").toAbsolutePath(), System.in, out);
    out.flush();
    System.exit(code);
  }

  /**
   * Führt {@code ippgen} aus.
   *
   * @param args die Argumente
   * @param cwd der Arbeitsordner, gegen den relative Pfade in den Argumenten gelten
   * @param in die Standardeingabe (für die Liste {@code -})
   * @param out die Standardausgabe
   * @return der Exit-Code (0, 1 oder 2)
   */
  static int run(String[] args, Path cwd, InputStream in, PrintStream out) {
    if(args.length == 0) {
      return argumentError(out, "Befehl fehlt");
    }
    if(args[0].equals("java")) {
      return java(args, cwd, out);
    }
    if(args[0].equals("cases")) {
      return cases(args, cwd, out);
    }
    if(args[0].equals("beschreibe")) {
      return beschreibe(args, cwd, out);
    }
    if(!args[0].equals("edit")) {
      return argumentError(out, "unbekannter Befehl: " + args[0]);
    }
    String root = null;
    List<String> allows = new ArrayList<>();
    boolean dryRun = false;
    int i = 1;
    while(i < args.length && args[i].startsWith("--")) {
      String option = args[i];
      switch(option) {
        case "--root", "--allow" -> {
          if(i + 1 >= args.length) {
            return argumentError(out, option + " ohne Ordner");
          }
          if(option.equals("--allow")) {
            allows.add(args[i + 1]);
          }
          else if(root != null) {
            return argumentError(out, "--root mehrfach");
          }
          else {
            root = args[i + 1];
          }
          i += 2;
        }
        case "--dry-run" -> {
          dryRun = true;
          i++;
        }
        default -> {
          return argumentError(out, "unbekannte Option: " + option);
        }
      }
    }
    if(i >= args.length) {
      return argumentError(out, "Liste fehlt");
    }
    String list = args[i];
    if(i + 1 < args.length) {
      return argumentError(out, "Argument nach der Liste: " + args[i + 1]);
    }
    List<String> folders = new ArrayList<>();
    folders.add(root == null ? "." : root);
    folders.addAll(allows);
    List<Path> paths = new ArrayList<>();
    for(String folder : folders) {
      Path path = folder(cwd, folder);
      if(path == null) {
        return argumentError(out, "kein Ordner: " + folder);
      }
      paths.add(path);
    }
    byte[] bytes;
    try {
      bytes = list.equals("-") ? in.readAllBytes() : Files.readAllBytes(cwd.resolve(list));
    }
    catch(IOException | InvalidPathException e) {
      return argumentError(out, "Liste nicht lesbar: " + list);
    }
    List<ChangeList.Block> blocks;
    try {
      blocks = ChangeList.parse(bytes);
    }
    catch(ChangeList.SyntaxException e) {
      out.print("SYNTAX  Z. " + e.line() + "  " + e.reason() + "\n");
      return 2;
    }
    try {
      return new EditCommand(paths.get(0), paths.subList(1, paths.size()), dryRun, out, EditCommand.FILES).run(blocks);
    }
    catch(EditCommand.NoFolder e) {
      return argumentError(out, "kein Ordner: " + folders.get(e.index()));
    }
  }

  /** {@code ippgen java [--root <Ordner>] [--check] [--dry-run] [--übernehme|--uebernehme]} (Stufe 2, 8.2). */
  private static int java(String[] args, Path cwd, PrintStream out) {
    String root = null;
    boolean check = false;
    boolean dryRun = false;
    boolean uebernehme = false;
    int i = 1;
    while(i < args.length) {
      String option = args[i];
      switch(option) {
        case "--root" -> {
          if(i + 1 >= args.length) {
            return argumentError(out, option + " ohne Ordner");
          }
          if(root != null) {
            return argumentError(out, "--root mehrfach");
          }
          root = args[i + 1];
          i += 2;
        }
        case "--check" -> {
          check = true;
          i++;
        }
        case "--dry-run" -> {
          dryRun = true;
          i++;
        }
        case "--übernehme", "--uebernehme", "--übernehme" -> {
          uebernehme = true;
          i++;
        }
        default -> {
          return argumentError(out, option.startsWith("--") ? "unbekannte Option: " + option
              : "unerwartetes Argument: " + option);
        }
      }
    }
    String folder = root == null ? "." : root;
    Path path = folder(cwd, folder);
    if(path == null) {
      return argumentError(out, "kein Ordner: " + folder);
    }
    return JavaCommand.run(path, check, dryRun, uebernehme, out);
  }

  /** {@code ippgen cases [--root <Ordner>] <Java-Datei>} (Stufe 2, 9.2). */
  private static int cases(String[] args, Path cwd, PrintStream out) {
    String root = null;
    int i = 1;
    while(i < args.length && args[i].startsWith("--")) {
      if(!args[i].equals("--root")) {
        return argumentError(out, "unbekannte Option: " + args[i]);
      }
      if(i + 1 >= args.length) {
        return argumentError(out, "--root ohne Ordner");
      }
      if(root != null) {
        return argumentError(out, "--root mehrfach");
      }
      root = args[i + 1];
      i += 2;
    }
    if(i >= args.length) {
      return argumentError(out, "Java-Datei fehlt");
    }
    String shown = args[i];
    if(i + 1 < args.length) {
      return argumentError(out, "Argument nach der Datei: " + args[i + 1]);
    }
    String folder = root == null ? "." : root;
    Path path = folder(cwd, folder);
    if(path == null) {
      return argumentError(out, "kein Ordner: " + folder);
    }
    Path file;
    try {
      file = cwd.resolve(shown).toAbsolutePath().normalize();
    }
    catch(InvalidPathException e) {
      return argumentError(out, "Java-Datei nicht lesbar: " + shown);
    }
    if(!Files.isRegularFile(file)) {
      return argumentError(out, "Java-Datei nicht lesbar: " + shown);
    }
    return CasesCommand.run(path, file, shown, out);
  }

  /**
   * {@code ippgen beschreibe [--root <Ordner>] --ziel <Ordner> (--liste <Datei> | <Java-Datei>…)} (Entwurf
   * Beschreibe, 2): prüft alle Argumente, bevor etwas geschrieben wird.
   */
  private static int beschreibe(String[] args, Path cwd, PrintStream out) {
    String root = null;
    String ziel = null;
    String liste = null;
    int i = 1;
    while(i < args.length && args[i].startsWith("--")) {
      String option = args[i];
      if(!option.equals("--root") && !option.equals("--ziel") && !option.equals("--liste")) {
        return argumentError(out, "unbekannte Option: " + option);
      }
      if(i + 1 >= args.length) {
        return argumentError(out, option + (option.equals("--liste") ? " ohne Datei" : " ohne Ordner"));
      }
      String wert = args[i + 1];
      switch(option) {
        case "--root" -> {
          if(root != null) {
            return argumentError(out, "--root mehrfach");
          }
          root = wert;
        }
        case "--ziel" -> {
          if(ziel != null) {
            return argumentError(out, "--ziel mehrfach");
          }
          ziel = wert;
        }
        default -> {
          if(liste != null) {
            return argumentError(out, "--liste mehrfach");
          }
          liste = wert;
        }
      }
      i += 2;
    }
    List<String> namen = new ArrayList<>(List.of(args).subList(i, args.length));
    if(ziel == null) {
      return argumentError(out, "--ziel fehlt");
    }
    String folder = root == null ? "." : root;
    Path base = folder(cwd, folder);
    if(base == null) {
      return argumentError(out, "kein Ordner: " + folder);
    }
    if(liste != null && !namen.isEmpty()) {
      return argumentError(out, "--liste und Java-Dateien zusammen");
    }
    Path basis = base;
    if(liste != null) {
      try {
        for(String zeile : Files.readString(cwd.resolve(liste), StandardCharsets.UTF_8).split("\n")) {
          String z = zeile.endsWith("\r") ? zeile.substring(0, zeile.length() - 1) : zeile;
          if(!z.isEmpty() && !z.startsWith("#")) {
            namen.add(z);
          }
        }
      }
      catch(IOException | InvalidPathException e) {
        return argumentError(out, "Liste nicht lesbar: " + liste);
      }
    }
    else {
      basis = cwd;
    }
    if(namen.isEmpty()) {
      return argumentError(out, "keine Java-Datei");
    }
    Path zielPfad;
    Path rootReal;
    try {
      zielPfad = cwd.resolve(ziel).toAbsolutePath().normalize();
      rootReal = base.toRealPath();
      if(Files.exists(zielPfad)) {
        boolean leer;
        try(java.util.stream.Stream<Path> s = Files.list(zielPfad)) {
          leer = s.findAny().isEmpty();
        }
        if(!leer) {
          return argumentError(out, "--ziel ist kein leerer Ordner: " + ziel);
        }
      }
      if(echt(zielPfad).startsWith(rootReal)) {
        return argumentError(out, "--ziel liegt unter --root: " + ziel);
      }
    }
    catch(IOException | InvalidPathException e) {
      return argumentError(out, "--ziel ist kein leerer Ordner: " + ziel);
    }
    java.util.LinkedHashSet<String> dateien = new java.util.LinkedHashSet<>();
    for(String name : namen) {
      Path datei;
      try {
        datei = basis.resolve(name).toAbsolutePath().normalize();
        if(!Files.isRegularFile(datei)) {
          return argumentError(out, "keine Datei: " + name);
        }
        datei = datei.toRealPath();
      }
      catch(IOException | InvalidPathException e) {
        return argumentError(out, "keine Datei: " + name);
      }
      if(!datei.startsWith(rootReal)) {
        return argumentError(out, "nicht unter --root: " + name);
      }
      if(!datei.getFileName().toString().endsWith(".java")) {
        return argumentError(out, "keine Java-Datei: " + name);
      }
      dateien.add(rootReal.relativize(datei).toString().replace('\\', '/'));
    }
    return BeschreibeCommand.run(base, zielPfad, new ArrayList<>(dateien), out);
  }

  /** Der echte Pfad von {@code p}; fehlt {@code p}, der des nächsten vorhandenen Elternordners samt Rest. */
  private static Path echt(Path p) throws IOException {
    Path vorhanden = p;
    while(vorhanden != null && !Files.exists(vorhanden)) {
      vorhanden = vorhanden.getParent();
    }
    if(vorhanden == null) {
      return p;
    }
    return vorhanden.toRealPath().resolve(vorhanden.relativize(p));
  }

  /**
   * Der Ordner {@code folder} relativ zu {@code cwd}, absolut; {@code null}, wenn er kein Ordner ist oder keinen
   * echten Pfad hat.
   */
  private static Path folder(Path cwd, String folder) {
    try {
      Path path = cwd.resolve(folder).toAbsolutePath().normalize();
      if(!Files.isDirectory(path)) {
        return null;
      }
      path.toRealPath();
      return path;
    }
    catch(InvalidPathException | IOException e) {
      return null;
    }
  }

  private static int argumentError(PrintStream out, String reason) {
    out.print("ARGUMENTE  " + reason + "\n");
    return 2;
  }
}
