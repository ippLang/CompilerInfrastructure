package org.example.compiler.driver;

import java.util.List;
import java.util.Optional;
import org.example.compiler.backend.Backend;
import org.example.compiler.common.TargetTriple;

/**
 * Verzeichnis aller verfügbaren {@link Backend}s. Der Driver fragt hier anhand des {@link TargetTriple}s
 * aus den Optionen, wer Code für das Zielsystem erzeugen kann.
 *
 * <p>Hat man z.B. ein x86-64- und ein ARM64-Backend, kann man mit demselben Compiler für beide Plattformen
 * übersetzen ("Cross-Compilation") – z.B. auf einem Windows-PC Programme für einen Raspberry Pi erzeugen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://clang.llvm.org/docs/CrossCompilation.html">Clang – Cross-compilation</a>
 * </ul>
 */
public interface BackendRegistry {

  void register(Backend backend);

  List<Backend> backends();

  /** Das erste Backend, das das Zielsystem unterstützt. */
  default Optional<Backend> forTarget(TargetTriple target) {
    return backends().stream().filter(backend -> backend.supports(target)).findFirst();
  }
}
