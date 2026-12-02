// Shared page frame, built on every page from one place: the top bar with search and theme menu,
// the chapter column (a drawer on small screens), "On this page", the # links at the headings and the footer.
// CHAPTERS lists every page with its h2 sections as [id, title]. The first entry is the start page (no number).
// To add or rename a chapter or a section, edit CHAPTERS below. On the page that is open, the section list
// is always read from the page itself, so a missing entry here only shows on the other pages.
// The search list (keywords, types, operators, directives, terms, all headings) is in terms.js.
(function () {
  var CHAPTERS = [
    ["index.html", "Overview", [["your-first-program", "Your first program"], ["chapters", "Chapters"], ["at-a-glance", "At a glance"], ["terms", "Words with a fixed meaning"], ["about-this-version", "About this version"]]],
    ["basics.html", "Basics", [["source-files", "Source files"], ["whitespace-and-comments", "Whitespace and comments"], ["identifiers", "Identifiers"], ["keywords", "Keywords"], ["operators-and-punctuation", "Operators and punctuation"], ["preprocessor-directives", "Preprocessor directives"]]],
    ["literals.html", "Literals", [["integers", "Integers"], ["floating-point-numbers", "Floating-point numbers"], ["characters", "Characters"], ["strings", "Strings"], ["escape-sequences", "Escape sequences"]]],
    ["types.html", "Types", [["the-built-in-types", "The built-in types"], ["no-implicit-conversions", "No implicit conversions"], ["never-mix-signed-and-unsigned", "Never mix signed and unsigned"], ["literals-adapt", "Literals adapt"], ["arithmetic", "Arithmetic"], ["bool-and-comparisons", "bool and comparisons"], ["the-conditional-operator", "The conditional operator"], ["switch-and-match-expressions", "switch and match expressions"]]],
    ["variables.html", "Variables and functions", [["variables", "Variables"], ["constants", "Constants"], ["functions", "Functions"], ["overloading", "Overloading"], ["lambdas", "Lambdas"], ["main", "The main function"]]],
    ["statements.html", "Statements", [["changing-variables", "Changing variables"], ["if-and-else", "if and else"], ["switch", "switch"], ["match", "match"], ["switch-and-match-expressions", "switch and match expressions"], ["loops", "Loops"], ["return", "return"], ["defer", "defer"], ["labels-and-goto", "Labels and goto"], ["precedence", "Operator precedence"], ["the-conditional-operator", "The conditional operator"], ["bit-operators", "Bit operators"], ["shifts-and-rotations", "Shifts and rotations"], ["short-circuit-evaluation", "Short-circuit evaluation"]]],
    ["arrays.html", "Arrays", [["owned-arrays", "Owned arrays"], ["object-references-to-arrays", "Object references to arrays"], ["arrays-created-with-new", "Arrays created with new"], ["patterns", "Patterns"], ["reading-and-writing-elements", "Reading and writing elements"], ["length", "Length"], ["going-through-all-elements", "Going through all elements"], ["delete", "delete"], ["utf-8-strings-are-byte-arrays", "UTF-8 strings are byte arrays"], ["text-str", "Text: str"]]],
    ["pointers.html", "Pointers", [["address-and-value", "Address and value"], ["why-pointers-are-useful", "Why pointers are useful"], ["pointer-to-pointer", "Pointer to pointer"], ["pointers-and-arrays", "Pointers and arrays"], ["rules", "Rules"], ["pointer-arithmetic-and-indexing", "Pointer arithmetic and indexing"], ["null", "null"], ["warnings", "Warnings"], ["the-arguments-of-main", "The arguments of main"], ["pointers-to-objects", "Pointers to objects"]]],
    ["classes.html", "Classes and with", [["classes", "Classes"], ["who-can-see-a-member", "Who can see a member"], ["inheritance", "Inheritance"], ["abstract-and-final", "abstract and final"], ["interfaces", "Interfaces"], ["static-members", "Static members"], ["downcasts", "Downcasts"], ["type-patterns-in-switch", "Type patterns in switch"], ["the-with-block", "The with block"]]],
    ["modules.html", "Modules", [["one-file-is-one-module", "One file is one module"], ["who-can-see-a-declaration", "Who can see a declaration"], ["importing-a-module", "Importing a module"], ["modules-may-import-each-other", "Modules may import each other"], ["why-there-are-no-header-files", "Why there are no header files"]]],
    ["threads.html", "Threads", [["why-shared-variables-need-protection", "Why shared variables need protection"], ["synchronized-variables", "synchronized variables"], ["synchronized-blocks", "synchronized blocks"], ["synchronized-methods", "synchronized methods"], ["volatile", "volatile"], ["synchronized-volatile", "synchronized volatile"], ["where-they-may-stand", "Where they may stand"], ["starting-threads", "Starting threads"]]],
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
    return String(s).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  }
  function icon(paths, size) {
    return '<svg viewBox="0 0 24 24" width="' + (size || 18) + '" height="' + (size || 18) + '" fill="none" stroke="currentColor" ' +
      'stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' + paths + "</svg>";
  }
  var ICONS = {
    menu: '<path d="M4 7h16M4 12h16M4 17h16"/>',
    close: '<path d="M6 6l12 12M18 6L6 18"/>',
    search: '<circle cx="11" cy="11" r="6.5"/><path d="M20 20l-4.2-4.2"/>',
    auto: '<rect x="3" y="4" width="18" height="12" rx="2"/><path d="M8 20h8M12 16v4"/>',
    light: '<circle cx="12" cy="12" r="4"/><path d="M12 2.5v2M12 19.5v2M4.6 4.6l1.4 1.4M18 18l1.4 1.4M2.5 12h2M19.5 12h2M4.6 19.4L6 18M18 6l1.4-1.4"/>',
    dark: '<path d="M20 14.5A8.5 8.5 0 0 1 9.5 4a8.5 8.5 0 1 0 10.5 10.5z"/>',
    up: '<path d="M12 19V5M6 11l6-6 6 6"/>',
    check: '<path d="M5 12.5l4.2 4.2L19 7"/>',
    chev: '<path d="M7 10l5 5 5-5"/>',
    term: '<path d="M4 17l6-5-6-5M12 19h8"/>'
  };

  // Headings of the open page (text without the "Draft" badge).
  function headingText(h) {
    var c = h.cloneNode(true);
    var extra = c.querySelectorAll(".badge, .anchor");
    for (var n = 0; n < extra.length; n++) extra[n].parentNode.removeChild(extra[n]);
    return c.textContent.replace(/\s+/g, " ").trim();
  }
  var heads = document.querySelectorAll("main h2[id]");
  var liveSecs = [];
  for (var h = 0; h < heads.length; h++) liveSecs.push([heads[h].id, headingText(heads[h])]);
  var allHeads = document.querySelectorAll("main h2[id], main h3[id]");
  var pageHeads = [];
  for (var h2 = 0; h2 < allHeads.length; h2++) pageHeads.push([allHeads[h2], headingText(allHeads[h2])]);

  // A "#" link after every heading with an id, so that a reader can copy the address of a section.
  for (var t2 = 0; t2 < allHeads.length; t2++) {
    var a2 = document.createElement("a");
    a2.className = "anchor";
    a2.href = "#" + allHeads[t2].id;
    a2.setAttribute("aria-label", "Link to this section");
    a2.textContent = "#";
    allHeads[t2].appendChild(a2);
  }

  // The main text is the target of the "Skip to content" link.
  var main = document.querySelector("main");
  if (!main.id) main.id = "guide-content";
  main.setAttribute("tabindex", "-1");

  // Which chapters are folded open is kept per browser tab: every click on a fold button is stored.
  // A chapter that is reached from another page opens by itself, without storing that; on a reload
  // of the same page the stored choice counts.
  var OPEN_KEY = "ipp-guide-open";
  var LAST_KEY = "ipp-guide-last";
  var THEME_KEY = "ipp-guide-theme";
  var openSet = {};
  var lastPage = null;
  try {
    openSet = JSON.parse(sessionStorage.getItem(OPEN_KEY) || "{}") || {};
    lastPage = sessionStorage.getItem(LAST_KEY);
    sessionStorage.setItem(LAST_KEY, current);
  } catch (e) { openSet = {}; }

  // Ids of the frame start with "guide-" so that they never clash with the id of a heading.
  var items = CHAPTERS.map(function (c, k) {
    var here = k === currentNo;
    var secs = here ? liveSecs : c[2];
    var open = here ? (lastPage !== current || openSet[c[0]] !== false) : openSet[c[0]] === true;
    var subId = "guide-nav-" + k;
    var secItems = secs.map(function (s, j) {
      var num = k === 0 ? "" : '<span class="num">' + k + "." + (j + 1) + "</span>";
      return '<li><a href="' + c[0] + "#" + esc(s[0]) + '">' + num + '<span class="t">' + esc(s[1]) + "</span></a></li>";
    }).join("");
    return '<li data-page="' + c[0] + '"><div class="ch-row">' +
      '<a href="' + c[0] + '"' + (here ? ' aria-current="page"' : "") + '><span class="num">' + (k === 0 ? "" : k) + "</span>" +
      '<span class="t">' + esc(c[1]) + "</span></a>" +
      '<button class="tog" type="button" aria-expanded="' + open + '" aria-controls="' + subId + '" ' +
      'aria-label="Sections of ' + esc(c[1]) + '"></button></div>' +
      '<ol class="secs' + (k === 0 ? " plain" : "") + '" id="' + subId + '"' + (open ? "" : " hidden") + ">" + secItems + "</ol></li>";
  }).join("");

  // ---------- Frame: top bar, chapter column, "On this page", search dialog ----------
  var isMac = /Mac|iPhone|iPad/.test(navigator.platform || "");
  var bar = document.createElement("header");
  bar.className = "topbar";
  // Three parts, which on wide screens stand over the three columns below: name, search, tools.
  bar.innerHTML =
    '<div class="topbar-in">' +
    '<div class="id">' +
    '<button class="icon-btn menu" type="button" aria-expanded="false" aria-controls="guide-sidebar" aria-label="Chapters">' + icon(ICONS.menu, 20) + "</button>" +
    '<a class="brand" href="index.html" aria-label="i++ guide home"><img src="logo.svg" alt=""><b>Language Guide</b></a>' +
    '<span class="ver">' + VERSION + "</span></div>" +
    '<button class="find-open" type="button" aria-haspopup="dialog" aria-controls="guide-search">' + icon(ICONS.search, 17) +
    "<span>Search keywords, operators, sections…</span><kbd>" + (isMac ? "⌘" : "Ctrl") + " K</kbd></button>" +
    '<div class="tools"><div class="theme-pick">' +
    '<button class="icon-btn theme-btn" type="button" aria-haspopup="menu" aria-expanded="false" aria-controls="guide-theme-menu"></button>' +
    '<div class="theme-menu" id="guide-theme-menu" role="menu" aria-label="Theme" hidden></div></div></div>' +
    "</div>";

  var side = document.createElement("nav");
  side.className = "sidebar";
  side.id = "guide-sidebar";
  side.setAttribute("aria-label", "Chapters");
  side.innerHTML =
    '<div class="side-head"><a class="brand" href="index.html"><img src="logo.svg" alt="i++"></a>' +
    '<button class="icon-btn side-close" type="button" aria-label="Close chapters">' + icon(ICONS.close, 18) + "</button></div>" +
    '<p class="side-title">Chapters</p>' +
    '<ol class="chapters" id="guide-nav">' + items + "</ol>";

  var scrim = document.createElement("div");
  scrim.className = "scrim";

  var otp = document.createElement("aside");
  otp.className = "otp";
  otp.setAttribute("aria-label", "On this page");
  otp.innerHTML = '<p class="otp-title">On this page</p><ol>' + pageHeads.map(function (ph) {
    return '<li><a class="' + ph[0].tagName.toLowerCase() + '" href="#' + esc(ph[0].id) + '">' + esc(ph[1]) + "</a></li>";
  }).join("") + "</ol>" +
    '<a class="top-link" href="#">' + icon(ICONS.up, 14) + "Back to top</a>";

  var dialog = document.createElement("div");
  dialog.className = "search";
  dialog.id = "guide-search";
  dialog.hidden = true;
  dialog.innerHTML =
    '<div class="search-box" role="dialog" aria-modal="true" aria-label="Search the guide">' +
    '<div class="search-field">' + icon(ICONS.search, 20) +
    '<input type="search" id="guide-find" placeholder="Search keywords, types, operators, sections…" autocomplete="off" ' +
    'spellcheck="false" role="combobox" aria-expanded="true" aria-controls="guide-results" aria-autocomplete="list">' +
    '<kbd>Esc</kbd></div>' +
    '<ul class="results" id="guide-results" role="listbox" aria-label="Results"></ul>' +
    '<div class="search-empty"></div>' +
    '<div class="search-foot"><span><kbd>↑</kbd><kbd>↓</kbd> select</span><span><kbd>↵</kbd> open</span><span><kbd>Esc</kbd> close</span></div>' +
    "</div>";

  var body = document.body;
  body.insertBefore(dialog, body.firstChild);
  body.insertBefore(otp, body.firstChild);
  body.insertBefore(scrim, body.firstChild);
  body.insertBefore(side, body.firstChild);
  body.insertBefore(bar, body.firstChild);

  var skip = document.createElement("a");
  skip.className = "skip";
  skip.href = "#" + main.id;
  skip.textContent = "Skip to content";
  body.insertBefore(skip, bar);

  var footer = document.createElement("footer");
  footer.className = "foot";
  footer.innerHTML = "<div>i++ language guide · based on the i++ specification, " + esc(VERSION) + "</div>";
  main.insertAdjacentElement("afterend", footer);

  // ---------- Chapter column: folding, drawer on small screens ----------
  var menuButton = bar.querySelector(".menu");
  function setMenu(open) {
    side.classList.toggle("open", open);
    scrim.classList.toggle("open", open);
    menuButton.setAttribute("aria-expanded", String(open));
    if (open) {
      var cur = side.querySelector('[aria-current="page"]');
      (cur || side.querySelector("a")).focus();
    }
  }
  menuButton.addEventListener("click", function () { setMenu(!side.classList.contains("open")); });
  scrim.addEventListener("click", function () { setMenu(false); });
  side.querySelector(".side-close").addEventListener("click", function () { setMenu(false); menuButton.focus(); });
  side.addEventListener("click", function (ev) {
    var t = ev.target;
    if (t.classList.contains("tog")) {
      // Fold a chapter open or shut; remember the choice while the tab stays open.
      var list = document.getElementById(t.getAttribute("aria-controls"));
      var open = t.getAttribute("aria-expanded") !== "true";
      t.setAttribute("aria-expanded", String(open));
      list.hidden = !open;
      openSet[t.closest("li").getAttribute("data-page")] = open;
      try { sessionStorage.setItem(OPEN_KEY, JSON.stringify(openSet)); } catch (e) { /* not stored */ }
    } else if (t.closest && t.closest(".secs a")) {
      setMenu(false);
    }
  });

  // ---------- Theme: a small menu with System (follows light/dark of the system), Light, Light grey, Dark grey, Dark ----------
  // The <head> of every page applies a stored choice before the page is drawn, so that it does not flash.
  // [id, name, colour of the sample dot]; "auto" sets no data-theme at all.
  var THEMES = [
    ["auto", "System", "linear-gradient(135deg, #FFFFFF 50%, #0D1110 50%)"],
    ["light", "Light", "#FFFFFF"],
    ["light-grey", "Light grey", "#C9CFCC"],
    ["dark-grey", "Dark grey", "#272C2A"],
    ["dark", "Dark", "#0D1110"]
  ];
  var themePick = bar.querySelector(".theme-pick");
  var themeButton = themePick.querySelector(".theme-btn");
  var themeMenu = themePick.querySelector(".theme-menu");
  themeMenu.innerHTML = '<p class="mh" aria-hidden="true">Theme</p>' + THEMES.map(function (t, n) {
    return (n === 1 ? '<hr role="separator">' : "") +
      '<button type="button" role="menuitemradio" aria-checked="false" tabindex="-1" data-theme-choice="' + t[0] + '">' +
      '<span class="sw" style="background:' + t[2] + '"></span><span>' + t[1] + "</span>" +
      '<span class="check">' + icon(ICONS.check, 16) + "</span></button>";
  }).join("");
  var themeItems = Array.prototype.slice.call(themeMenu.querySelectorAll("[data-theme-choice]"));
  var theme = "auto";
  // A theme that is not in the menu: the easter egg, reached by searching for "pretty".
  var HIDDEN_THEMES = { terminal: "Terminal" };
  function themeName(id) {
    for (var n = 0; n < THEMES.length; n++) if (THEMES[n][0] === id) return THEMES[n][1];
    return Object.prototype.hasOwnProperty.call(HIDDEN_THEMES, id) ? HIDDEN_THEMES[id] : null;
  }
  function applyTheme(choice) {
    theme = themeName(choice) ? choice : "auto";
    if (theme === "auto") root.removeAttribute("data-theme");
    else root.setAttribute("data-theme", theme);
    var glyph = theme === "auto" ? ICONS.auto : theme === "terminal" ? ICONS.term : /dark/.test(theme) ? ICONS.dark : ICONS.light;
    themeButton.innerHTML = icon(glyph, 19) + icon(ICONS.chev, 14);
    themeButton.setAttribute("data-theme-now", theme);
    themeButton.setAttribute("aria-label", "Theme: " + themeName(theme));
    themeButton.title = "Theme: " + themeName(theme);
    themeItems.forEach(function (b) {
      b.setAttribute("aria-checked", String(b.getAttribute("data-theme-choice") === theme));
    });
  }
  function setThemeMenu(open, focus) {
    themeMenu.hidden = !open;
    themeButton.setAttribute("aria-expanded", String(open));
    if (open) {
      var checked = themeMenu.querySelector('[aria-checked="true"]') || themeItems[0];
      (focus === "first" ? themeItems[0] : focus === "last" ? themeItems[themeItems.length - 1] : checked).focus();
    }
  }
  function storeTheme() {
    try {
      if (theme === "auto") localStorage.removeItem(THEME_KEY);
      else localStorage.setItem(THEME_KEY, theme);
    } catch (e) { /* not stored */ }
  }
  function chooseTheme(id) {
    applyTheme(id);
    storeTheme();
    setThemeMenu(false);
    themeButton.focus();
  }
  // Easter egg: "pretty" switches the terminal look on; searching it again goes back to the theme from before.
  var BEFORE_KEY = "ipp-guide-theme-before";
  function toggleTerminal() {
    if (theme === "terminal") {
      var back = null;
      try { back = localStorage.getItem(BEFORE_KEY); } catch (e) { /* not available */ }
      applyTheme(back === "terminal" ? "auto" : back);
    } else {
      try { localStorage.setItem(BEFORE_KEY, theme); } catch (e) { /* not stored */ }
      applyTheme("terminal");
    }
    storeTheme();
  }
  var storedTheme = null;
  try { storedTheme = localStorage.getItem(THEME_KEY); } catch (e) { /* not available */ }
  applyTheme(storedTheme);

  themeButton.addEventListener("click", function () { setThemeMenu(themeMenu.hidden); });
  themeButton.addEventListener("keydown", function (ev) {
    if (ev.key === "ArrowDown" || ev.key === "ArrowUp") {
      ev.preventDefault();
      setThemeMenu(true, ev.key === "ArrowUp" ? "last" : null);
    }
  });
  themeMenu.addEventListener("click", function (ev) {
    var item = ev.target.closest && ev.target.closest("[data-theme-choice]");
    if (item) chooseTheme(item.getAttribute("data-theme-choice"));
  });
  // Keyboard in the open menu: arrow keys, Home and End move, Enter or Space choose, Escape and Tab close.
  themeMenu.addEventListener("keydown", function (ev) {
    var at = themeItems.indexOf(document.activeElement);
    var to = -1;
    if (ev.key === "ArrowDown") to = (at + 1) % themeItems.length;
    else if (ev.key === "ArrowUp") to = (at - 1 + themeItems.length) % themeItems.length;
    else if (ev.key === "Home") to = 0;
    else if (ev.key === "End") to = themeItems.length - 1;
    else if (ev.key === "Escape") { ev.preventDefault(); ev.stopPropagation(); setThemeMenu(false); themeButton.focus(); return; }
    else if (ev.key === "Tab") { setThemeMenu(false); return; }
    if (to >= 0) { ev.preventDefault(); themeItems[to].focus(); }
  });
  // A click anywhere else closes the menu.
  document.addEventListener("click", function (ev) {
    if (!themeMenu.hidden && !themePick.contains(ev.target)) setThemeMenu(false);
  });

  // ---------- Search over keywords, types, operators, directives, terms and headings ----------
  // The list comes from terms.js; the headings of the open page are taken from the page itself.
  var TITLES = {};
  for (var c2 = 0; c2 < CHAPTERS.length; c2++) {
    TITLES[CHAPTERS[c2][0]] = c2 === 0 ? CHAPTERS[c2][1] : c2 + " · " + CHAPTERS[c2][1];
  }
  var KIND_ORDER = ["Keyword", "Type", "Operator", "Directive", "Built-in", "Term", "Section"];
  var KIND_GROUP = { Keyword: "Keywords", Type: "Types", Operator: "Operators", Directive: "Preprocessor directives",
    "Built-in": "Built-in functions", Term: "Words with a fixed meaning", Section: "Sections" };
  var entries = [];
  (window.IPP_TERMS || []).forEach(function (t) {
    entries.push({ label: t[0], kind: t[1], text: t[2], href: t[3] });
  });
  (window.IPP_HEADINGS || []).forEach(function (hd) {
    if (hd[1].split("#")[0] !== current) entries.push({ label: hd[0], kind: "Section", text: "", href: hd[1] });
  });
  pageHeads.forEach(function (ph) {
    entries.push({ label: ph[1], kind: "Section", text: "", href: current + "#" + ph[0].id });
  });

  // How well an entry fits the query: the name counts most; the meaning only helps from three letters on.
  function score(e, q) {
    var l = e.label.toLowerCase();
    if (l === q) return 100;
    if (l.indexOf(q) === 0) return 80 - Math.min(20, l.length - q.length);
    var at = l.indexOf(q);
    if (at > 0) return /[a-z0-9_]/.test(l.charAt(at - 1)) ? 40 : 60;
    if (q.length >= 3 && e.text.toLowerCase().indexOf(q) >= 0) return 20;
    return 0;
  }
  function markIn(text, q) {
    var at = text.toLowerCase().indexOf(q);
    if (!q || at < 0) return esc(text);
    return esc(text.slice(0, at)) + "<mark>" + esc(text.slice(at, at + q.length)) + "</mark>" + esc(text.slice(at + q.length));
  }

  var input = dialog.querySelector("#guide-find");
  var resultList = dialog.querySelector(".results");
  var emptyNote = dialog.querySelector(".search-empty");
  var hits = [];
  var active = -1;
  var opener = null;
  var SUGGEST = ["defer", "with", "cast", "@", "<<<", "i64", "str", "#define", "owned array"];

  function select(n) {
    var opts = resultList.querySelectorAll(".hit");
    if (!opts.length) { active = -1; input.removeAttribute("aria-activedescendant"); return; }
    active = (n + opts.length) % opts.length;
    for (var k = 0; k < opts.length; k++) opts[k].setAttribute("aria-selected", String(k === active));
    input.setAttribute("aria-activedescendant", opts[active].id);
    var o = opts[active];
    var top = o.offsetTop, bottom = top + o.offsetHeight;
    if (top < resultList.scrollTop + 8) resultList.scrollTop = top - 8;
    else if (bottom > resultList.scrollTop + resultList.clientHeight - 8) resultList.scrollTop = bottom - resultList.clientHeight + 8;
  }

  var lastQuery = "";
  function isSudo(q) { return q === "sudo" || q.indexOf("sudo ") === 0; }
  function shake() {
    var box = dialog.querySelector(".search-box");
    box.classList.remove("shake");
    void box.offsetWidth;          // restart the animation
    box.classList.add("shake");
  }
  function run() {
    var q = input.value.replace(/\s+/g, " ").trim().toLowerCase();
    // The easter egg fires once when the text becomes "pretty", not again for every further key.
    var egg = q === "pretty";
    if (egg && lastQuery !== "pretty") toggleTerminal();
    // A second one: "sudo" (also "sudo anything") is refused, and the search box shakes its head once.
    var denied = isSudo(q);
    if (denied && !isSudo(lastQuery)) shake();
    lastQuery = q;
    hits = [];
    if (q && !denied) {
      entries.forEach(function (e) {
        var s = score(e, q);
        if (s > 0) hits.push({ e: e, s: s });
      });
      hits.sort(function (a, b) {
        return b.s - a.s || KIND_ORDER.indexOf(a.e.kind) - KIND_ORDER.indexOf(b.e.kind) || a.e.label.length - b.e.label.length;
      });
      hits = hits.slice(0, 40);
      // Grouped by kind, groups in the order of their best hit.
      var groups = [];
      hits.forEach(function (hItem) { if (groups.indexOf(hItem.e.kind) < 0) groups.push(hItem.e.kind); });
      hits.sort(function (a, b) { return groups.indexOf(a.e.kind) - groups.indexOf(b.e.kind); });
    }
    var html = "";
    var lastKind = null;
    hits.forEach(function (hItem, n) {
      var e = hItem.e;
      if (e.kind !== lastKind) {
        html += '<li class="group" role="presentation">' + esc(KIND_GROUP[e.kind]) + "</li>";
        lastKind = e.kind;
      }
      var mono = e.kind !== "Section" && e.kind !== "Term";
      html += '<li class="hit" role="option" id="guide-hit-' + n + '" aria-selected="false">' +
        '<a href="' + esc(e.href) + '" tabindex="-1"><span class="lbl' + (mono ? " mono" : "") + '">' + markIn(e.label, q) + "</span>" +
        '<span class="where">' + esc(TITLES[e.href.split("#")[0]] || "") + "</span>" +
        (e.text ? '<span class="txt">' + esc(e.text) + "</span>" : "") + "</a></li>";
    });
    if (egg) {
      var on = theme === "terminal";
      html = '<li class="group" role="presentation">Easter egg</li>' +
        // The result leads to the hidden page with a small Snake game.
        '<li class="hit" role="option" id="guide-hit-egg" aria-selected="false"><a href="snake.html" data-egg tabindex="-1">' +
        '<span class="lbl mono">&gt;_ ' + (on ? "Terminal look on" : "Terminal look off") + "</span>" +
        '<span class="where">snake.ipp</span><span class="txt">Open me to play a little game. ' +
        (on ? "Search “pretty” again, or pick a theme, to leave the terminal look." : "The theme you had before is back.") +
        "</span></a></li>" + html;
    }
    resultList.innerHTML = html;
    resultList.hidden = hits.length === 0 && !egg;
    if (!q) {
      emptyNote.innerHTML = "<p>Type a keyword, a type, an operator or a topic.</p><div class=\"chips\">" +
        SUGGEST.map(function (s) { return '<button type="button">' + esc(s) + "</button>"; }).join("") + "</div>";
    } else if (denied) {
      emptyNote.innerHTML = '<p class="denied" role="alert"><b>sudo</b>Access denied. You seem a little sus!</p>';
    } else if (!hits.length) {
      emptyNote.innerHTML = "<p>Nothing found for “" + esc(input.value.trim()) + "”.</p>";
    }
    emptyNote.hidden = hits.length > 0 || egg;
    select(0);
  }

  function openSearch(text) {
    opener = document.activeElement;
    dialog.hidden = false;
    root.classList.add("lock");
    setMenu(false);
    setThemeMenu(false);
    input.value = text || "";
    run();
    input.focus();
    input.select();
  }
  function closeSearch() {
    dialog.hidden = true;
    root.classList.remove("lock");
    if (opener && opener.focus) opener.focus();
  }
  function go(link) {
    if (!link) return;
    var href = link.getAttribute("href");
    closeSearch();
    var id = href.split("#")[1];
    if (href.split("#")[0] === current && id && document.getElementById(id)) {
      // Same page: changing the hash scrolls there and marks the heading; if it is already the hash, scroll again.
      if (location.hash === "#" + id) document.getElementById(id).scrollIntoView({ block: "start" });
      else location.hash = id;
      return;
    }
    location.href = href;
  }

  bar.querySelector(".find-open").addEventListener("click", function () { openSearch(""); });
  input.addEventListener("input", run);
  input.addEventListener("keydown", function (ev) {
    if (ev.key === "ArrowDown") { ev.preventDefault(); select(active + 1); }
    else if (ev.key === "ArrowUp") { ev.preventDefault(); select(active - 1); }
    else if (ev.key === "Enter") {
      ev.preventDefault();
      var opt = resultList.querySelectorAll(".hit")[active];
      if (opt) go(opt.querySelector("a"));
    }
  });
  dialog.addEventListener("click", function (ev) {
    var chip = ev.target.closest && ev.target.closest(".chips button");
    if (chip) { input.value = chip.textContent; run(); input.focus(); return; }
    var link = ev.target.closest && ev.target.closest(".hit a");
    if (link) { ev.preventDefault(); go(link); return; }
    if (ev.target === dialog) closeSearch();
  });
  resultList.addEventListener("mousemove", function (ev) {
    var opt = ev.target.closest && ev.target.closest(".hit");
    if (!opt) return;
    var opts = Array.prototype.slice.call(resultList.querySelectorAll(".hit"));
    var n = opts.indexOf(opt);
    if (n !== active) select(n);
  });

  // Keyboard: Ctrl K (Cmd K) or "/" opens the search; Escape closes the search or the chapter drawer.
  document.addEventListener("keydown", function (ev) {
    var tag = ev.target && ev.target.tagName;
    var typing = tag === "INPUT" || tag === "TEXTAREA" || (ev.target && ev.target.isContentEditable);
    if ((ev.key === "k" || ev.key === "K") && (ev.ctrlKey || ev.metaKey)) {
      ev.preventDefault();
      if (dialog.hidden) openSearch(""); else closeSearch();
    } else if (ev.key === "/" && !typing && dialog.hidden && !ev.ctrlKey && !ev.metaKey && !ev.altKey) {
      ev.preventDefault();
      openSearch("");
    } else if (ev.key === "Escape") {
      if (!dialog.hidden) { ev.preventDefault(); closeSearch(); }
      else if (side.classList.contains("open")) { setMenu(false); menuButton.focus(); }
    } else if (ev.key === "Tab" && !dialog.hidden) {
      ev.preventDefault();   // the dialog has one field; the results are chosen with the arrow keys
      input.focus();
    }
  });

  // ---------- Mark the section that is being read, in the chapter column and in "On this page" ----------
  var sideLinks = side.querySelectorAll('li[data-page="' + current + '"] .secs a');
  var otpLinks = otp.querySelectorAll("ol a");
  var shownSec = -2, shownHead = -2;
  function mark() {
    var activeSec = -1, activeHead = -1;
    var limit = 120;
    for (var n = 0; n < heads.length; n++) if (heads[n].getBoundingClientRect().top < limit) activeSec = n;
    for (var m = 0; m < pageHeads.length; m++) if (pageHeads[m][0].getBoundingClientRect().top < limit) activeHead = m;
    if (activeHead !== shownHead) {
      shownHead = activeHead;
      for (var o = 0; o < otpLinks.length; o++) {
        if (o === activeHead) otpLinks[o].setAttribute("aria-current", "location");
        else otpLinks[o].removeAttribute("aria-current");
      }
    }
    if (activeSec === shownSec) return;
    shownSec = activeSec;
    for (var s = 0; s < sideLinks.length; s++) {
      if (s === activeSec) sideLinks[s].setAttribute("aria-current", "location");
      else sideLinks[s].removeAttribute("aria-current");
    }
    // Keep the marked section in view in the chapter column.
    var link = sideLinks[activeSec];
    if (link && side.scrollHeight > side.clientHeight) {
      var lr = link.getBoundingClientRect(), sr = side.getBoundingClientRect();
      if (lr.top < sr.top + 40 || lr.bottom > sr.bottom - 40) side.scrollTop += lr.top - sr.top - side.clientHeight / 2;
    }
  }
  var pending = false;
  window.addEventListener("scroll", function () {
    if (pending) return;
    pending = true;
    requestAnimationFrame(function () { pending = false; mark(); });
  }, { passive: true });
  mark();
  // Start with the open chapter in view in the chapter column.
  var curRow = side.querySelector('[aria-current="page"]');
  if (curRow && side.scrollHeight > side.clientHeight) {
    side.scrollTop = Math.max(0, curRow.getBoundingClientRect().top - side.getBoundingClientRect().top - 80);
  }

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
})();
