// Shared page frame: builds the header and the footer on every page from one place.
// To add or rename a chapter, edit CHAPTERS below; no HTML page needs to change.
(function () {
  var CHAPTERS = [
    ["basics.html", "Basics"],
    ["literals.html", "Literals"],
    ["types.html", "Types"],
    ["variables.html", "Variables and functions"],
    ["statements.html", "Statements"],
    ["arrays.html", "Arrays"],
    ["pointers.html", "Pointers"],
    ["classes.html", "Classes and with"],
    ["modules.html", "Modules"],
    ["threads.html", "Threads"],
    ["preprocessor.html", "Preprocessor"],
    ["reference.html", "Reference"]
  ];
  var VERSION = "version 1 (draft)";

  var current = location.pathname.split("/").pop() || "index.html";
  var isHome = current === "index.html";

  var nav = isHome
    ? '<span class="ver">Language guide · ' + VERSION + "</span>"
    : '<nav class="chapters" aria-label="Chapters">' +
      CHAPTERS.map(function (c) {
        var here = c[0] === current ? ' aria-current="page"' : "";
        return '<a href="' + c[0] + '"' + here + ">" + c[1] + "</a>";
      }).join("") +
      "</nav>";

  var header = document.createElement("header");
  header.className = "top";
  header.innerHTML =
    '<div class="bar">' +
    '<a class="brand" href="index.html" aria-label="i++ guide home"><img src="logo.svg" alt="i++"></a>' +
    nav +
    "</div>";
  document.body.insertBefore(header, document.body.firstChild);

  var footer = document.createElement("footer");
  footer.textContent = "i++ language guide · based on the i++ specification, " + VERSION;
  document.querySelector("main").insertAdjacentElement("afterend", footer);
})();
