// snake.ipp – the hidden page of the guide (reached through the search: "pretty", then the result).
// A small Snake game on a 21 × 21 board: eat the semicolons, do not hit the wall or yourself.
// Keys: arrows or WASD steer, Space pauses, Enter starts. On touch screens: swipe on the board or use the pad.
(function () {
  var N = 21;                      // cells per side
  var START_MS = 140, MIN_MS = 60, FASTER_MS = 4;
  var BEST_KEY = "ipp-snake-best";
  var COLORS = { bg: "#030703", grid: "rgba(62, 240, 106, 0.07)", body: "#2BD45A", head: "#9DFFB5", food: "#FFD866" };

  var wrap = document.getElementById("board-wrap");
  var canvas = document.getElementById("board");
  var ctx = canvas.getContext ? canvas.getContext("2d") : null;   // null where there is no canvas (tests)
  var overlay = document.getElementById("overlay");
  var title = overlay.querySelector(".ov-title");
  var line = overlay.querySelector(".ov-line");
  var scoreEl = document.getElementById("score");
  var bestEl = document.getElementById("best");
  var said = document.getElementById("said");

  var snake, dir, queue, food, score, stepMs, acc = 0, last = 0, state = "ready";
  var best = 0;
  try { best = parseInt(localStorage.getItem(BEST_KEY), 10) || 0; } catch (e) { best = 0; }

  function reset() {
    var mid = (N - 1) / 2;
    snake = [{ x: mid, y: mid }, { x: mid - 1, y: mid }, { x: mid - 2, y: mid }];
    dir = { x: 1, y: 0 };
    queue = [];
    score = 0;
    stepMs = START_MS;
    acc = 0;
    placeFood();
    hud();
  }

  function placeFood() {
    var free = [];
    for (var y = 0; y < N; y++) {
      for (var x = 0; x < N; x++) {
        if (!onSnake(x, y, snake.length)) free.push({ x: x, y: y });
      }
    }
    food = free.length ? free[Math.floor(Math.random() * free.length)] : null;
  }

  function onSnake(x, y, count) {
    for (var n = 0; n < count; n++) if (snake[n].x === x && snake[n].y === y) return true;
    return false;
  }

  function hud() {
    scoreEl.textContent = score;
    bestEl.textContent = best;
    canvas.setAttribute("aria-label", "Snake board. Score " + score + ". Length " + snake.length + ".");
  }

  function setState(s) {
    state = s;
    wrap.setAttribute("data-state", s);
    overlay.hidden = s === "running";
    if (s === "ready") { title.textContent = "snake.ipp"; line.textContent = "Press Enter or tap to start"; }
    else if (s === "paused") { title.textContent = "Paused"; line.textContent = "Space to go on"; }
    else if (s === "over") {
      title.textContent = food ? "Game over" : "You win";
      line.textContent = "Score " + score + " · Enter or tap to play again";
      say((food ? "Game over. " : "You win. ") + "Score " + score + ".");
    }
  }

  function say(text) {
    said.textContent = "";
    setTimeout(function () { said.textContent = text; }, 50);
  }

  function start() {
    if (state === "over" || state === "ready") reset();
    setState("running");
    last = 0;
  }

  // A turn is queued, so that two quick key presses between two steps both count; turning back is ignored.
  function turn(x, y) {
    var ahead = queue.length ? queue[queue.length - 1] : dir;
    if ((x === -ahead.x && y === -ahead.y) || (x === ahead.x && y === ahead.y)) return;
    if (queue.length < 3) queue.push({ x: x, y: y });
    if (state === "ready") start();
  }

  function step() {
    if (queue.length) dir = queue.shift();
    var head = { x: snake[0].x + dir.x, y: snake[0].y + dir.y };
    var eats = food && head.x === food.x && head.y === food.y;
    var wall = head.x < 0 || head.y < 0 || head.x >= N || head.y >= N;
    // The tail moves away in the same step, unless the snake grows.
    if (wall || onSnake(head.x, head.y, eats ? snake.length : snake.length - 1)) {
      over();
      return;
    }
    snake.unshift(head);
    if (eats) {
      score++;
      stepMs = Math.max(MIN_MS, stepMs - FASTER_MS);
      placeFood();
      if (!food) { hud(); over(); return; }
    } else {
      snake.pop();
    }
    hud();
  }

  function over() {
    if (score > best) {
      best = score;
      try { localStorage.setItem(BEST_KEY, String(best)); } catch (e) { /* not stored */ }
    }
    hud();
    setState("over");
  }

  // ---------- Drawing ----------
  function fit() {
    if (!ctx) return;
    var css = canvas.getBoundingClientRect().width || 480;
    var px = Math.round(css * (window.devicePixelRatio || 1));
    if (canvas.width !== px) { canvas.width = px; canvas.height = px; }
  }

  function draw() {
    if (!ctx) return;
    var size = canvas.width, c = size / N;
    ctx.fillStyle = COLORS.bg;
    ctx.fillRect(0, 0, size, size);
    ctx.fillStyle = COLORS.grid;
    for (var y = 0; y < N; y++) {
      for (var x = 0; x < N; x++) ctx.fillRect(x * c + c / 2 - 1, y * c + c / 2 - 1, 2, 2);
    }
    if (food) {
      ctx.fillStyle = COLORS.food;
      ctx.shadowColor = COLORS.food;
      ctx.shadowBlur = c * 0.6;
      ctx.font = "700 " + Math.round(c * 0.95) + "px 'IBM Plex Mono', Consolas, monospace";
      ctx.textAlign = "center";
      ctx.textBaseline = "middle";
      ctx.fillText(";", food.x * c + c / 2, food.y * c + c / 2 + c * 0.04);
    }
    ctx.shadowColor = COLORS.body;
    ctx.shadowBlur = c * 0.4;
    for (var n = snake.length - 1; n >= 0; n--) {
      ctx.fillStyle = n === 0 ? COLORS.head : COLORS.body;
      var gap = n === 0 ? 1 : Math.max(1, c * 0.1);
      ctx.fillRect(snake[n].x * c + gap, snake[n].y * c + gap, c - 2 * gap, c - 2 * gap);
    }
    ctx.shadowBlur = 0;
    // eyes, looking where the snake goes
    var h = snake[0];
    ctx.fillStyle = COLORS.bg;
    var ex = h.x * c + c / 2 + dir.x * c * 0.18, ey = h.y * c + c / 2 + dir.y * c * 0.18;
    var px = dir.y * c * 0.2, py = dir.x * c * 0.2, r = Math.max(1.5, c * 0.09);
    ctx.fillRect(ex + px - r, ey + py - r, 2 * r, 2 * r);
    ctx.fillRect(ex - px - r, ey - py - r, 2 * r, 2 * r);
  }

  function frame(t) {
    if (state === "running") {
      if (last) acc += Math.min(t - last, 250);
      last = t;
      while (acc >= stepMs && state === "running") {
        acc -= stepMs;
        step();
      }
    }
    draw();
    requestAnimationFrame(frame);
  }

  // ---------- Input ----------
  var KEYS = {
    ArrowUp: [0, -1], ArrowDown: [0, 1], ArrowLeft: [-1, 0], ArrowRight: [1, 0],
    w: [0, -1], s: [0, 1], a: [-1, 0], d: [1, 0], W: [0, -1], S: [0, 1], A: [-1, 0], D: [1, 0]
  };
  document.addEventListener("keydown", function (ev) {
    if (ev.ctrlKey || ev.metaKey || ev.altKey) return;
    var k = KEYS[ev.key];
    if (k) {
      ev.preventDefault();
      if (state === "over") return;
      if (state === "paused") setState("running");
      turn(k[0], k[1]);
    } else if (ev.key === " ") {
      ev.preventDefault();
      if (state === "running") setState("paused");
      else if (state === "paused") { setState("running"); last = 0; }
      else start();
    } else if (ev.key === "Enter" && state !== "running") {
      ev.preventDefault();
      if (state === "paused") { setState("running"); last = 0; } else start();
    } else if (ev.key === "Escape" && state === "running") {
      setState("paused");
    }
  });

  overlay.addEventListener("click", function () {
    if (state === "paused") { setState("running"); last = 0; } else start();
  });

  var touch = null;
  canvas.addEventListener("touchstart", function (ev) {
    var t = ev.touches[0];
    touch = { x: t.clientX, y: t.clientY };
  }, { passive: true });
  canvas.addEventListener("touchend", function (ev) {
    if (!touch) return;
    var t = ev.changedTouches[0];
    var dx = t.clientX - touch.x, dy = t.clientY - touch.y;
    touch = null;
    if (Math.max(Math.abs(dx), Math.abs(dy)) < 18) return;
    if (Math.abs(dx) > Math.abs(dy)) turn(dx > 0 ? 1 : -1, 0);
    else turn(0, dy > 0 ? 1 : -1);
  });

  var pad = document.getElementById("pad");
  pad.addEventListener("pointerdown", function (ev) {
    var b = ev.target.closest && ev.target.closest("button[data-dir]");
    if (!b) return;
    ev.preventDefault();
    var d = b.getAttribute("data-dir").split(",");
    if (state === "over") { start(); return; }
    if (state === "paused") setState("running");
    turn(Number(d[0]), Number(d[1]));
  });

  document.addEventListener("visibilitychange", function () {
    if (document.hidden && state === "running") setState("paused");
  });
  window.addEventListener("resize", fit);

  reset();
  setState("ready");
  fit();
  requestAnimationFrame(frame);
})();
