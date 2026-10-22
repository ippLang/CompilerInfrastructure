package org.example.compiler.frontend;

import org.example.compiler.common.SourceSpan;

@FunctionalInterface
public interface TokenFactory <T extends Token> {
	T create(TokenKind tokenKind, String lexeme,  SourceSpan span);
}
