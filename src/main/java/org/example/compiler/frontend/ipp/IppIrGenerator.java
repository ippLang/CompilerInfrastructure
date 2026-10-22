package org.example.compiler.frontend.ipp;

import org.example.compiler.common.CompilationContext;
import org.example.compiler.frontend.IrGenerator;
import org.example.compiler.frontend.ipp.ast.Program;
import org.example.compiler.ir.IrFactory;
import org.example.compiler.ir.IrModule;

/** Übersetzt den geprüften i++-AST in IR. Rezepte für if, while, Variablen usw.: {@link IrGenerator}. */
public final class IppIrGenerator implements IrGenerator<Program> {

  private final IrFactory irFactory;

  public IppIrGenerator(IrFactory irFactory) {
    this.irFactory = irFactory;
  }

  @Override
  public IrModule generate(Program ast, CompilationContext context) {
    throw new UnsupportedOperationException("TODO: IppIrGenerator.generate");
  }
}
