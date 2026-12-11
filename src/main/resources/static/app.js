(() => {
  'use strict';
  const $ = (q, root = document) => root.querySelector(q);
  const jobInput = $('#job-description');
  const resumeInput = $('#resume-text');
  const reportSection = $('#report');
  const state = { jobTitle: '', jobDescription: '', resumeText: '', report: null, selfAssessment: {} };
  let latestRequest = 0;
  const esc = value => String(value ?? '').replace(/[&<>"']/g, ch => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[ch]));
  const icon = name => ({ check: '<svg viewBox="0 0 24 24"><path d="m5 12 4 4L19 6"/></svg>', book: '<svg viewBox="0 0 24 24"><path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H20v17H6.5A2.5 2.5 0 0 1 4 17.5zM4 16a2 2 0 0 1 2-2h14M8 7h8"/></svg>', clock: '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>' })[name] || '';
  let toastTimer;
  const toast = message => { const el = $('#toast'); el.textContent = message; el.classList.add('show'); clearTimeout(toastTimer); toastTimer = setTimeout(() => el.classList.remove('show'), 2600); };
  const showError = message => { const error = $('#error-banner'); error.textContent = message; error.hidden = false; error.scrollIntoView({ behavior: 'smooth', block: 'center' }); };
  const clearError = () => { $('#error-banner').hidden = true; };
  const setBusy = busy => { const button = $('#analyze-button'); button.disabled = busy; button.classList.toggle('busy', busy); $('.button-text', button).textContent = busy ? 'Mapping the role…' : 'Build my role map'; };
  const postAnalysis = async assessment => {
    const response = await fetch('/api/analyze', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ jobTitle: state.jobTitle, jobDescription: state.jobDescription, resumeText: state.resumeText, selfAssessment: assessment || state.selfAssessment })
    });
    let data;
    try { data = await response.json(); } catch { throw new Error('The analysis service returned an unreadable response. Please try again.'); }
    if (!response.ok) throw new Error(data.error || 'We couldn’t analyze this role. Please try again.');
    return data;
  };
  const runAnalysis = async (assessment, firstRun = false) => {
    clearError(); setBusy(firstRun); const requestId = ++latestRequest;
    try { state.selfAssessment = assessment || state.selfAssessment; const result = await postAnalysis(state.selfAssessment); if (requestId !== latestRequest) return; state.report = result; drawReport(); }
    catch (error) { if (firstRun) showError(error.message || 'We couldn’t connect to RoleMap. Start the Java app and try again.'); else toast(error.message || 'Could not update your starting point.'); }
    finally { if (firstRun) setBusy(false); }
  };
  const drawReport = () => {
    const r = state.report; if (!r) return;
    reportSection.hidden = false;
    $('#report-title').textContent = r.roleTitle;
    $('#report-subtitle').textContent = r.resumeProvided ? 'A requirement-by-requirement look at what your resume shows.' : 'A role requirements map and learning route. No resume score was calculated.';
    drawScore(r); drawRequirements(r); drawLearningPlan(r);
    if (!state.resumeText.trim()) $('#roadmap-intro').textContent = 'Start with the skills this role asks for. Mark what you already know to tailor the route.';
    else $('#roadmap-intro').textContent = 'Focus first on requirements with partial or missing resume evidence. You can mark skills you already know.';
    $('#method-note').innerHTML = `<span class="method-icon">i</span><p><b>How this works:</b> ${esc(r.coverageNote)} ${esc(r.scoreMeaning)}</p>`;
    reportSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
  };
  const drawScore = report => {
    const card = $('#score-card');
    if (report.resumeProvided && report.score !== null) {
      card.innerHTML = `<div class="score-ring" style="--score:${report.score}"><div class="ring-inner"><strong>${report.score}</strong><span>/ 100</span></div></div><div class="score-copy"><div class="section-label">RESUME EVIDENCE MATCH</div><h3>${report.score >= 75 ? 'Good evidence to build on.' : report.score >= 45 ? 'Some evidence is there.' : 'A few areas need attention.'}</h3><p>This score reflects evidence found in the resume text, not your potential or hiring odds.</p><div class="score-legend"><span><i class="legend-strong"></i> Evidence found</span><span><i class="legend-partial"></i> Related evidence</span><span><i class="legend-missing"></i> Not found</span></div></div><div class="confidence-pill">${esc(report.catalogCoverage)}</div>`;
    } else {
      card.innerHTML = `<div class="no-score-mark"><svg viewBox="0 0 48 48"><path d="M12 7h24v34H12z"/><path d="M18 17h12M18 24h12M18 31h7"/></svg></div><div class="score-copy"><div class="section-label">NO RESUME SCORE</div><h3>Your route starts here.</h3><p>We won’t treat an empty resume as zero experience. Review the role’s skills and choose your starting point below.</p><div class="score-legend"><span><i class="legend-self"></i> Your self-assessment stays separate</span></div></div><div class="confidence-pill confidence-low">${esc(report.catalogCoverage)}</div>`;
    }
  };
  const drawRequirements = report => {
    $('#requirement-count').textContent = `${report.mustHaveCount} must-have · ${report.preferredCount} preferred`;
    const list = $('#requirement-list');
    if (!report.requirements.length) { list.innerHTML = '<div class="report-empty"><h3>No supported skills detected</h3><p>Try including the responsibilities and qualifications sections of the job description. You can still use the roadmap after adding role requirements.</p></div>'; return; }
    list.innerHTML = report.requirements.map((req, i) => {
      const statusClass = ({ strong: 'status-strong', partial: 'status-partial', missing: 'status-missing', unassessed: 'status-unassessed', self: 'status-self' })[req.status] || 'status-unassessed';
      const select = `<label class="self-select"><span>Your starting point <i>optional</i></span><select data-self-skill="${esc(req.skill)}"><option value="" ${!req.selfAssessment ? 'selected' : ''}>Not sure yet</option><option value="new" ${req.selfAssessment === 'new' ? 'selected' : ''}>New to this</option><option value="learning" ${req.selfAssessment === 'learning' ? 'selected' : ''}>Learning it</option><option value="know" ${req.selfAssessment === 'know' ? 'selected' : ''}>Comfortable with it</option></select></label>`;
      const evidence = req.evidence ? `<blockquote><span class="quote-label">FROM YOUR RESUME</span>“${esc(req.evidence)}”</blockquote>` : '';
      const resources = req.resources?.length ? `<div class="resource-chips">${req.resources.slice(0, 3).map(resource => `<a href="${esc(resource.url)}" target="_blank" rel="noopener noreferrer" title="${esc(resource.format)} · ${esc(resource.accessNote)}">${esc(resource.provider)} <span aria-hidden="true">↗</span></a>`).join('')}</div>` : '';
      return `<article class="requirement-row ${statusClass}" style="--row:${i}"><div class="requirement-icon">${req.status === 'strong' ? icon('check') : req.status === 'missing' || req.status === 'unassessed' ? '↗' : '◌'}</div><div class="requirement-body"><div class="requirement-top"><h4>${esc(req.skill)}</h4><span class="importance ${req.importance === 'Must-have' ? 'importance-core' : ''}">${esc(req.importance)}</span></div><p class="requirement-explanation">${esc(req.explanation)}</p>${evidence}${select}${resources}</div><span class="status-tag ${statusClass}">${esc(req.statusLabel)}</span></article>`;
    }).join('');
  };
  const drawLearningPlan = report => {
    const container = $('#learning-plan');
    const plan = report.learningPlan || [];
    if (!plan.length) { container.innerHTML = '<div class="plan-empty"><span>✓</span><h4>You’ve marked these skills as familiar.</h4><p>Review the resources anyway, or choose a small project to create recent evidence.</p></div>'; return; }
    container.innerHTML = plan.map((step, i) => `<article class="learning-step" style="--step:${i}"><div class="step-rail"><span>${String(step.order).padStart(2, '0')}</span>${i < plan.length - 1 ? '<i></i>' : ''}</div><div class="step-content"><div class="step-meta"><span>${esc(step.estimatedTime)}</span><span class="step-skill">${esc(step.skill)}</span></div><h4>${esc(step.objective)}</h4><p>${esc(step.practice)}</p><div class="milestone"><span>MAKE SOMETHING</span>${esc(step.milestone)}</div><div class="resource-list">${(step.resources || []).map(res => `<a class="resource-link" href="${esc(res.url)}" target="_blank" rel="noopener noreferrer"><span class="resource-icon">${icon('book')}</span><span class="resource-info"><b>${esc(res.title)}</b><small>${esc(res.provider)} · ${esc(res.level)} · ${esc(res.accessNote)}</small></span><span class="resource-arrow" aria-hidden="true">↗</span></a>`).join('')}</div></div></article>`).join('');
  };
  const countText = (element, display, max) => { element.textContent = `${display.length.toLocaleString()} / ${max.toLocaleString()}`; };
  const readFile = async file => {
    if (!file) return;
    if (!file.name.toLowerCase().endsWith('.txt') && file.type !== 'text/plain') { toast('For now, upload a .txt file or paste text from your resume.'); return; }
    if (file.size > 120000) { toast('Resume text must be under 40,000 characters.'); return; }
    const text = await file.text();
    if (text.length > 40000) { toast('Resume text must be under 40,000 characters.'); return; }
    resumeInput.value = text; countText($('#resume-count'), resumeInput.value, 40000); $('#upload-title').innerHTML = `<b>${esc(file.name)}</b> · ready to analyze`;
  };
  const sampleJob = `Java Backend Developer Intern\n\nWhat you will do:\n- Build and maintain REST APIs using Java and Spring Boot.\n- Work with relational databases and write SQL queries.\n- Collaborate through Git and code reviews.\n- Add tests and help improve reliability.\n\nRequired qualifications:\n- Working knowledge of Java and object-oriented programming.\n- Familiarity with Spring Boot and REST APIs.\n- Basic SQL and Git experience.\n\nNice to have:\n- Docker experience and clear written communication.`;
  const sampleResume = `Aisha Khan\nComputer Science student\n\nPROJECTS\nLibrary API — Built a Java service for searching books and managing checkout. Designed PostgreSQL tables and wrote SQL queries for availability reports.\n\nCampus Events App — Created REST API endpoints for event listings and registration. Used GitHub branches and pull requests with a three-person team.\n\nCoursework: Object-oriented programming, data structures, database systems.\n`;
  const bind = () => {
    $('#job-description').addEventListener('input', () => countText($('#job-count'), jobInput.value, 20000));
    $('#resume-text').addEventListener('input', () => countText($('#resume-count'), resumeInput.value, 40000));
    $('#resume-file').addEventListener('change', event => readFile(event.target.files[0]));
    const zone = $('#upload-zone');
    for (const type of ['dragenter', 'dragover']) zone.addEventListener(type, event => { event.preventDefault(); zone.classList.add('dragging'); });
    for (const type of ['dragleave', 'drop']) zone.addEventListener(type, event => { event.preventDefault(); zone.classList.remove('dragging'); });
    zone.addEventListener('drop', event => readFile(event.dataTransfer.files[0]));
    $('#load-sample').addEventListener('click', () => { $('#job-title').value = 'Java Backend Developer Intern'; jobInput.value = sampleJob; resumeInput.value = sampleResume; countText($('#job-count'), jobInput.value, 20000); countText($('#resume-count'), resumeInput.value, 40000); $('#upload-title').innerHTML = 'Sample resume loaded · <b>edit or replace it</b>'; toast('Example role and resume loaded.'); });
    $('#analyze-button').addEventListener('click', async () => {
      if (!jobInput.value.trim()) { showError('Paste a job description first. We need the role requirements to build your map.'); jobInput.focus(); return; }
      state.jobTitle = $('#job-title').value.trim(); state.jobDescription = jobInput.value.trim(); state.resumeText = resumeInput.value.trim(); state.selfAssessment = {};
      $('#report').hidden = true; await runAnalysis({}, true);
    });
    $('#requirement-list').addEventListener('change', event => {
      const select = event.target.closest('[data-self-skill]'); if (!select) return;
      state.selfAssessment[select.dataset.selfSkill] = select.value;
      runAnalysis(state.selfAssessment, false);
    });
    $('#new-analysis').addEventListener('click', () => { reportSection.hidden = true; state.report = null; state.selfAssessment = {}; $('#analyze').scrollIntoView({ behavior: 'smooth' }); });
    $('#copy-report').addEventListener('click', async () => {
      if (!state.report) return;
      const r = state.report;
      const lines = [`RoleMap report: ${r.roleTitle}`, r.score === null ? 'Resume match: not scored (no resume provided)' : `Resume evidence match: ${r.score}/100`, '', 'Requirements:', ...r.requirements.map(req => `- ${req.skill} (${req.importance}): ${req.statusLabel}${req.evidence ? ` — “${req.evidence}”` : ''}`), '', 'Learning route:', ...r.learningPlan.map(step => `${step.order}. ${step.skill}: ${step.objective}`), '', 'This report describes resume text evidence; it does not predict hiring outcomes.'];
      try { await navigator.clipboard.writeText(lines.join('\n')); toast('Report summary copied.'); } catch { toast('Could not access the clipboard.'); }
    });
  };
  bind();
})();
