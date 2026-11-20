// ERZEUGT aus einheit.gen – nicht von Hand ändern.
package org.example.t;

/**
 * Eine Einheit mit Namen.
 *
 * <h2>Recherche</h2>
 *
 * <ul>
 *   <li><a href="https://de.wikipedia.org/wiki/Internationales_Einheitensystem">Wikipedia – SI</a>
 *   <li><a href="https://example.org/a">Titel mit &lt;b&gt; &amp; mehr</a>
 * </ul>
 *
 * @param name Name der Einheit, z.B. m.
 * @param symbol Kurzzeichen.
 */
public record Einheit(String name, int faktor, String symbol) {}
