// ERZEUGT aus frontend/ipp/ipp.gen – nicht von Hand ändern.
package org.example.compiler.frontend.ipp;

import org.example.compiler.common.SourceSpan;
import org.example.compiler.frontend.Token;
import org.example.compiler.frontend.TokenKind;

/** Ein Token aus einem i++-Quelltext. Siehe {@link Token}. */
public record IppToken(TokenKind kind, String lexeme, SourceSpan span) implements Token {}
