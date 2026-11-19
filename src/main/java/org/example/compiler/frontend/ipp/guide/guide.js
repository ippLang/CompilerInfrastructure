(function () {
  var KEYWORDS = "fn const return if else while for break continue goto defer switch case default yield match null true false class new this with as import export protected extends implements interface abstract final override super static unsafe_static unsynced instanceof unsafe_cast cast delete ref primitive_type primitive_num synchronized volatile threadlocker lambda DLL_PATH import_from".split(" ");
  var TYPES = "i8 i16 i32 i64 u8 u16 u32 u64 f32 f64 chr bool str".split(" ");
  var TOKEN = new RegExp(
    [
      "(//[^\\n]*|/\\*[\\s\\S]*?(?:\\*/|$))",
      "((?:u8)?\"\"\"[\\s\\S]*?\"\"\")",
      "((?:u8)?\"(?:\\\\[\\s\\S]|[^\"\\\\\\n])*\"?)",
      "('(?:\\\\.|[^'\\\\\\n])*'?)",
      "(\\b0x[0-9A-Fa-f_]+\\b|\\b0b[01_]+\\b|\\b0o[0-7_]+\\b|\\b\\d[\\d_]*(?:\\.\\d*)?(?:[eE][+-]?\\d+)?f?)",
      "([A-Za-z_\\u00C0-\\uFFFF][A-Za-z0-9_\\u00C0-\\uFFFF]*)",
      "(#[a-z][a-z-]*)"
    ].join("|"),
    "g"
  );

  function escapeHtml(s) {
    return s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
  }

  function span(cls, text) {
    return '<span class="' + cls + '">' + escapeHtml(text) + "</span>";
  }

  function highlight(src) {
    var out = "";
    var last = 0;
    var m;
    TOKEN.lastIndex = 0;
    while ((m = TOKEN.exec(src)) !== null) {
      out += escapeHtml(src.slice(last, m.index));
      if (m[1]) out += span("hl-c", m[1]);
      else if (m[2] || m[3] || m[4]) out += span("hl-s", m[0]);
      else if (m[5]) out += span("hl-n", m[5]);
      else if (m[7]) out += span("hl-k", m[7]);
      else if (KEYWORDS.indexOf(m[6]) >= 0) out += span("hl-k", m[6]);
      else if (TYPES.indexOf(m[6]) >= 0) out += span("hl-t", m[6]);
      else out += escapeHtml(m[0]);
      last = TOKEN.lastIndex;
      if (m[0].length === 0) TOKEN.lastIndex++;
    }
    return out + escapeHtml(src.slice(last));
  }

  var blocks = document.querySelectorAll("pre code.ipp");
  for (var i = 0; i < blocks.length; i++) {
    blocks[i].innerHTML = highlight(blocks[i].textContent);
  }

  // Copy button on every code block. The block is wrapped in div.code so that the button stays in place
  // when the code scrolls sideways.
  var ICON_COPY = '<svg viewBox="0 0 16 16" width="15" height="15" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.4">' +
    '<rect x="5.5" y="5.5" width="8" height="8" rx="1.2"/><path d="M10.5 3.5v-.8a1.2 1.2 0 0 0-1.2-1.2H3.7a1.2 1.2 0 0 0-1.2 1.2v5.6a1.2 1.2 0 0 0 1.2 1.2h.8"/></svg>';
  var ICON_DONE = '<svg viewBox="0 0 16 16" width="15" height="15" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.8">' +
    '<path d="M3 8.5l3.2 3.2L13 4.8"/></svg>';

  function copyText(text) {
    if (navigator.clipboard && window.isSecureContext !== false) {
      return navigator.clipboard.writeText(text).catch(function () { return copyFallback(text); });
    }
    return copyFallback(text);
  }

  function copyFallback(text) {
    return new Promise(function (resolve, reject) {
      var area = document.createElement("textarea");
      area.value = text;
      area.setAttribute("readonly", "");
      area.style.position = "fixed";
      area.style.opacity = "0";
      document.body.appendChild(area);
      area.select();
      var ok = false;
      try { ok = document.execCommand("copy"); } catch (e) { ok = false; }
      document.body.removeChild(area);
      if (ok) resolve(); else reject(new Error("copy failed"));
    });
  }

  var pres = document.querySelectorAll("main pre");
  for (var p = 0; p < pres.length; p++) {
    var pre = pres[p];
    var wrap = document.createElement("div");
    wrap.className = "code";
    pre.parentNode.insertBefore(wrap, pre);
    wrap.appendChild(pre);
    var btn = document.createElement("button");
    btn.type = "button";
    btn.className = "copy";
    btn.title = "Copy code";
    btn.setAttribute("aria-label", "Copy code");
    btn.innerHTML = ICON_COPY;
    wrap.appendChild(btn);
  }

  // Screen readers do not announce a changed button label, so the result of a copy is said here.
  var said = document.createElement("div");
  said.className = "sr-only";
  said.setAttribute("aria-live", "polite");
  document.body.appendChild(said);
  function say(text) {
    said.textContent = "";
    setTimeout(function () { said.textContent = text; }, 50);
  }

  document.addEventListener("click", function (ev) {
    var btn = ev.target.closest ? ev.target.closest("button.copy") : null;
    if (!btn) return;
    var text = btn.parentNode.querySelector("pre").textContent.replace(/\s+$/, "") + "\n";
    copyText(text).then(function () {
      btn.innerHTML = ICON_DONE;
      btn.classList.add("done");
      btn.setAttribute("aria-label", "Copied");
      btn.title = "Copied";
      say("Code copied");
    }, function () {
      btn.title = "Copying is not possible here";
      say("Copying is not possible here");
    }).then(function () {
      clearTimeout(btn._reset);
      btn._reset = setTimeout(function () {
        btn.innerHTML = ICON_COPY;
        btn.classList.remove("done");
        btn.setAttribute("aria-label", "Copy code");
        btn.title = "Copy code";
      }, 1600);
    });
  });

  // A table that is wider than the page scrolls sideways. Then it must be reachable with the keyboard
  // (arrow keys scroll it) and have a name for screen readers: the heading of its section.
  function nameOf(el) {
    for (var n = el.previousElementSibling; n; n = n.previousElementSibling) {
      if (/^H[23]$/.test(n.tagName)) {
        var c = n.cloneNode(true);
        var extra = c.querySelectorAll(".anchor, .badge");
        for (var x = 0; x < extra.length; x++) extra[x].parentNode.removeChild(extra[x]);
        return c.textContent.replace(/\s+/g, " ").trim();
      }
    }
    return "";
  }
  function markScrollTables() {
    var tables = document.querySelectorAll("main .tbl");
    for (var n = 0; n < tables.length; n++) {
      var box = tables[n];
      if (box.scrollWidth > box.clientWidth + 1) {
        box.setAttribute("tabindex", "0");
        box.setAttribute("role", "region");
        box.setAttribute("aria-label", "Table" + (nameOf(box) ? ": " + nameOf(box) : "") + " (scrolls sideways)");
      } else {
        box.removeAttribute("tabindex");
        box.removeAttribute("role");
        box.removeAttribute("aria-label");
      }
    }
  }
  markScrollTables();
  var resizing = 0;
  window.addEventListener("resize", function () {
    clearTimeout(resizing);
    resizing = setTimeout(markScrollTables, 200);
  });
  if (document.fonts && document.fonts.ready) document.fonts.ready.then(markScrollTables);
})();
