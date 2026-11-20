// ERZEUGT aus ablage.gen – nicht von Hand ändern.
package org.example.t;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.example.u.Fremd;

/** Eine Ablage. */
public record Ablage(List<Path> pfade, Map<String, Path> index, Set<Name> menge, Fremd fremd, Integer zahl) {}
