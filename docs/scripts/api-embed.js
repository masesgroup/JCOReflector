(function () {
  var root = document.getElementById('jb-api');
  if (!root) return;
  var prefix = root.getAttribute('data-prefix');
  var versions = root.getAttribute('data-versions').split(',');
  var frame = document.getElementById('jb-api-frame');
  var select = document.getElementById('jb-api-version');
  var openLink = document.getElementById('jb-api-open');
  var fsBtn = document.getElementById('jb-api-fullscreen');
  var note = document.getElementById('jb-api-note');
  var SAFE = /^[A-Za-z0-9_\-.\/%~]+$/;
  var inFrame = new RegExp('^/' + prefix + '([^/]+)/(.+)$');

  function fromHash() {
    var h = location.hash.replace(/^#/, '');
    var i = h.indexOf('/');
    var v = i < 0 ? h : h.slice(0, i);
    var p = i < 0 ? '' : h.slice(i + 1);
    if (versions.indexOf(v) < 0) v = versions[0];
    if (!p || !SAFE.test(p) || p.indexOf('..') >= 0) p = 'index.html';
    return { v: v, p: p };
  }

  function fromFrame() {
    try {
      var m = frame.contentWindow.location.pathname.match(inFrame);
      if (m && versions.indexOf(m[1]) >= 0) return { v: m[1], p: m[2] };
    } catch (e) { /* not reachable: ignore */ }
    return null;
  }

  function url(c) { return '/' + prefix + c.v + '/' + c.p; }

  function show(c) {
    var now = fromFrame();
    select.value = c.v;
    openLink.href = url(c);
    if (now && now.v === c.v && now.p === c.p) return;
    frame.setAttribute('src', url(c));
  }

  function missing() {
    try {
      var d = frame.contentDocument;
      var t = (d.title || '') + ' ' + (d.body ? d.body.textContent.slice(0, 300) : '');
      return /\b404\b|not found/i.test(t);
    } catch (e) { return false; }
  }

  frame.addEventListener('load', function () {
    if (note) note.hidden = !missing();
    var c = fromFrame();
    if (!c) return;
    select.value = c.v;
    openLink.href = url(c);
    history.replaceState(null, '', '#' + c.v + '/' + c.p);
  });

  select.addEventListener('change', function () { location.hash = '#' + select.value; });
  window.addEventListener('hashchange', function () { show(fromHash()); });
  fsBtn.addEventListener('click', function () {
    if (frame.requestFullscreen) frame.requestFullscreen(); else window.open(openLink.href, '_blank');
  });

  if (location.hash) show(fromHash());
})();
