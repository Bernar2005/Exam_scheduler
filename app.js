const STORAGE_KEY = "exam-revision-scheduler-v1";
const emptyState = { subjects: [], sessions: [] };

function readState() {
  try {
    const saved = JSON.parse(localStorage.getItem(STORAGE_KEY));
    if (!saved || !Array.isArray(saved.subjects) || !Array.isArray(saved.sessions)) return emptyState;
    const subjects = saved.subjects
      .filter(subject => subject && typeof subject.id === "string" && typeof subject.name === "string")
      .map(subject => ({
        id: subject.id,
        name: subject.name,
        topics: Array.isArray(subject.topics)
          ? subject.topics.filter(topic => topic && typeof topic.id === "string" && typeof topic.name === "string")
            .map(topic => ({ id: topic.id, name: topic.name, confidence: Math.max(1, Math.min(5, Number(topic.confidence) || 3)) }))
          : []
      }));
    const topicIds = new Set(subjects.flatMap(subject => subject.topics.map(topic => topic.id)));
    const sessions = saved.sessions
      .filter(session => session && typeof session.id === "string" && topicIds.has(session.topicId))
      .map(session => ({
        id: session.id,
        topicId: session.topicId,
        date: typeof session.date === "string" ? session.date : "",
        duration: Math.max(5, Math.min(360, Number(session.duration) || 30)),
        notes: typeof session.notes === "string" ? session.notes : "",
        completed: session.completed === true,
        completedAt: typeof session.completedAt === "string" ? session.completedAt : ""
      }));
    return { subjects, sessions };
  } catch {
    return emptyState;
  }
}

let state = readState();
const subjectForm = document.querySelector("#subject-form");
const subjectNameInput = document.querySelector("#subject-name");
const subjectsList = document.querySelector("#subjects-list");
const sessionForm = document.querySelector("#session-form");
const sessionTopicSelect = document.querySelector("#session-topic");
const sessionDateInput = document.querySelector("#session-date");
const sessionsList = document.querySelector("#sessions-list");
const attentionList = document.querySelector("#attention-list");
const saveStatus = document.querySelector("#save-status");
const id = () => crypto.randomUUID();

function makeElement(tag, className, text) {
  const element = document.createElement(tag);
  if (className) element.className = className;
  if (text !== undefined) element.textContent = text;
  return element;
}

function button(text, className, action, label) {
  const element = makeElement("button", className, text);
  element.type = "button";
  if (label) element.setAttribute("aria-label", label);
  element.addEventListener("click", action);
  return element;
}

function persist() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    saveStatus.textContent = "Changes saved on this device.";
  } catch {
    saveStatus.textContent = "Could not save changes. Check your browser storage settings.";
  }
}

function getTopicDetails(topicId) {
  for (const subject of state.subjects) {
    const topic = subject.topics.find(item => item.id === topicId);
    if (topic) return { subject, topic };
  }
  return null;
}

function renderSummary() {
  document.querySelector("#subject-count").textContent = state.subjects.length;
  const completed = state.sessions.filter(session => session.completed);
  document.querySelector("#completed-count").textContent = completed.length;
  const minutes = completed.reduce((total, session) => total + session.duration, 0);
  document.querySelector("#minutes-studied").textContent = minutes >= 60
    ? `${Math.floor(minutes / 60)}h ${minutes % 60 ? `${minutes % 60}m` : ""}`.trim()
    : `${minutes} min`;
  const upcoming = state.sessions.filter(session => !session.completed && new Date(session.date).getTime() >= Date.now());
  document.querySelector("#upcoming-count").textContent = upcoming.length;
}

function renderSubjects() {
  subjectsList.replaceChildren();
  if (!state.subjects.length) {
    subjectsList.append(makeElement("div", "empty-state", "Start by adding a subject, then add the topics you want to revise."));
    return;
  }

  for (const subject of state.subjects) {
    const card = makeElement("article", "subject-card");
    const heading = makeElement("div", "subject-title-row");
    const titleWrap = makeElement("div");
    const title = makeElement("h3", "subject-title", subject.name);
    const count = makeElement("span", "topic-count", `${subject.topics.length} ${subject.topics.length === 1 ? "topic" : "topics"}`);
    titleWrap.append(title, count);
    const actions = makeElement("div", "subject-actions");
    actions.append(button("Remove", "button button-danger", () => {
      if (!confirm(`Remove ${subject.name} and its topics and sessions?`)) return;
      const topicIds = new Set(subject.topics.map(topic => topic.id));
      state.subjects = state.subjects.filter(item => item.id !== subject.id);
      state.sessions = state.sessions.filter(session => !topicIds.has(session.topicId));
      update();
    }));
    heading.append(titleWrap, actions);
    card.append(heading);

    const topics = makeElement("div", "topics-list");
    for (const topic of subject.topics) {
      const row = makeElement("div", "topic-row");
      row.append(makeElement("span", "topic-name", topic.name));
      const controls = makeElement("div", "topic-controls");
      const select = document.createElement("select");
      select.setAttribute("aria-label", `Confidence for ${topic.name}`);
      for (let score = 1; score <= 5; score++) {
        const option = document.createElement("option");
        option.value = score;
        option.textContent = `${score} / 5`;
        option.selected = topic.confidence === score;
        select.append(option);
      }
      select.addEventListener("change", () => {
        topic.confidence = Number(select.value);
        update();
      });
      controls.append(select, button("×", "topic-remove", () => {
        state.sessions = state.sessions.filter(session => session.topicId !== topic.id);
        subject.topics = subject.topics.filter(item => item.id !== topic.id);
        update();
      }, `Remove ${topic.name}`));
      row.append(controls);
      topics.append(row);
    }

    const addTopicForm = document.createElement("form");
    addTopicForm.className = "topic-add-form";
    const topicInput = document.createElement("input");
    topicInput.name = "topic";
    topicInput.type = "text";
    topicInput.maxLength = 70;
    topicInput.placeholder = "Add a topic";
    topicInput.setAttribute("aria-label", `New topic for ${subject.name}`);
    topicInput.required = true;
    const confidence = document.createElement("select");
    confidence.name = "confidence";
    confidence.setAttribute("aria-label", "Starting confidence");
    for (let score = 1; score <= 5; score++) {
      const option = document.createElement("option");
      option.value = score;
      option.textContent = `Confidence ${score}`;
      option.selected = score === 3;
      confidence.append(option);
    }
    const addButton = makeElement("button", "button button-light", "Add topic +");
    addButton.type = "submit";
    addTopicForm.append(topicInput, confidence, addButton);
    addTopicForm.addEventListener("submit", event => {
      event.preventDefault();
      const name = topicInput.value.trim();
      if (!name) return;
      subject.topics.push({ id: id(), name, confidence: Number(confidence.value) });
      update();
    });
    card.append(topics, addTopicForm);
    subjectsList.append(card);
  }
}

function renderAttention() {
  const topics = state.subjects.flatMap(subject =>
    subject.topics.filter(topic => topic.confidence <= 2).map(topic => ({ subject, topic }))
  ).sort((a, b) => a.topic.confidence - b.topic.confidence);
  document.querySelector("#attention-count").textContent = topics.length;
  attentionList.replaceChildren();
  if (!topics.length) {
    attentionList.append(makeElement("div", "attention-empty", "Nothing flagged right now. Rate a topic 1 or 2 when it needs extra practice."));
    return;
  }
  for (const { subject, topic } of topics) {
    const item = makeElement("div", "attention-item");
    const details = makeElement("div");
    details.append(makeElement("div", "attention-topic", topic.name), makeElement("div", "attention-subject", subject.name));
    item.append(details, makeElement("span", "confidence-score", `${topic.confidence} / 5`));
    attentionList.append(item);
  }
}

function renderTopicOptions() {
  const selected = sessionTopicSelect.value;
  sessionTopicSelect.replaceChildren();
  const allTopics = state.subjects.flatMap(subject => subject.topics.map(topic => ({ subject, topic })));
  if (!allTopics.length) {
    const option = document.createElement("option");
    option.value = "";
    option.textContent = "Add a topic first";
    sessionTopicSelect.append(option);
    sessionTopicSelect.disabled = true;
    document.querySelector("#add-session-button").disabled = true;
    return;
  }
  sessionTopicSelect.disabled = false;
  document.querySelector("#add-session-button").disabled = false;
  const placeholder = document.createElement("option");
  placeholder.value = "";
  placeholder.textContent = "Choose a topic";
  sessionTopicSelect.append(placeholder);
  for (const { subject, topic } of allTopics) {
    const option = document.createElement("option");
    option.value = topic.id;
    option.textContent = `${subject.name} · ${topic.name}`;
    sessionTopicSelect.append(option);
  }
  if (allTopics.some(item => item.topic.id === selected)) sessionTopicSelect.value = selected;
}

function formatDate(value) {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "Date not set";
  return new Intl.DateTimeFormat(undefined, { weekday: "short", month: "short", day: "numeric", hour: "numeric", minute: "2-digit" }).format(date);
}

function renderSessions() {
  sessionsList.replaceChildren();
  if (!state.sessions.length) {
    sessionsList.append(makeElement("div", "empty-state", "Your planned sessions will appear here. Mark a session complete when you finish studying."));
    return;
  }
  const sorted = [...state.sessions].sort((a, b) => {
    if (a.completed !== b.completed) return a.completed ? 1 : -1;
    return a.completed ? new Date(b.completedAt || b.date) - new Date(a.completedAt || a.date) : new Date(a.date) - new Date(b.date);
  });
  for (const session of sorted) {
    const details = getTopicDetails(session.topicId);
    if (!details) continue;
    const item = makeElement("article", "session-item");
    const info = makeElement("div", "session-info");
    info.append(
      makeElement("div", "session-topic", `${details.subject.name} · ${details.topic.name}`),
      makeElement("div", "session-meta", `${session.completed ? `Completed ${formatDate(session.completedAt || session.date)}` : formatDate(session.date)} · ${session.duration} min`)
    );
    if (session.notes) info.lastChild.append(makeElement("span", "session-note", session.notes));
    const actions = makeElement("div", "session-actions");
    if (session.completed) {
      actions.append(makeElement("span", "completed-label", "Done"));
    } else {
      actions.append(button("Complete", "button button-light", () => {
        session.completed = true;
        session.completedAt = new Date().toISOString();
        update();
      }));
    }
    actions.append(button("×", "topic-remove", () => {
      state.sessions = state.sessions.filter(item => item.id !== session.id);
      update();
    }, "Remove session"));
    item.append(info, actions);
    sessionsList.append(item);
  }
}

function update() {
  persist();
  renderSummary();
  renderSubjects();
  renderTopicOptions();
  renderAttention();
  renderSessions();
}

function setDefaultSessionDate() {
  const date = new Date(Date.now() + 60 * 60 * 1000);
  date.setMinutes(Math.ceil(date.getMinutes() / 15) * 15, 0, 0);
  const offset = date.getTimezoneOffset();
  const localDate = new Date(date.getTime() - offset * 60 * 1000);
  sessionDateInput.value = localDate.toISOString().slice(0, 16);
}

subjectForm.addEventListener("submit", event => {
  event.preventDefault();
  const name = subjectNameInput.value.trim();
  if (!name) return;
  if (state.subjects.some(subject => subject.name.toLowerCase() === name.toLowerCase())) {
    saveStatus.textContent = "That subject is already in your plan.";
    return;
  }
  state.subjects.push({ id: id(), name, topics: [] });
  subjectForm.reset();
  update();
  subjectNameInput.focus();
});

sessionForm.addEventListener("submit", event => {
  event.preventDefault();
  const formData = new FormData(sessionForm);
  const topicId = String(formData.get("topic") || "");
  const date = String(formData.get("date") || "");
  const duration = Number(formData.get("duration"));
  if (!getTopicDetails(topicId) || !date || Number.isNaN(new Date(date).getTime()) || duration < 5 || duration > 360) return;
  state.sessions.push({
    id: id(),
    topicId,
    date: new Date(date).toISOString(),
    duration,
    notes: String(formData.get("notes") || "").trim(),
    completed: false,
    completedAt: ""
  });
  sessionForm.reset();
  setDefaultSessionDate();
  update();
});

setDefaultSessionDate();
update();
