(function () {
  var KEYWORDS = "fn const return if else while for break continue goto defer null true false class new this with as import export protected extends implements interface abstract final override super static unsafe_static unsynced instanceof unsafe_cast cast delete ref primitive_type primitive_num synchronized volatile lambda DLL_PATH import_from".split(" ");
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
})();
