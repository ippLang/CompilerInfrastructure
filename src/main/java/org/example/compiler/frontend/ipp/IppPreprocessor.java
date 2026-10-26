package org.example.compiler.frontend.ipp;

import org.example.compiler.common.DiagnosticReporter;
import org.example.compiler.common.TargetTriple;
import org.example.compiler.frontend.Preprocessor;
import org.example.compiler.frontend.TokenStream;

/**
 * Präprozessor von i++: {@code #switch-start}/{@code #case} über die Zielsystem-Informationen sowie
 * {@code #define}, {@code #undef}, {@code #ifdef}, {@code #ifndef}, {@code #else}, {@code #endif} und
 * {@code #error}. Regeln: Kapitel "Preprocessor" in {@code ipp-Specification.md}.
 */
public final class IppPreprocessor implements Preprocessor {

  @Override
  public TokenStream process(TokenStream tokens, TargetTriple target, DiagnosticReporter diagnostics) {
    throw new UnsupportedOperationException("TODO: IppPreprocessor.process");
  }
}
