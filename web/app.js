/* Oya web prototype. Plain JS, no build step.
   S = saved data (localStorage). U = screen state (not saved). */
(function () {
  'use strict';

  // The demo runs at a fixed "now" so "Next up · in 25 min" always reads like the design.
  const NOW = 12 * 60 + 35;
  const KEY = 'oya-demo-v2';
  const CATS = ['Work', 'Money', 'Family', 'Errands', 'Health', 'Personal'];
  const $app = document.getElementById('app');
  const $toast = document.getElementById('toast');
  const $status = document.getElementById('statusbar');

  // ---------- helpers ----------
  const esc = s => String(s == null ? '' : s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const norm = m => ((m % 1440) + 1440) % 1440;
  const clock = m => { m = norm(m); const h = Math.floor(m / 60) % 12 || 12; return h + ':' + String(m % 60).padStart(2, '0'); };
  const ampm = m => (norm(m) < 720 ? 'AM' : 'PM');
  const fmt = m => clock(m) + ' ' + ampm(m);
  const dur = m => (m < 60 ? m + ' min' : m % 60 === 0 ? m / 60 + ' hr' : Math.floor(m / 60) + ' hr ' + (m % 60) + ' min');
  const toHHMM = m => String(Math.floor(norm(m) / 60)).padStart(2, '0') + ':' + String(norm(m) % 60).padStart(2, '0');
  const fromHHMM = v => { const [h, mm] = v.split(':').map(Number); return h * 60 + mm; };
  const icon = (name, size) => `<span class="mi${size ? ' s' + size : ''}" aria-hidden="true">${name}</span>`;
  const DAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
  const FULLDAYS = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
  const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
  const addDays = n => { const d = new Date(); d.setHours(12, 0, 0, 0); d.setDate(d.getDate() + n); return d; };
  const shortDate = d => DAYS[d.getDay()] + ' ' + d.getDate() + ' ' + MONTHS[d.getMonth()];
  const upperDate = d => (DAYS[d.getDay()] + ' · ' + d.getDate() + ' ' + MONTHS[d.getMonth()]).toUpperCase();
  const plural = (n, w) => n + ' ' + w + (n === 1 ? '' : 's');

  // ---------- data ----------
  function seed() {
    let id = 1;
    const t = (title, cat, day, time, extra) => Object.assign({ id: id++, title, cat, day, t: time, due: false, done: false }, extra || {});
    const fri = addDays(((5 - new Date().getDay()) + 7) % 7 || 7);
    const sat = addDays(((6 - new Date().getDay()) + 7) % 7 || 7);
    return {
      v: 2, onboarded: false, name: 'Tolu', wake: 390, bed: 1380, notify: false,
      checkins: { morning: { on: true, t: 420 }, midday: { on: false, t: 780 }, evening: { on: true, t: 1230 } },
      tasks: [
        t('Morning run', 'Health', 'today', 390, { done: true }),
        t('Finish work proposal', 'Work', 'today', 540, { done: true }),
        t('Send invoice to Kemi', 'Money', 'today', 630, { done: true }),
        t('Team stand-up', 'Work', 'today', 660, { done: true }),
        t('Pay electricity bill', 'Money', 'today', 780, { badge: 'Due 5:00 PM' }),
        t('Call mum', 'Family', 'today', 1140),
        t('Buy foodstuff', 'Errands', 'today', null),
        t('Send CV to 3 companies', 'Work', 'yesterday', null),
        t('Go to the bank', 'Money', 'tomorrow', 600),
        t('Gym session', 'Health', 'tomorrow', 390),
        t('Pay rent', 'Money', 'week', null, { dateLabel: shortDate(fri) }),
        t('Buy a gift for Ada', 'Family', 'week', 1020, { dateLabel: shortDate(sat) }),
      ],
      history: [],
      nextId: 100,
      plan: {
        quote: 'I have work from 9 to 5, need to visit the ATM, buy groceries and exercise.',
        breathing: 15, clashDismissed: false,
        items: [
          { id: 1, title: 'Work', min: 480, fixed: 540 },
          { id: 2, title: 'Get ready and commute', min: 60, fixed: 480 },
          { id: 3, title: 'Call mum', min: 30, fixed: 1140, note: 'already on today' },
          { id: 4, title: 'Exercise', min: 45 },
          { id: 5, title: 'Visit ATM', min: 30 },
          { id: 6, title: 'Buy groceries', min: 45 },
        ],
      },
    };
  }
  function load() { try { const s = JSON.parse(localStorage.getItem(KEY)); return s && s.v === 2 ? s : null; } catch (e) { return null; } }
  let S = load() || seed();
  const save = () => { try { localStorage.setItem(KEY, JSON.stringify(S)); } catch (e) { /* private mode */ } };

  const U = {
    view: S.onboarded ? 'myday' : 'welcome', filter: 'today', showDone: false,
    sheet: null, quick: { text: '', day: null, cat: null },
    asst: { msg: null, drafts: [], input: '' },
    planStage: 'review', reminderId: null, follow: null,
  };

  function update(fn) { if (fn) fn(); save(); render(); }
  let toastTimer;
  function toast(msg) { $toast.textContent = msg; $toast.classList.add('on'); clearTimeout(toastTimer); toastTimer = setTimeout(() => $toast.classList.remove('on'), 2200); }
  const task = id => S.tasks.find(x => x.id === Number(id));
  const newId = () => S.nextId++;

  // ---------- the "AI" (a few rules standing in for the real assistant) ----------
  const WEEKDAYS = ['sunday', 'monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'saturday'];
  function catFor(text) {
    const s = text.toLowerCase();
    if (/\b(pay|transfer|send money|bank|rent|bill|atm|naira|invoice|\d+k)\b/.test(s)) return 'Money';
    if (/\b(mum|mom|mother|dad|father|sister|brother|aunty|uncle|family|wife|husband|kids?)\b/.test(s)) return 'Family';
    if (/\b(gym|workout|exercise|run|doctor|hospital|clinic|drugs|medicine|dentist|walk)\b/.test(s)) return 'Health';
    if (/\b(buy|market|groceries|foodstuff|data|airtime|shop|pick up|collect)\b/.test(s)) return 'Errands';
    if (/\b(work|report|meeting|email|cv|proposal|client|presentation|deadline|office|submit)\b/.test(s)) return 'Work';
    return 'Personal';
  }
  function parse(text) {
    let s = ' ' + text.trim() + ' ';
    const low = () => s.toLowerCase();
    let day = 'today', dateLabel = null, t = null, due = false;
    if (/\b(tomorrow|tmrw|tmr)\b/i.test(s)) { day = 'tomorrow'; s = s.replace(/\b(tomorrow|tmrw|tmr)\b/ig, ' '); }
    else if (/\b(today|tonight)\b/i.test(s)) { if (/\btonight\b/i.test(s)) t = 1200; s = s.replace(/\b(today|tonight)\b/ig, ' '); }
    else {
      const wd = WEEKDAYS.findIndex(w => new RegExp('\\b(on )?' + w + '\\b', 'i').test(s));
      if (wd >= 0) {
        const diff = ((wd - new Date().getDay()) + 7) % 7 || 7;
        day = diff === 1 ? 'tomorrow' : 'week'; dateLabel = shortDate(addDays(diff));
        s = s.replace(new RegExp('\\b(on )?' + WEEKDAYS[wd] + '\\b', 'ig'), ' ');
      }
    }
    const m = low().match(/\b(by|before|at|around|for)?\s*(\d{1,2})(?:[:.](\d{2}))?\s*(am|pm)\b/);
    if (m) {
      let h = Number(m[2]) % 12; if (m[4] === 'pm') h += 12;
      t = h * 60 + Number(m[3] || 0); due = m[1] === 'by' || m[1] === 'before';
      s = s.slice(0, m.index) + ' ' + s.slice(m.index + m[0].length);
    } else if (/\b(noon|midday)\b/i.test(s)) { t = 720; s = s.replace(/\b(at )?(noon|midday)\b/ig, ' '); }
    else if (/\bmorning\b/i.test(s)) { t = 480; s = s.replace(/\b(in the |this |tomorrow )?morning\b/ig, ' '); }
    else if (/\bevening\b/i.test(s)) { t = 1080; s = s.replace(/\b(in the |this )?evening\b/ig, ' '); }
    let title = s.replace(/\s+/g, ' ').replace(/\b(by|before|at|on|around)\s*$/i, '').replace(/^\s*(i need to|i have to|remind me to|need to|i should)\s+/i, '').trim();
    title = title.replace(/[.,;]+$/, '');
    if (!title) title = text.trim();
    title = title.charAt(0).toUpperCase() + title.slice(1);
    const cat = catFor(text);
    const needsTime = t == null && /\b(bank|meet|meeting|appointment|doctor|hospital|go to|visit|pick up|interview)\b/i.test(text);
    return { title, day, dateLabel, t, due, cat, needsTime };
  }
  function parseMany(text) {
    return text.split(/,|;|\band then\b|\bthen\b|\balso\b|\band\b(?=\s+(?:call|pay|buy|go|send|visit|book|get|pick|finish|meet|remind|check|clean|cook|submit|email|text|transfer|gym|run))/i)
      .map(x => x.trim()).filter(x => x.length > 2).map(parse);
  }
  const dayLabel = p => p.day === 'today' ? 'Today' : p.day === 'tomorrow' ? 'Tomorrow' : (p.dateLabel || 'This week');
  const whenLabel = p => p.t == null ? dayLabel(p) + ' · anytime' : dayLabel(p) + ' · ' + (p.due ? 'by ' : '') + fmt(p.t);
  const reminderLine = p => p.t == null ? 'With your morning plan' : `Heads-up ${fmt(p.t - 60)}, time to go ${fmt(p.t - 30)}, last call ${fmt(p.t - 10)}`;
  const dateFor = p => p.day === 'today' ? addDays(0) : p.day === 'tomorrow' ? addDays(1) : p.dateLabel ? null : addDays(3);

  function addParsed(p, time) {
    const t = time !== undefined ? time : p.t;
    S.tasks.push({ id: newId(), title: p.title, cat: p.cat, day: p.day, t, due: p.due, done: false, dateLabel: p.dateLabel || undefined, badge: p.due && t != null ? 'Due ' + fmt(t) : undefined });
  }

  // ---------- plan ----------
  function suggestPlan() {
    const P = S.plan, gap = P.breathing;
    const fixed = P.items.filter(i => i.fixed != null).map(i => ({ start: i.fixed, end: i.fixed + i.min, title: i.title, fixed: true }));
    const placed = [];
    let cursor = Math.ceil((S.wake + 30) / 15) * 15;
    const busy = () => fixed.concat(placed);
    const clashes = (a, b) => busy().some(x => a < x.end + gap && b + gap > x.start);
    P.items.filter(i => i.fixed == null).forEach(i => {
      let t = cursor;
      while (t + i.min <= S.bed - 60 && clashes(t, t + i.min)) t += 15;
      if (t + i.min <= S.bed - 60) { placed.push({ start: t, end: t + i.min, title: i.title, fixed: false }); cursor = t + i.min + gap; }
    });
    return busy().sort((a, b) => a.start - b.start);
  }
  function workClash() {
    if (S.plan.clashDismissed) return null;
    const work = S.plan.items.find(i => i.title === 'Work' && i.fixed != null);
    if (!work) return null;
    return S.tasks.find(x => x.day === 'today' && !x.done && x.t != null && x.t >= work.fixed && x.t < work.fixed + work.min) || null;
  }

  // ---------- shared pieces ----------
  const TABS = [['myday', 'My Day', 'today'], ['plan', 'Plan', 'event'], ['assistant', 'Assistant', 'auto_awesome'], ['history', 'History', 'bar_chart']];
  const tabbar = active => `<nav class="tabbar" aria-label="Main">${TABS.map(([v, l, i]) =>
    `<button class="tab" data-act="go" data-v="${v}" ${active === v ? 'aria-current="page"' : ''}>${icon(i, 26)}${l}</button>`).join('')}</nav>`;
  const steps = n => `<div class="steps" aria-label="Step ${n} of 4">${[1, 2, 3, 4].map(i => `<i class="${i <= n ? 'on' : ''}"></i>`).join('')}</div>`;
  const timeCol = t => t == null ? `<div class="time any">ANY<br>TIME</div>` : `<div class="time">${clock(t)}<small>${ampm(t)}</small></div>`;

  // ---------- onboarding ----------
  function vWelcome() {
    const row = (t, title, sub, st, kind) => `
      <div class="prow ${kind === 'next' ? 'next' : ''}">
        <div class="t" style="${kind === 'done' ? 'color:var(--muted-ink)' : ''}">${clock(t)}<small style="${kind === 'next' ? 'color:var(--ink)' : ''}">${ampm(t)}</small></div>
        <div style="display:flex;justify-content:center">${kind === 'done' ? `<span class="dot done" style="width:20px;height:20px;margin:0">${icon('check', 14)}</span>` : `<span class="dot" style="width:20px;height:20px;margin:0;background:transparent"></span>`}</div>
        <div style="padding-left:8px;min-width:0"><div style="font-size:15px;font-weight:${kind === 'next' ? 700 : 600};${kind === 'done' ? 'color:var(--muted-ink);text-decoration:line-through' : ''}">${title}</div>${sub ? `<div style="font-size:12px">${sub}</div>` : ''}</div>
        <div class="st" style="color:${kind === 'done' ? 'var(--green)' : kind === 'next' ? 'var(--ink)' : 'var(--muted-ink)'}">${st}</div>
      </div>`;
    return `<section class="screen">
      <div class="scroll">
        <div style="padding:24px 28px 0">
          <div class="num" style="font-size:28px;font-weight:800;letter-spacing:-.8px;color:var(--green)">Oya</div>
          <h1 class="display" style="margin-top:28px">Wake up knowing what matters today</h1>
          <p class="lead">Plan your day, get nudged before it's too late, and end the day in control.</p>
        </div>
        <div class="preview" aria-label="A day with Oya, example">
          <p class="lbl">A day with Oya</p>
          <div style="margin-top:14px">
            ${row(540, 'Finish work proposal', '', 'Done', 'done')}
            ${row(780, 'Pay electricity bill', "I'll remind you at 12:30", 'Next up', 'next')}
            ${row(1140, 'Call mum', '', 'Later', 'later')}
          </div>
        </div>
      </div>
      <div style="padding:12px 28px 24px">
        <button class="btn green full" style="height:56px;border-radius:28px;font-size:17px" data-act="go" data-v="setup">Let's go ${icon('arrow_forward', 20)}</button>
        <p style="text-align:center;font-size:14px;color:var(--muted-ink);margin:14px 0 0">Already using Oya? <button class="link" data-act="finishOnboard">Log in</button></p>
      </div>
    </section>`;
  }
  function onboardFooter(step, back, next, label) {
    return `<div style="flex:none">${steps(step)}<div class="footer"><button class="link" style="font-size:15px" data-act="go" data-v="${back}">Back</button><button class="btn green" data-act="go" data-v="${next}">${label || 'Next'}</button></div></div>`;
  }
  const skip = `<div style="display:flex;justify-content:flex-end;padding:12px 16px 0"><button class="chip" data-act="finishOnboard">Skip</button></div>`;
  function bigTimeRow(label, sub, field, val) {
    return `<button class="rowbtn" data-act="pickTime" data-field="${field}" data-title="${esc(label)}" aria-label="${esc(label)}: ${fmt(val)}. Change">
      <span class="grow"><span class="strong" style="display:block">${label}</span><span class="meta">${sub}</span></span>
      <span class="bigtime"><span class="n">${clock(val)}</span><span class="a">${ampm(val)}</span></span></button>`;
  }
  function vSetup() {
    let span = S.bed - S.wake; if (span <= 0) span += 1440;
    const hours = Math.floor(span / 60), half = span % 60 >= 30;
    return `<section class="screen">${skip}
      <div class="scroll pad">
        <h1 class="h1" style="margin-top:8px">Let's set up your day</h1>
        <p class="lead">So I plan around your routine and never remind you while you're sleeping.</p>
        <div class="field" style="margin-top:24px"><label for="name">What should I call you? (optional)</label>
          <input id="name" data-input="name" value="${esc(S.name)}" maxlength="30" autocomplete="given-name" autocapitalize="words"></div>
        <div class="rows" style="margin-top:10px">
          ${bigTimeRow('I usually wake up', 'Morning check-in comes after', 'wake', S.wake)}
          ${bigTimeRow('I go to bed around', 'No reminders after this', 'bed', S.bed)}
        </div>
        <div class="note" style="display:flex;align-items:center;gap:14px;margin:20px 0 24px">
          <span class="num" style="font-size:50px;font-weight:800;letter-spacing:-1.6px;color:var(--green);line-height:1">${hours}${half ? '½' : ''}</span>
          <span><span class="strong" style="display:block">hours to plan in.</span><span class="meta">I'll stay quiet outside those hours.</span></span>
        </div>
      </div>${onboardFooter(1, 'welcome', 'checkins')}</section>`;
  }
  function vCheckins() {
    const name = S.name.trim() ? ', ' + esc(S.name.trim()) : '';
    const row = (key, label, sub, last) => {
      const c = S.checkins[key];
      return `<div class="stop">
        <button class="time" style="text-align:left;color:${c.on ? 'var(--ink)' : 'var(--off)'}" data-act="pickTime" data-field="ck:${key}" data-title="${label}" aria-label="${label} time, ${fmt(c.t)}. Change">${clock(c.t)}<small>${ampm(c.t)}</small></button>
        <div class="rail"><span class="dot small ${c.on ? 'fixed' : 'off'}"></span></div>
        <div class="body" style="padding-bottom:22px"><div class="ti" style="color:${c.on ? 'var(--ink)' : 'var(--off)'}">${label}</div><div class="me">${sub}</div></div>
        <div class="aside" style="align-self:start"><button class="switch" role="switch" aria-checked="${c.on}" aria-label="${label}" data-act="toggleCheckin" data-k="${key}"><span></span></button></div>
      </div>`;
    };
    return `<section class="screen">${skip}
      <div class="scroll pad">
        <h1 class="h1" style="margin-top:8px">When should I check in?</h1>
        <p class="lead">Short nudges to plan, review and sort what's left. Turn on the ones that suit you.</p>
        <div class="route" style="margin-top:24px">
          ${row('morning', 'Morning plan', "Plan what you'll get done")}
          ${row('midday', 'Midday check-in', 'See how the day is going')}
          ${row('evening', 'Evening review', "Move what's left to tomorrow", true)}
        </div>
        <p class="lbl" style="margin-top:12px">How they sound</p>
        <div class="card line" style="margin-top:12px;padding:14px"><div class="meta" style="font-size:12px;font-weight:600">Oya · ${fmt(S.checkins.morning.t)}</div><div style="margin-top:4px;line-height:1.45">Good morning${name}. You have 5 tasks today. Want me to plan them?</div></div>
        <div class="card line" style="margin:10px 0 24px;padding:14px"><div class="meta" style="font-size:12px;font-weight:600">Oya · ${fmt(S.checkins.evening.t)}</div><div style="margin-top:4px;line-height:1.45">Evening${name}. One task is left. Want to move it to tomorrow?</div></div>
      </div>${onboardFooter(2, 'setup', 'reminders')}</section>`;
  }
  function vReminders() {
    const row = (t, kind, text, hi, last) => `<div class="stop">${timeCol(t)}<div class="rail"><span class="dot small ${hi ? 'fixed' : ''}"></span></div>
      <div class="body" style="padding-bottom:16px">${hi
        ? `<div style="background:var(--yellow);border-radius:12px;padding:10px 12px"><div style="font-size:12px;font-weight:800;letter-spacing:1.2px">${kind}</div><div style="font-weight:700">${text}</div></div>`
        : `<div class="lbl" style="font-size:11px">${kind}</div><div class="ti">${text}</div>`}</div><span></span></div>`;
    return `<section class="screen">
      <div class="scroll pad" style="padding-top:24px">
        <p class="lbl">For a 10:00 AM appointment</p>
        <div class="route" style="margin-top:18px">
          ${row(540, 'HEADS-UP', 'Start getting ready')}
          ${row(570, 'TIME TO GO', 'Oya, time to head out', true)}
          ${row(590, 'LAST CALL', 'Starts in 10 minutes')}
          ${row(615, 'CHECK-IN', 'How did it go?', false, true)}
        </div>
        <div style="margin:16px -24px 0">${steps(3)}</div>
        <h1 class="h1" style="margin-top:12px">Reminders that give you time to get ready</h1>
        <p class="lead">Not one alarm at the last minute. A few nudges, timed so you can actually make it.</p>
      </div>
      <div style="padding:12px 24px 18px">
        <button class="btn green full" data-act="allowNotify">Allow reminders</button>
        <div style="text-align:center;margin-top:6px"><button class="link" style="font-size:15px" data-act="finishOnboard">Not now</button></div>
        <p class="meta" style="font-size:12px;text-align:center;margin:6px 0 0">Your phone will ask next. Tap Allow so reminders work offline too. You can change this in Settings.</p>
      </div></section>`;
  }

  // ---------- My Day ----------
  function vMyDay() {
    const f = U.filter;
    const day = S.tasks.filter(x => x.day === f);
    const open = day.filter(x => !x.done).sort((a, b) => (a.t == null) - (b.t == null) || (a.t || 0) - (b.t || 0));
    const done = day.filter(x => x.done);
    const carry = f === 'today' ? S.tasks.filter(x => x.day === 'yesterday' && !x.done) : [];
    const next = f === 'today' ? open.find(x => x.t != null) : null;
    const rest = open.filter(x => x !== next);
    const date = f === 'tomorrow' ? upperDate(addDays(1)) : f === 'week' ? 'THIS WEEK' : upperDate(addDays(0));
    const who = S.name.trim() ? 'Oya, ' + esc(S.name.trim()) + '.' : 'Oya.';
    const head = f === 'today' ? (day.length ? who : who + ' Your day is clear.') : f === 'tomorrow' ? (day.length ? 'Tomorrow, lined up.' : 'Tomorrow is free so far.') : (day.length ? 'The rest of your week.' : 'Nothing else this week yet.');
    let until = '';
    if (next) { const d = next.t - NOW; until = d <= 0 ? 'Now' : d < 60 ? `in ${d} min` : `in ${Math.floor(d / 60)} hr${d % 60 ? ' ' + (d % 60) + ' min' : ''}`; }
    const label = f === 'today' ? (next ? 'Later today' : 'Today') : f === 'tomorrow' ? 'Tomorrow' : 'This week';
    const stopRow = (x, isDone) => `<div class="stop">
        ${timeCol(x.t)}
        <div class="rail"><button class="dot ${x.t == null && !isDone ? 'dash' : ''} ${isDone ? 'done' : ''}" data-act="toggleDone" data-id="${x.id}" aria-label="${isDone ? 'Mark ' + esc(x.title) + ' not done' : 'Mark ' + esc(x.title) + ' done'}">${isDone ? icon('check', 14) : ''}</button></div>
        <button class="body" style="text-align:left" data-act="openTask" data-id="${x.id}">
          <div class="ti ${isDone ? 'done' : ''}">${esc(x.title)}</div>
          <div class="me">${[x.dateLabel && x.day !== 'today' ? esc(x.dateLabel) : '', x.due && x.t != null && !x.badge ? 'Due by ' + fmt(x.t) : '', x.cat].filter(Boolean).join(' · ')}</div>
        </button>
        <div class="aside">${x.badge && !isDone ? `<span class="badge">${esc(x.badge)}</span>` : ''}</div>
      </div>`;

    return `<section class="screen">
      <div class="scroll" style="padding-bottom:110px">
        <div class="topline"><span class="date">${date}</span>
          <div class="chips" role="group" aria-label="Show">${[['today', 'Today'], ['tomorrow', 'Tomorrow'], ['week', 'Week']].map(([k, l]) => `<button class="chip" aria-pressed="${f === k}" data-act="filter" data-f="${k}">${l}</button>`).join('')}</div></div>
        <div class="pad" style="padding-top:18px">
          <h1 class="h1">${head}</h1>
          ${day.length ? `<div class="progress"><div class="segs" aria-hidden="true">${day.map((_, i) => `<i class="${i < done.length ? 'on' : ''}"></i>`).join('')}</div>
            <div style="font-size:14px;font-weight:600">${f === 'today' ? `<span class="num" style="font-weight:800">${done.length}</span> of ${day.length} done` : plural(day.length, 'task')}</div></div>` : ''}
        </div>
        ${next ? `<div class="next" aria-label="Next up">
          <div class="row"><span style="font-size:12px;font-weight:800;letter-spacing:1.4px">NEXT UP</span><span class="tag">${until}</span></div>
          <div class="when"><span class="big">${clock(next.t)}</span><span class="ampm">${ampm(next.t)}</span></div>
          <div class="title">${esc(next.title)}</div>
          <div class="sub">${next.cat}${next.badge ? ' · ' + esc(next.badge.replace(/^Due/, 'due')) : ''}</div>
          <div class="acts"><button class="btn done" data-act="toggleDone" data-id="${next.id}">${icon('check', 18)}Done</button><button class="btn snooze" data-act="openReminder" data-id="${next.id}">Snooze</button></div>
        </div>` : ''}
        ${carry.map(x => `<div class="carry">${icon('history', 20)}<div class="txt"><span class="meta">From yesterday · </span><span class="strong">${esc(x.title)}</span></div><button class="link" data-act="moveToday" data-id="${x.id}">Move to today</button></div>`).join('')}
        ${rest.length ? `<div class="pad" style="padding-top:22px"><p class="lbl">${label}</p><div class="route">${rest.map(x => stopRow(x, false)).join('')}</div></div>` : ''}
        ${!open.length ? `<div class="empty"><h2 class="h3">${day.length ? 'All done. Nice one.' : 'Nothing here yet'}</h2><p class="meta" style="margin:4px 0 0">${day.length ? 'Anything else? Add it below.' : 'Add a task, or ask me to plan your day.'}</p></div>` : ''}
        ${done.length ? `<div class="pad"><button class="link" data-act="toggleShowDone">${U.showDone ? 'Hide done' : 'Show ' + done.length + ' done'}</button>
          ${U.showDone ? `<div class="route" style="margin-top:10px">${done.map(x => stopRow(x, true)).join('')}</div>` : ''}</div>` : ''}
      </div>
      <div class="addbar"><button class="go" data-act="go" data-v="add">${icon('add', 22)}What do you need to do?</button><button class="mic" data-act="mic" aria-label="Speak a task">${icon('mic_none', 22)}</button></div>
      ${tabbar('myday')}
    </section>`;
  }

  // ---------- Quick add ----------
  function quickParsed() {
    const q = U.quick; if (!q.text.trim()) return null;
    const p = parse(q.text);
    if (q.day && q.day !== p.day) { p.day = q.day; p.dateLabel = q.day === 'week' ? shortDate(addDays(3)) : null; }
    if (q.cat) p.cat = q.cat;
    return p;
  }
  function vQuickAdd() {
    const p = quickParsed();
    const many = U.quick.text.length > 25 && parseMany(U.quick.text).length > 1;
    const detail = (lbl, hint, valueHtml, act) => `<button class="rowbtn" ${act ? `data-act="${act}"` : 'disabled style="cursor:default"'}>
        <span style="width:96px;flex:none"><span class="lbl" style="font-size:11px">${lbl}</span>${hint ? `<span class="meta" style="font-size:12px;display:block;margin-top:2px">${hint}</span>` : ''}</span>
        <span class="grow" style="text-align:right">${valueHtml}</span></button>`;
    const when = p ? (p.t != null ? `<span class="bigtime" style="justify-content:flex-end"><span class="n">${clock(p.t)}</span><span class="a">${ampm(p.t)}</span></span><span class="meta">${dayLabel(p)}${p.due ? ' · deadline' : ''}</span>` : `<span class="strong">${dayLabel(p)} · anytime</span>`) : `<span class="strong">Today · anytime</span>`;
    return `<section class="screen">
      <div class="header" style="padding-left:24px"><h1 class="h1s">New task</h1><button class="icb" data-act="go" data-v="myday" aria-label="Close">${icon('close', 20)}</button></div>
      <div class="scroll" style="padding:16px 16px 8px">
        <div class="card edge">
          <p class="lbl">What</p>
          <div style="display:flex;gap:8px;margin-top:12px;align-items:flex-start">
            <textarea class="what" id="quick" data-input="quick" placeholder="e.g. Transfer 20k to Chidi tomorrow before 5pm" aria-label="What do you need to do?">${esc(U.quick.text)}</textarea>
            <button class="icb plain" style="background:var(--fill)" data-act="mic" aria-label="Speak instead">${icon('mic_none', 20)}</button>
          </div>
          ${p ? `<div style="display:flex;gap:8px;align-items:center;margin-top:12px;font-size:14px;color:var(--muted-ink)">${icon('auto_awesome', 16).replace('class="mi', 'style="color:var(--green)" class="mi')}<span>I'll save it as <b style="color:var(--ink)">${esc(p.title)}</b></span></div>` : ''}
          ${many ? `<button class="link" style="color:var(--green);margin-top:8px;text-align:left" data-act="splitToAssistant">That sounds like a few tasks. Split them up ${icon('arrow_forward', 16)}</button>` : ''}
        </div>
        <div class="rows" style="padding:8px 8px 0">
          ${detail('When', 'Tap to change', when, 'cycleDay')}
          ${detail('Category', 'Tap to change', `<span class="strong">${p ? p.cat : U.quick.cat || 'Personal'}</span>`, 'cycleCat')}
          ${detail('Remind me', '', `<span class="meta" style="color:var(--ink)">${p ? reminderLine(p) : 'With your morning plan'}</span>`)}
        </div>
      </div>
      <div class="footer"><button class="link" style="font-size:15px" data-act="clearQuick">Clear</button><button class="btn green" data-act="addQuick" ${p ? '' : 'disabled'}>${icon('add', 20)}Add task</button></div>
    </section>`;
  }

  // ---------- Assistant ----------
  const EXAMPLES = ['Pay rent on Friday, call dad tonight and buy data', 'Go to the bank tomorrow and send the report by 3pm', 'Gym tomorrow at 6am, then buy foodstuff'];
  const CHOICES = [['Morning', 540], ['Lunch break', 750], ['After work', 1080], ['Anytime', null]];
  function vAssistant() {
    const A = U.asst, drafts = A.drafts;
    const pending = drafts.filter(d => d.p.needsTime && d.choice === undefined);
    const reply = !A.msg ? '' : drafts.length === 0 ? "I couldn't find a task in that. Try saying what you need to do and when."
      : `Got it. I found ${plural(drafts.length, 'task')}. ` + (pending.length ? 'One quick question before I save them.' : 'Check them, then save.');
    const draftRow = d => {
      const p = d.p, dt = dateFor(p);
      const t = d.choice !== undefined ? d.choice : p.t;
      const whenTxt = t == null ? dayLabel(p) + ', anytime' : dayLabel(p) + ' · ' + (p.due ? 'by ' : '') + fmt(t);
      return `<div class="draft">
        <div class="day"><small>${dt ? DAYS[dt.getDay()].toUpperCase() : (p.dateLabel || '').slice(0, 3).toUpperCase()}</small><b>${dt ? dt.getDate() : (p.dateLabel || '').split(' ')[1] || ''}</b></div>
        <div style="flex:1;min-width:0"><div class="strong">${esc(p.title)}</div><div class="meta">${whenTxt} · ${p.cat}</div></div>
        ${p.needsTime && d.choice === undefined ? `<span class="badge">Needs a time</span>` : `<button class="icb plain" style="width:32px;height:32px;color:var(--muted-ink)" data-act="removeDraft" data-id="${d.id}" aria-label="Remove ${esc(p.title)}">${icon('close', 18)}</button>`}
      </div>`;
    };
    return `<section class="screen">
      <div class="pad" style="padding-top:16px;flex:none"><h1 class="h1s">Assistant</h1><p class="meta" style="margin:4px 0 0">Tell me everything in one go. I'll turn it into tasks.</p></div>
      <div class="scroll pad" id="chat" style="padding-top:16px;padding-bottom:16px">
        ${!A.msg ? `<div style="padding-top:20px"><div class="avatar" style="width:40px;height:40px;border-radius:20px;font-size:18px">O</div>
            <h2 class="h3" style="margin-top:14px">What's on your mind?</h2>
            <p class="meta" style="margin:4px 0 12px;line-height:1.5">Type everything you need to do. I'll split it into tasks and ask if anything's unclear.</p>
            <p class="lbl" style="margin-top:18px">Try one</p>
            ${EXAMPLES.map(e => `<button class="suggest" data-act="askExample" data-text="${esc(e)}">${esc(e)}</button>`).join('')}</div>`
        : `<div class="bubble">${esc(A.msg)}</div>
           <div class="reply"><span class="avatar">O</span><p style="margin:3px 0 0;line-height:1.5">${reply}</p></div>
           ${drafts.length ? `<div class="card line" style="margin-top:14px;padding:0 16px"><div class="rows" style="margin:0">${drafts.map(draftRow).join('')}</div></div>` : ''}
           ${drafts.filter(d => d.p.needsTime).map(d => `<div class="card ${d.choice === undefined ? 'edge' : 'line'}" style="margin-top:14px;padding:16px">
              <div class="strong">What time should I set for ${esc(d.p.title.charAt(0).toLowerCase() + d.p.title.slice(1))}?</div>
              <div class="meta" style="margin-top:2px">I'll time your reminders around it.</div>
              <div class="chips" style="flex-wrap:wrap;margin-top:12px">${CHOICES.map(([l, v]) => `<button class="chip" aria-pressed="${d.choice !== undefined && d.choice === v && d.choiceLabel === l}" data-act="answer" data-id="${d.id}" data-l="${l}">${l}</button>`).join('')}</div>
            </div>`).join('')}`}
      </div>
      <div class="composer">
        ${drafts.length ? `<button class="btn green full" style="margin-bottom:10px" data-act="saveDrafts" ${pending.length ? 'disabled' : ''}>${pending.length ? 'Answer the question to save' : 'Save ' + plural(drafts.length, 'task')}</button>` : ''}
        <div class="compose"><input id="asst" data-input="asst" value="${esc(A.input)}" placeholder="${A.msg ? 'Add more or change something' : 'Tell me what you need to do'}" aria-label="Message the assistant" enterkeyhint="send">
          <button class="send ${A.input.trim() ? 'on' : ''}" data-act="${A.input.trim() ? 'askSend' : 'mic'}" aria-label="${A.input.trim() ? 'Send' : 'Speak'}">${icon(A.input.trim() ? 'send' : 'mic_none', 20)}</button></div>
      </div>
      ${tabbar('assistant')}
    </section>`;
  }

  // ---------- Plan ----------
  function vPlan() { return U.planStage === 'suggested' ? vPlanSuggested() : vPlanReview(); }
  function vPlanReview() {
    const P = S.plan;
    return `<section class="screen">
      <div class="header"><button class="icb" data-act="go" data-v="myday" aria-label="Back to My Day">${icon('arrow_back', 20)}</button><button class="icb" data-act="planSettings" aria-label="Plan settings">${icon('tune', 20)}</button></div>
      <div class="scroll pad" style="padding-top:14px">
        <div class="date">${upperDate(addDays(0))} · ${plural(P.items.length, 'TASK').toUpperCase()}</div>
        <h1 class="display" style="margin-top:6px">Plan my day</h1>
        <p class="lbl" style="margin-top:22px">Here's what I heard</p>
        <div style="display:flex;gap:14px;margin-top:10px"><span style="width:3px;border-radius:2px;background:var(--green);flex:none"></span><p class="num" style="margin:0;font-size:20px;font-weight:700;line-height:1.3;letter-spacing:-.3px">“${esc(P.quote)}”</p></div>
        <p class="lbl" style="margin-top:26px">Check the details</p>
        <p class="meta" style="margin:4px 0 0">Tap a time to change how long it takes.</p>
        <div class="rows" style="margin-top:6px">
          ${P.items.map(i => `<div class="rowbtn" style="padding:14px 0">
            <span class="dot small ${i.fixed != null ? 'fixed' : ''}" style="margin:0"></span>
            <span class="grow"><span class="strong" style="display:block">${esc(i.title)}</span><span class="meta">${i.fixed != null ? fmt(i.fixed) + ' – ' + fmt(i.fixed + i.min) + (i.note ? ' · ' + i.note : '') : 'Flexible'}</span></span>
            ${i.fixed != null ? `<span class="meta" style="display:flex;align-items:center;gap:4px">${icon('lock', 16)}Fixed</span>`
              : `<button class="link num" style="font-size:16px" data-act="cycleDur" data-id="${i.id}" aria-label="${esc(i.title)} takes ${dur(i.min)}. Change">${dur(i.min)}</button><button class="icb plain" style="width:32px;height:32px;color:var(--muted-ink)" data-act="removePlan" data-id="${i.id}" aria-label="Remove ${esc(i.title)}">${icon('close', 18)}</button>`}
          </div>`).join('')}
          <div class="rowbtn" style="padding:16px 0">
            <span class="grow"><span class="strong" style="display:block">Breathing room</span><span class="meta">Time between tasks</span></span>
            <button class="icb" data-act="breath" data-d="-5" aria-label="Less">${icon('remove', 18)}</button>
            <span class="num" style="width:70px;text-align:center;font-weight:700">${P.breathing} min</span>
            <button class="icb" data-act="breath" data-d="5" aria-label="More">${icon('add', 18)}</button>
          </div>
        </div>
        <div style="height:16px"></div>
      </div>
      <div class="footer"><div><div class="meta" style="font-size:12px">Step 1 of 2</div><button class="link" style="font-size:15px" data-act="addPlanItem">Add something</button></div>
        <button class="btn green" data-act="suggest" ${P.items.length ? '' : 'disabled'}>Suggest a plan</button></div>
      ${tabbar('plan')}
    </section>`;
  }
  function vPlanSuggested() {
    const slots = suggestPlan(), clash = workClash();
    const flexWanted = S.plan.items.filter(i => i.fixed == null).length, flexPlaced = slots.filter(s => !s.fixed).length;
    return `<section class="screen">
      <div class="header"><button class="icb" data-act="planStage" data-s="review" aria-label="Back">${icon('arrow_back', 20)}</button><button class="link" data-act="startOver">Start over</button></div>
      <div class="scroll pad" style="padding-top:14px">
        <h1 class="h1s">Here's how I'd arrange your day</h1>
        <p class="meta" style="margin:8px 0 0;line-height:1.5">${S.plan.breathing} minutes between tasks. Your fixed times haven't moved.${flexPlaced < flexWanted ? ` I couldn't fit ${flexWanted - flexPlaced} today.` : ''}</p>
        <div class="route" style="margin-top:18px">
          ${slots.map(s => `<div class="stop">${timeCol(s.start)}<div class="rail"><span class="dot small ${s.fixed ? 'fixed' : ''}"></span></div>
            <div class="body" style="padding-bottom:16px"><div class="ti">${esc(s.title)}</div>
              <div class="me">${s.fixed ? icon('lock', 14) + 'Fixed · until ' + fmt(s.end) : dur(s.end - s.start)}</div>
              ${clash && s.fixed && s.title === 'Work' ? `<div class="clash-card"><p class="lbl clash" style="font-size:11px">Clash</p>
                <p style="margin:4px 0 0;font-size:14px;line-height:1.45"><b>${esc(clash.title)}</b> at ${fmt(clash.t)} is during work. Move it to your lunch break?</p>
                <div style="display:flex;gap:8px;margin-top:10px;flex-wrap:wrap"><button class="btn ghost sm" data-act="keepClash">Keep at ${fmt(clash.t)}</button><button class="btn ink sm" data-act="moveClash" data-id="${clash.id}">Move to 12:30 PM</button></div></div>` : ''}
            </div><span></span></div>`).join('')}
        </div>
      </div>
      <div class="footer"><button class="link" style="font-size:15px" data-act="planStage" data-s="review">Edit plan</button><button class="btn green" data-act="usePlan">Use this plan</button></div>
      ${tabbar('plan')}
    </section>`;
  }

  // ---------- History ----------
  function vHistory() {
    const today = S.tasks.filter(x => x.day === 'today'), done = today.filter(x => x.done);
    const moved = S.history.filter(h => h.kind === 'moved'), skipped = S.history.filter(h => h.kind === 'skipped');
    return `<section class="screen">
      <div class="scroll pad" style="padding-top:22px;padding-bottom:20px">
        <p class="lbl">History</p>
        <div style="display:flex;align-items:flex-end;gap:10px;margin-top:12px"><span class="num" style="font-size:66px;font-weight:800;letter-spacing:-2px;line-height:.9">${done.length}</span><span class="h3" style="padding-bottom:6px">of ${today.length} done today</span></div>
        ${today.length ? `<div class="segs" style="margin-top:14px">${today.map((_, i) => `<i class="${i < done.length ? 'on' : ''}"></i>`).join('')}</div>` : ''}
        <div class="stats"><div><div class="num" style="font-size:28px;font-weight:800">${moved.length}</div><div class="meta">Moved</div></div><div><div class="num" style="font-size:28px;font-weight:800">${skipped.length}</div><div class="meta">Skipped</div></div></div>
        <p class="lbl" style="margin-top:30px">Done today</p>
        <div class="rows">${done.length ? done.map(x => `<div class="rowbtn" style="padding:13px 0"><span class="dot done" style="margin:0;width:22px;height:22px">${icon('check', 14)}</span><span class="grow"><span class="strong" style="display:block">${esc(x.title)}</span><span class="meta">${x.t != null ? fmt(x.t) + ' · ' : ''}${x.cat}</span></span><button class="link" data-act="toggleDone" data-id="${x.id}">Undo</button></div>`).join('') : '<p class="meta" style="padding:12px 0">Nothing done yet today.</p>'}</div>
        ${S.history.length ? `<p class="lbl" style="margin-top:30px">Moved or skipped</p><div class="rows">${S.history.slice().reverse().map(h => `<div style="padding:13px 0"><div class="strong">${esc(h.title)}</div><div class="meta">${esc(h.detail)}</div></div>`).join('')}</div>` : ''}
        <p class="lbl" style="margin-top:30px">Settings</p>
        <div class="rows">
          <button class="rowbtn" data-act="replayOnboarding"><span class="grow strong">Run the setup again</span>${icon('chevron_right', 22)}</button>
          <button class="rowbtn" data-act="resetDemo"><span class="grow strong" style="color:var(--clash)">Reset the demo</span>${icon('restart_alt', 22)}</button>
        </div>
      </div>
      ${tabbar('history')}
    </section>`;
  }

  // ---------- Reminder (lock screen) and follow-up ----------
  const headline = x => (x.cat === 'Errands' || x.cat === 'Health' || /\b(go|visit|bank|meet)\b/i.test(x.title)) ? 'Oya, time to head out' : 'Oya, time to start';
  function vReminder() {
    const x = task(U.reminderId); if (!x) { U.view = 'myday'; return vMyDay(); }
    const lockAt = x.t != null ? x.t - 30 : NOW;
    const body = x.t != null ? `${esc(x.title)} at ${fmt(x.t)}. You've got 30 minutes.` : `${esc(x.title)} is still on your list today.`;
    return `<section class="screen lock">
      <div style="display:flex;justify-content:flex-end;padding:12px 16px 0"><button class="icb" style="border-color:rgba(255,255,255,.25);color:#fff" data-act="go" data-v="myday" aria-label="Close preview">${icon('close', 20)}</button></div>
      <div class="scroll">
        <p style="text-align:center;font-size:13px;color:rgba(255,255,255,.6);margin:0">Reminder preview · this is how it looks on your lock screen</p>
        <div class="clock">${clock(lockAt)}</div>
        <p style="text-align:center;color:rgba(255,255,255,.8);margin:6px 0 34px">${FULLDAYS[new Date().getDay()]}, ${new Date().getDate()} ${MONTHS[new Date().getMonth()]}</p>
        <div class="notif">
          <div class="nhead"><span class="nlogo">O</span><b>Oya</b><span style="color:var(--muted-ink)">· now</span></div>
          ${x.t != null ? `<span class="ychip">${fmt(x.t)}</span>` : ''}
          <div class="h3" style="margin-top:8px;font-family:var(--display);font-weight:800;font-size:21px">${headline(x)}</div>
          <div style="font-size:14px;margin-top:2px">${body}</div>
          <div style="display:flex;gap:8px;margin-top:14px">
            <button class="btn ink sm" style="flex:1" data-act="remDone">Done</button>
            <button class="btn ghost sm" style="flex:1" data-act="sheet" data-s="snooze">Snooze</button>
            <button class="btn ghost sm" style="flex:1.3" data-act="openFollow">Reschedule</button>
          </div>
        </div>
        ${x.t != null ? `<div class="notif old"><div class="nhead"><span class="nlogo">O</span><b>Oya</b><span style="color:var(--muted-ink)">· ${fmt(x.t - 60)}</span></div><div style="font-size:14px;margin-top:4px">Heads-up: ${esc(x.title)} at ${fmt(x.t)}. Start getting ready.</div></div>` : ''}
        <div class="notif old"><div class="nhead"><span class="nlogo">O</span><b>Oya</b><span style="color:var(--muted-ink)">· ${fmt(S.checkins.morning.t)}</span></div><div style="font-size:14px;margin-top:4px">Good morning. Your plan for today is ready.</div></div>
      </div>
    </section>`;
  }
  function freeSlotTomorrow(base) {
    const busy = S.tasks.filter(t => t.day === 'tomorrow' && t.t != null).map(t => t.t);
    let t = base; while (busy.some(b => Math.abs(b - t) < 60) && t < S.bed - 60) t += 30;
    return t;
  }
  function vFollow() {
    const x = task(U.reminderId); if (!x) { U.view = 'myday'; return vMyDay(); }
    const F = U.follow, base = x.t != null ? x.t : 600;
    const clashT = S.tasks.find(t => t.day === 'tomorrow' && t.t != null && Math.abs(t.t - base) < 60);
    const free = freeSlotTomorrow(base);
    const opt = (key, title, sub, right, warn) => `<button class="opt" role="radio" aria-checked="${F.choice === key}" data-act="followChoice" data-c="${key}">
      <span class="radio"></span><span style="flex:1;min-width:0"><span class="strong" style="display:block">${title}</span>${sub ? `<span class="meta" style="${warn ? 'color:var(--clash)' : F.choice === key ? 'color:var(--ink)' : ''}">${sub}</span>` : ''}</span>
      ${right ? `<span class="num" style="font-weight:700;font-size:18px">${right}</span>` : ''}</button>`;
    const target = F.choice === 'same' ? base : F.choice === 'free' ? free : F.choice === 'pick' ? F.picked : null;
    const label = F.outcome === 'done' ? 'Mark as done' : F.choice === 'skip' ? 'Skip it' : target == null ? 'Pick a time' : `Move to ${fmt(target)} tomorrow`;
    return `<section class="screen">
      <div class="header" style="justify-content:flex-start;gap:12px"><button class="icb" data-act="go" data-v="myday" aria-label="Back">${icon('arrow_back', 20)}</button><span class="h3">Assistant</span></div>
      <div class="scroll pad" style="padding-top:8px">
        <p class="meta" style="text-align:center;margin:8px 0">Today · ${fmt(base + 15)}</p>
        <div class="card line">
          <div style="display:flex;gap:10px;align-items:center"><span class="avatar">O</span><span class="h3">How did it go?</span></div>
          <p class="meta" style="margin:6px 0 14px">${esc(x.title)} · ${x.t != null ? fmt(x.t) : 'today'}</p>
          <div class="seg2"><button aria-pressed="${F.outcome === 'done'}" data-act="followOutcome" data-o="done">Done</button><button aria-pressed="${F.outcome === 'missed'}" data-act="followOutcome" data-o="missed">It didn't happen</button></div>
        </div>
        ${F.outcome === 'missed' ? `<h2 class="h2" style="margin-top:26px">No wahala. Want me to move it?</h2>
          <div role="radiogroup" aria-label="Move it" style="margin:10px -12px 20px">
            ${opt('same', 'Tomorrow, same time', clashT ? 'Clashes with ' + esc(clashT.title) : '', fmt(base), !!clashT)}
            ${free !== base ? opt('free', 'Tomorrow, first free slot', "Suggested · you're free then", fmt(free)) : ''}
            ${opt('pick', 'Pick a time tomorrow', F.picked != null ? '' : 'Choose any time', F.picked != null ? fmt(F.picked) : '')}
            ${opt('skip', 'Skip it', 'It stays in your History', '')}
          </div>` : '<div style="height:20px"></div>'}
      </div>
      <div class="footer" style="justify-content:stretch"><button class="btn green full" data-act="followConfirm">${label}</button></div>
    </section>`;
  }

  // ---------- sheets ----------
  function vSheet() {
    const s = U.sheet; if (!s) return '';
    let inner = '';
    if (s.type === 'time') {
      inner = `<h2 class="h2">${esc(s.title)}</h2>
        <input class="time" type="time" id="timeInput" value="${toHHMM(s.value)}" style="margin-top:18px" aria-label="${esc(s.title)}">
        <div style="display:flex;gap:10px;margin-top:18px"><button class="btn ghost" style="flex:1" data-act="closeSheet">Cancel</button><button class="btn green" style="flex:1" data-act="setTime">Set</button></div>`;
    } else if (s.type === 'snooze') {
      const x = task(U.reminderId), lockAt = x && x.t != null ? x.t - 30 : NOW;
      const row = (label, right, act, extra, danger) => `<button class="rowbtn" data-act="${act}" ${extra || ''}><span class="grow strong" ${danger ? 'style="color:var(--clash)"' : ''}>${label}</span>${right ? `<span class="num" style="font-size:21px;font-weight:800">${right}</span>` : icon('chevron_right', 22)}</button>`;
      inner = `<h2 class="h2">Not ready yet? No wahala</h2><p class="meta" style="margin:4px 0 18px">${x ? esc(x.title) + (x.t != null ? ' · ' + fmt(x.t) : '') : ''}</p>
        <p class="lbl">Remind me again</p>
        <div class="rows">${row('In 5 minutes', fmt(lockAt + 5), 'snoozeBy', 'data-m="5"')}${row('In 10 minutes', fmt(lockAt + 10), 'snoozeBy', 'data-m="10"')}${row('Pick a time', '', 'snoozePick')}</div>
        <p class="lbl" style="margin-top:20px">Can't make it?</p>
        <div class="rows">${row('Move to another day', '', 'openFollow')}${row('Skip it', '', 'skipTask', '', true)}</div>
        <div class="note" style="display:flex;gap:8px;align-items:center;margin-top:16px;padding:12px">${icon('lock', 16)}<span class="meta">${x && x.t != null ? `Snoozing only moves the reminder. Your task stays at ${fmt(x.t)}.` : "Snoozing only moves the reminder. Your task stays on today's list."}</span></div>
        <button class="btn ghost full" style="margin-top:16px" data-act="closeSheet">Cancel</button>`;
    } else if (s.type === 'task') {
      const x = task(s.id); if (!x) return '';
      const row = (ic, label, act, danger) => `<button class="rowbtn" data-act="${act}" data-id="${x.id}">${icon(ic, 22)}<span class="grow strong" ${danger ? 'style="color:var(--clash)"' : ''}>${label}</span></button>`;
      inner = `<p class="lbl">${x.cat}</p><h2 class="h2" style="margin-top:8px">${esc(x.title)}</h2>
        <p class="meta" style="margin:6px 0 10px">${x.day === 'today' ? 'Today' : x.day === 'tomorrow' ? 'Tomorrow' : x.day === 'yesterday' ? 'Yesterday' : esc(x.dateLabel || 'This week')} · ${x.t != null ? (x.due ? 'by ' : '') + fmt(x.t) : 'anytime'}</p>
        <div class="rows">
          ${row(x.done ? 'undo' : 'check_circle', x.done ? 'Mark as not done' : 'Mark as done', 'toggleDone')}
          ${row('schedule', x.t != null ? 'Change the time' : 'Give it a time', 'taskTime')}
          ${row('notifications_active', 'Preview its reminder', 'openReminder')}
          ${x.day !== 'tomorrow' ? row('event_repeat', 'Move to tomorrow', 'taskTomorrow') : row('today', 'Move to today', 'moveToday')}
          ${row('delete_outline', 'Delete', 'deleteTask', true)}
        </div>`;
    } else if (s.type === 'addPlan') {
      inner = `<h2 class="h2">Add something</h2>
        <div class="field" style="margin-top:16px"><label for="planNew">What else?</label><input id="planNew" placeholder="e.g. Read for 30 minutes" data-input="none"></div>
        <div style="display:flex;gap:10px;margin-top:18px"><button class="btn ghost" style="flex:1" data-act="closeSheet">Cancel</button><button class="btn green" style="flex:1" data-act="confirmPlanItem">Add</button></div>`;
    }
    return `<div class="backdrop" data-act="backdrop"><div class="sheet" role="dialog" aria-modal="true"><div class="handle"></div>${inner}</div></div>`;
  }

  // ---------- render ----------
  const VIEWS = { welcome: vWelcome, setup: vSetup, checkins: vCheckins, reminders: vReminders, myday: vMyDay, add: vQuickAdd, assistant: vAssistant, plan: vPlan, history: vHistory, reminder: vReminder, follow: vFollow };
  const JUMP = [['welcome', 'Welcome', 'waving_hand'], ['myday', 'My Day', 'today'], ['add', 'Quick add', 'add_circle_outline'], ['assistant', 'Assistant', 'auto_awesome'], ['plan', 'Plan my day', 'event'], ['reminder', 'A reminder', 'notifications_active'], ['history', 'History', 'bar_chart']];
  function render() {
    const focus = document.activeElement, fid = focus && focus.id, sel = fid && focus.selectionStart != null ? [focus.selectionStart, focus.selectionEnd] : null;
    const scrollEl = $app.querySelector('.scroll'), scrollTop = scrollEl ? scrollEl.scrollTop : 0, prevView = render.last;
    $app.innerHTML = (VIEWS[U.view] || vMyDay)() + vSheet();
    render.last = U.view + (U.view === 'plan' ? U.planStage : '');
    const sc = $app.querySelector('.scroll'); if (sc && prevView === render.last) sc.scrollTop = scrollTop;
    if (U.scrollChat) { const c = document.getElementById('chat'); if (c) c.scrollTop = c.scrollHeight; U.scrollChat = false; }
    if (fid) { const el = document.getElementById(fid); if (el) { el.focus(); if (sel) try { el.setSelectionRange(sel[0], sel[1]); } catch (e) { /* not a text field */ } } }
    $status.classList.toggle('light', U.view === 'reminder');
    const cur = U.view === 'follow' ? 'reminder' : ['setup', 'checkins', 'reminders'].includes(U.view) ? 'welcome' : U.view;
    document.getElementById('jump').innerHTML = JUMP.map(([v, l, i]) => `<button data-act="jump" data-v="${v}" aria-current="${cur === v}">${icon(i, 20)}${l}</button>`).join('');
  }

  // ---------- actions ----------
  function go(v) { U.view = v; U.sheet = null; if (v === 'add') setTimeout(() => { const q = document.getElementById('quick'); if (q) q.focus(); }, 30); }
  const A = {
    go: d => update(() => go(d.v)),
    jump: d => update(() => {
      if (d.v === 'welcome') { go('welcome'); return; }
      S.onboarded = true;
      if (d.v === 'reminder') { const x = S.tasks.find(t => t.day === 'today' && !t.done && t.t != null) || S.tasks[0]; U.reminderId = x.id; }
      if (d.v === 'plan') U.planStage = 'review';
      go(d.v);
    }),
    finishOnboard: () => update(() => { S.onboarded = true; go('myday'); }),
    allowNotify: () => {
      const done = granted => update(() => { S.notify = granted; S.onboarded = true; go('myday'); toast(granted ? "Reminders are on." : "No problem. You can turn reminders on later."); });
      if ('Notification' in window && Notification.permission === 'default') Notification.requestPermission().then(p => done(p === 'granted')).catch(() => done(false));
      else done('Notification' in window && Notification.permission === 'granted');
    },
    toggleCheckin: d => update(() => { const c = S.checkins[d.k]; c.on = !c.on; }),
    pickTime: d => update(() => {
      const f = d.field, val = f === 'wake' ? S.wake : f === 'bed' ? S.bed : f.startsWith('ck:') ? S.checkins[f.slice(3)].t : NOW;
      U.sheet = { type: 'time', field: f, title: d.title, value: val };
    }),
    setTime: () => {
      const inp = document.getElementById('timeInput'); if (!inp || !inp.value) return;
      const m = fromHHMM(inp.value), f = U.sheet.field;
      update(() => {
        U.sheet = null;
        if (f === 'wake') S.wake = m; else if (f === 'bed') S.bed = m;
        else if (f.startsWith('ck:')) S.checkins[f.slice(3)].t = m;
        else if (f === 'snooze') { toast(`Okay. I'll remind you again at ${fmt(m)}.`); go('myday'); }
        else if (f === 'followPick') { U.follow.picked = m; U.follow.choice = 'pick'; }
        else if (f.startsWith('task:')) { const x = task(f.slice(5)); if (x) { x.t = m; if (x.badge) x.badge = 'Due ' + fmt(m); toast(`${x.title} · ${fmt(m)}`); } }
      });
    },
    closeSheet: () => update(() => { U.sheet = null; }),
    backdrop: (d, el, e) => { if (e.target === el) update(() => { U.sheet = null; }); },
    filter: d => update(() => { U.filter = d.f; U.showDone = false; }),
    toggleShowDone: () => update(() => { U.showDone = !U.showDone; }),
    toggleDone: d => update(() => { const x = task(d.id); if (!x) return; x.done = !x.done; U.sheet = null; toast(x.done ? `${x.title} · done. Nice one.` : `${x.title} is back on your list`); }),
    moveToday: d => update(() => { const x = task(d.id); if (!x) return; x.day = 'today'; x.dateLabel = undefined; U.sheet = null; S.history.push({ title: x.title, detail: 'Moved to today', kind: 'moved' }); toast('Moved to today'); }),
    taskTomorrow: d => update(() => { const x = task(d.id); if (!x) return; x.day = 'tomorrow'; x.dateLabel = undefined; U.sheet = null; S.history.push({ title: x.title, detail: 'Moved to tomorrow' + (x.t != null ? ', ' + fmt(x.t) : ''), kind: 'moved' }); toast('Moved to tomorrow'); }),
    deleteTask: d => update(() => { const x = task(d.id); S.tasks = S.tasks.filter(t => t !== x); U.sheet = null; toast('Deleted'); }),
    taskTime: d => update(() => { const x = task(d.id); U.sheet = { type: 'time', field: 'task:' + x.id, title: x.title, value: x.t != null ? x.t : 600 }; }),
    openTask: d => update(() => { U.sheet = { type: 'task', id: Number(d.id) }; }),
    openReminder: d => update(() => { U.reminderId = Number(d.id); go('reminder'); }),
    mic: () => toast('Voice input comes with the app'),

    clearQuick: () => update(() => { U.quick = { text: '', day: null, cat: null }; setTimeout(() => document.getElementById('quick') && document.getElementById('quick').focus(), 0); }),
    cycleDay: () => update(() => { const p = quickParsed(); const cur = U.quick.day || (p ? p.day : 'today'); U.quick.day = cur === 'today' ? 'tomorrow' : cur === 'tomorrow' ? 'week' : 'today'; }),
    cycleCat: () => update(() => { const p = quickParsed(); const cur = U.quick.cat || (p ? p.cat : 'Personal'); U.quick.cat = CATS[(CATS.indexOf(cur) + 1) % CATS.length]; }),
    addQuick: () => { const p = quickParsed(); if (!p) return; update(() => { addParsed(p); U.filter = p.day === 'week' ? 'week' : p.day; U.quick = { text: '', day: null, cat: null }; go('myday'); toast(`Added · ${p.title}`); }); },
    splitToAssistant: () => update(() => { askAssistant(U.quick.text); U.quick = { text: '', day: null, cat: null }; go('assistant'); }),

    askExample: d => update(() => askAssistant(d.text)),
    askSend: () => { const t = U.asst.input.trim(); if (t) update(() => { askAssistant(t); U.asst.input = ''; }); },
    removeDraft: d => update(() => { U.asst.drafts = U.asst.drafts.filter(x => x.id !== Number(d.id)); }),
    answer: d => update(() => { const dr = U.asst.drafts.find(x => x.id === Number(d.id)); const c = CHOICES.find(c => c[0] === d.l); dr.choice = c[1]; dr.choiceLabel = c[0]; }),
    saveDrafts: () => update(() => { const n = U.asst.drafts.length; U.asst.drafts.forEach(d => addParsed(d.p, d.choice !== undefined ? d.choice : d.p.t)); U.asst = { msg: null, drafts: [], input: '' }; U.filter = 'today'; go('myday'); toast(`Saved ${plural(n, 'task')}`); }),

    planSettings: () => toast('Plan settings are coming soon'),
    cycleDur: d => update(() => { const i = S.plan.items.find(x => x.id === Number(d.id)); const opts = [15, 30, 45, 60, 90, 120]; i.min = opts[(opts.indexOf(i.min) + 1) % opts.length] || 30; }),
    removePlan: d => update(() => { S.plan.items = S.plan.items.filter(x => x.id !== Number(d.id)); }),
    breath: d => update(() => { S.plan.breathing = Math.max(0, Math.min(60, S.plan.breathing + Number(d.d))); }),
    addPlanItem: () => { update(() => { U.sheet = { type: 'addPlan' }; }); setTimeout(() => { const i = document.getElementById('planNew'); if (i) i.focus(); }, 30); },
    confirmPlanItem: () => { const i = document.getElementById('planNew'); const v = i && i.value.trim(); if (!v) { i && i.focus(); return; } update(() => { S.plan.items.push({ id: Date.now(), title: v.charAt(0).toUpperCase() + v.slice(1), min: 30 }); U.sheet = null; }); },
    suggest: () => update(() => { U.planStage = 'suggested'; }),
    planStage: d => update(() => { U.planStage = d.s; }),
    startOver: () => update(() => { S.plan = seed().plan; U.planStage = 'review'; toast('Plan reset'); }),
    keepClash: () => update(() => { S.plan.clashDismissed = true; }),
    moveClash: d => update(() => { const x = task(d.id); if (x) { x.t = 750; S.history.push({ title: x.title, detail: 'Moved to 12:30 PM, lunch break', kind: 'moved' }); } S.plan.clashDismissed = true; toast('Moved to 12:30 PM'); }),
    usePlan: () => update(() => {
      let added = 0;
      suggestPlan().filter(s => !s.fixed).forEach(s => {
        if (!S.tasks.some(t => t.day === 'today' && t.title.toLowerCase() === s.title.toLowerCase())) { S.tasks.push({ id: newId(), title: s.title, cat: catFor(s.title), day: 'today', t: s.start, due: false, done: false }); added++; }
      });
      U.planStage = 'review'; U.filter = 'today'; go('myday'); toast(added ? `Your day is planned. ${plural(added, 'task')} added.` : 'Your day is planned.');
    }),

    sheet: d => update(() => { U.sheet = { type: d.s }; }),
    remDone: () => update(() => { const x = task(U.reminderId); if (x) x.done = true; go('myday'); toast('Nice one. Marked as done.'); }),
    snoozeBy: d => { const x = task(U.reminderId); const lockAt = x && x.t != null ? x.t - 30 : NOW; update(() => { go('myday'); toast(`Okay. I'll remind you again at ${fmt(lockAt + Number(d.m))}.`); }); },
    snoozePick: () => update(() => { const x = task(U.reminderId); U.sheet = { type: 'time', field: 'snooze', title: 'Remind me again at', value: (x && x.t != null ? x.t - 15 : NOW + 15) }; }),
    skipTask: () => update(() => { const x = task(U.reminderId); if (x) { S.history.push({ title: x.title, detail: 'Skipped', kind: 'skipped' }); S.tasks = S.tasks.filter(t => t !== x); } go('myday'); toast('Skipped. No wahala.'); }),
    openFollow: () => update(() => {
      const x = task(U.reminderId); const base = x && x.t != null ? x.t : 600;
      U.follow = { outcome: 'missed', choice: freeSlotTomorrow(base) !== base ? 'free' : 'same', picked: null }; go('follow');
    }),
    followOutcome: d => update(() => { U.follow.outcome = d.o; }),
    followChoice: d => update(() => { U.follow.choice = d.c; if (d.c === 'pick') { const x = task(U.reminderId); U.sheet = { type: 'time', field: 'followPick', title: 'Tomorrow at', value: U.follow.picked != null ? U.follow.picked : (x && x.t != null ? x.t : 600) }; } }),
    followConfirm: () => {
      const x = task(U.reminderId), F = U.follow; if (!x) return;
      const base = x.t != null ? x.t : 600;
      const target = F.choice === 'same' ? base : F.choice === 'free' ? freeSlotTomorrow(base) : F.choice === 'pick' ? F.picked : null;
      if (F.outcome === 'done') return update(() => { x.done = true; go('myday'); toast('Nice one. Marked as done.'); });
      if (F.choice === 'skip') return update(() => { S.history.push({ title: x.title, detail: 'Skipped', kind: 'skipped' }); S.tasks = S.tasks.filter(t => t !== x); go('myday'); toast('Skipped. It stays in your History.'); });
      if (target == null) return A.followChoice({ c: 'pick' });
      update(() => { x.day = 'tomorrow'; x.t = target; x.dateLabel = undefined; S.history.push({ title: x.title, detail: 'Moved to tomorrow, ' + fmt(target), kind: 'moved' }); go('myday'); toast(`Moved to ${fmt(target)} tomorrow`); });
    },

    replayOnboarding: () => update(() => { go('welcome'); }),
    resetDemo: () => { if (!confirm('Reset the demo? Your changes on this device will be cleared.')) return; S = seed(); U.view = 'welcome'; U.filter = 'today'; U.sheet = null; U.asst = { msg: null, drafts: [], input: '' }; U.planStage = 'review'; save(); render(); toast('Demo reset'); },
  };
  function askAssistant(text) {
    const parsed = parseMany(text);
    U.asst.msg = text;
    U.asst.drafts = parsed.map((p, i) => ({ id: Date.now() + i, p }));
    U.scrollChat = true;
  }

  document.addEventListener('click', e => {
    const el = e.target.closest('[data-act]'); if (!el || el.disabled) return;
    const fn = A[el.dataset.act]; if (!fn) return;
    if (el.dataset.act !== 'backdrop') e.stopPropagation();
    fn(el.dataset, el, e);
  });
  document.addEventListener('input', e => {
    const k = e.target.dataset && e.target.dataset.input; if (!k || k === 'none') return;
    if (k === 'name') { S.name = e.target.value; save(); return; }
    if (k === 'quick') { U.quick.text = e.target.value; U.quick.day = null; U.quick.cat = null; render(); return; }
    if (k === 'asst') {
      const had = !!U.asst.input.trim(); U.asst.input = e.target.value;
      if (had !== !!U.asst.input.trim()) render();
    }
  });
  document.addEventListener('keydown', e => {
    if (e.key === 'Enter' && e.target.id === 'asst') { e.preventDefault(); A.askSend(); }
    if (e.key === 'Enter' && e.target.id === 'planNew') { e.preventDefault(); A.confirmPlanItem(); }
    if (e.key === 'Enter' && e.target.id === 'quick' && !e.shiftKey) { e.preventDefault(); A.addQuick(); }
    if (e.key === 'Escape' && U.sheet) update(() => { U.sheet = null; });
  });

  // Show icons only once the icon font is ready (never the raw icon names).
  const ready = () => document.body.classList.remove('icons-loading');
  if (document.fonts && document.fonts.load) { document.fonts.load('24px "Material Icons Outlined"', 'today').then(ready, ready); setTimeout(ready, 3000); } else ready();

  // On a computer, shrink the phone to fit short windows. On a phone, the app fills the screen.
  const $phone = document.getElementById('phone');
  function fit() {
    if (window.innerWidth <= 760) { $phone.style.zoom = ''; return; }
    $phone.style.zoom = String(Math.min(1, (window.innerHeight - 48) / 866));
  }
  window.addEventListener('resize', fit);
  fit();

  render();
})();
