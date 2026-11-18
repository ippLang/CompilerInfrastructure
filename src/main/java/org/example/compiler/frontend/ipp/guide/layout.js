// Shared page frame: builds the chapter column (or, on small screens, the header with a "Contents" button)
// and the footer on every page from one place.
// CHAPTERS lists every page with its h2 sections as [id, title]. The first entry is the start page (no number).
// To add or rename a chapter or a section, edit CHAPTERS below. On the page that is open, the section list
// is always read from the page itself, so a missing entry here only shows on the other pages.
(function () {
  var CHAPTERS = [
    ["index.html", "Overview", [["your-first-program", "Your first program"], ["chapters", "Chapters"], ["at-a-glance", "At a glance"], ["terms", "Words with a fixed meaning"], ["about-this-version", "About this version"]]],
    ["basics.html", "Basics", [["source-files", "Source files"], ["whitespace-and-comments", "Whitespace and comments"], ["identifiers", "Identifiers"], ["keywords", "Keywords"], ["operators-and-punctuation", "Operators and punctuation"], ["preprocessor-directives", "Preprocessor directives"]]],
    ["literals.html", "Literals", [["integers", "Integers"], ["floating-point-numbers", "Floating-point numbers"], ["characters", "Characters"], ["strings", "Strings"], ["escape-sequences", "Escape sequences"]]],
    ["types.html", "Types", [["the-built-in-types", "The built-in types"], ["no-implicit-conversions", "No implicit conversions"], ["never-mix-signed-and-unsigned", "Never mix signed and unsigned"], ["literals-adapt", "Literals adapt"], ["arithmetic", "Arithmetic"], ["bool-and-comparisons", "bool and comparisons"], ["the-conditional-operator", "The conditional operator"]]],
    ["variables.html", "Variables and functions", [["variables", "Variables"], ["constants", "Constants"], ["functions", "Functions"], ["overloading", "Overloading"], ["lambdas", "Lambdas"], ["main", "The main function"]]],
    ["statements.html", "Statements", [["changing-variables", "Changing variables"], ["if-and-else", "if and else"], ["loops", "Loops"], ["return", "return"], ["defer", "defer"], ["labels-and-goto", "Labels and goto"], ["precedence", "Operator precedence"], ["the-conditional-operator", "The conditional operator"], ["bit-operators", "Bit operators"], ["shifts-and-rotations", "Shifts and rotations"], ["short-circuit-evaluation", "Short-circuit evaluation"]]],
    ["arrays.html", "Arrays", [["owned-arrays", "Owned arrays"], ["object-references-to-arrays", "Object references to arrays"], ["arrays-created-with-new", "Arrays created with new"], ["patterns", "Patterns"], ["reading-and-writing-elements", "Reading and writing elements"], ["length", "Length"], ["delete", "delete"], ["utf-8-strings-are-byte-arrays", "UTF-8 strings are byte arrays"], ["text-str", "Text: str"]]],
    ["pointers.html", "Pointers", [["address-and-value", "Address and value"], ["why-pointers-are-useful", "Why pointers are useful"], ["pointer-to-pointer", "Pointer to pointer"], ["pointers-and-arrays", "Pointers and arrays"], ["rules", "Rules"], ["pointer-arithmetic-and-indexing", "Pointer arithmetic and indexing"], ["null", "null"], ["warnings", "Warnings"], ["the-arguments-of-main", "The arguments of main"], ["pointers-to-objects", "Pointers to objects"]]],
    ["classes.html", "Classes and with", [["classes", "Classes"], ["who-can-see-a-member", "Who can see a member"], ["inheritance", "Inheritance"], ["abstract-and-final", "abstract and final"], ["interfaces", "Interfaces"], ["static-members", "Static members"], ["downcasts", "Downcasts"], ["the-with-block", "The with block"]]],
    ["modules.html", "Modules", [["one-file-is-one-module", "One file is one module"], ["who-can-see-a-declaration", "Who can see a declaration"], ["importing-a-module", "Importing a module"], ["modules-may-import-each-other", "Modules may import each other"], ["why-there-are-no-header-files", "Why there are no header files"]]],
    ["threads.html", "Threads", [["why-shared-variables-need-protection", "Why shared variables need protection"], ["synchronized-variables", "synchronized variables"], ["synchronized-blocks", "synchronized blocks"], ["volatile", "volatile"], ["synchronized-volatile", "synchronized volatile"], ["where-they-may-stand", "Where they may stand"], ["starting-threads", "Starting threads"]]],
    ["preprocessor.html", "Preprocessor", [["what-the-preprocessor-does", "What the preprocessor does"], ["choosing-code-for-the-target", "Choosing code for the target"], ["define", "#define"], ["ifdef-and-ifndef", "#ifdef and #ifndef"], ["native", "Native libraries"]]],
    ["reference.html", "Reference", [["keywords", "Keywords"], ["operators", "Operators"], ["built-in-functions", "Built-in functions"], ["open-questions", "Open questions"]]]
  ];
  var VERSION = "version 1 (draft)";

  var current = location.pathname.split("/").pop() || "index.html";
  var currentNo = -1;
  for (var i = 0; i < CHAPTERS.length; i++) {
    if (CHAPTERS[i][0] === current) currentNo = i;
  }
  var root = document.documentElement;
  if (currentNo > 0) root.style.setProperty("--ch", '"' + currentNo + '"');
  else root.classList.add("home");

  function esc(s) {
    return s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  }

  // Sections of the open page: read from its h2 headings (text without the "Draft" badge).
  var heads = document.querySelectorAll("main h2[id]");
  var liveSecs = [];
  for (var h = 0; h < heads.length; h++) {
    var copy = heads[h].cloneNode(true);
    var badges = copy.querySelectorAll(".badge");
    for (var b = 0; b < badges.length; b++) badges[b].parentNode.removeChild(badges[b]);
    liveSecs.push([heads[h].id, copy.textContent.replace(/\s+/g, " ").trim()]);
  }

  // Which chapters are folded open is kept per browser tab: every click on a fold button is stored.
  // A chapter that is reached from another page opens by itself, without storing that; on a reload
  // of the same page the stored choice counts.
  var OPEN_KEY = "ipp-guide-open";
  var LAST_KEY = "ipp-guide-last";
  var openSet = {};
  var lastPage = null;
  try {
    openSet = JSON.parse(sessionStorage.getItem(OPEN_KEY) || "{}") || {};
    lastPage = sessionStorage.getItem(LAST_KEY);
    sessionStorage.setItem(LAST_KEY, current);
  } catch (e) { openSet = {}; }

  // Ids of the frame start with "guide-nav" so that they never clash with the id of a heading.
  var items = CHAPTERS.map(function (c, k) {
    var here = k === currentNo;
    var secs = here ? liveSecs : c[2];
    var open = here ? (lastPage !== current || openSet[c[0]] !== false) : openSet[c[0]] === true;
    var label = k === 0 ? "" : String(k);
    var subId = "guide-nav-" + k;
    var secItems = secs.map(function (s, j) {
      var num = k === 0 ? "" : '<span class="num">' + k + "." + (j + 1) + "</span>";
      return '<li><a href="' + c[0] + "#" + esc(s[0]) + '">' + num + "<span>" + esc(s[1]) + "</span></a></li>";
    }).join("");
    return '<li data-page="' + c[0] + '"><div class="ch-row">' +
      '<button class="tog" type="button" aria-expanded="' + open + '" aria-controls="' + subId + '" ' +
      'aria-label="Sections of ' + esc(c[1]) + '"></button>' +
      '<a href="' + c[0] + '"' + (here ? ' aria-current="page"' : "") + '><span class="num">' + label + "</span>" +
      "<span>" + esc(c[1]) + "</span></a></div>" +
      '<ol class="secs' + (k === 0 ? " plain" : "") + '" id="' + subId + '"' + (open ? "" : " hidden") + ">" + secItems + "</ol></li>";
  }).join("");

  var header = document.createElement("header");
  header.className = "top";
  header.innerHTML =
    '<div class="bar">' +
    '<a class="brand" href="index.html" aria-label="i++ guide home"><img src="logo.svg" alt="i++"></a>' +
    '<span class="ver">Language guide · ' + VERSION + "</span>" +
    '<button class="menu" type="button" aria-expanded="false" aria-controls="guide-nav">Contents</button>' +
    '<ol class="chapters" id="guide-nav" aria-label="Chapters">' + items + "</ol>" +
    "</div>";
  document.body.insertBefore(header, document.body.firstChild);

  // Fold a chapter open or shut; remember the choice while the tab stays open.
  header.addEventListener("click", function (ev) {
    var t = ev.target;
    if (t.classList.contains("tog")) {
      var list = document.getElementById(t.getAttribute("aria-controls"));
      var open = t.getAttribute("aria-expanded") !== "true";
      t.setAttribute("aria-expanded", String(open));
      list.hidden = !open;
      openSet[t.closest("li").getAttribute("data-page")] = open;
      try { sessionStorage.setItem(OPEN_KEY, JSON.stringify(openSet)); } catch (e) { /* not stored */ }
    } else if (t.classList.contains("menu")) {
      var shown = !header.classList.contains("open");
      header.classList.toggle("open", shown);
      t.setAttribute("aria-expanded", String(shown));
    } else if (t.closest && t.closest(".secs a")) {
      header.classList.remove("open");
      header.querySelector(".menu").setAttribute("aria-expanded", "false");
    }
  });

  // Mark the section that is being read in the open chapter.
  var links = header.querySelectorAll('li[data-page="' + current + '"] .secs a');
  function mark() {
    var active = -1;
    for (var n = 0; n < heads.length; n++) {
      if (heads[n].getBoundingClientRect().top < 140) active = n;
    }
    for (var m = 0; m < links.length; m++) {
      if (m === active) links[m].setAttribute("aria-current", "location");
      else links[m].removeAttribute("aria-current");
    }
  }
  var pending = false;
  window.addEventListener("scroll", function () {
    if (pending) return;
    pending = true;
    requestAnimationFrame(function () { pending = false; mark(); });
  }, { passive: true });
  mark();

  // Coming from a link such as reference.html -> statements.html#defer: once the web fonts are in,
  // the page can have grown, so go to the section again, unless the reader has started to scroll.
  if (location.hash && document.fonts && document.fonts.ready) {
    var moved = false;
    var stop = function () { moved = true; };
    ["wheel", "touchstart", "keydown", "mousedown"].forEach(function (e) {
      window.addEventListener(e, stop, { once: true, passive: true });
    });
    document.fonts.ready.then(function () {
      var target = document.getElementById(decodeURIComponent(location.hash.slice(1)));
      if (target && !moved) target.scrollIntoView({ block: "start" });
    });
  }

  var footer = document.createElement("footer");
  footer.textContent = "i++ language guide · based on the i++ specification, " + VERSION;
  document.querySelector("main").insertAdjacentElement("afterend", footer);
})();
