const API = "/api/split";
const box = document.getElementById("results");

const TEXT = {
  en: {
    contact: "Contact us",
    feedback: "Feedback",
    tagline: "Can't get a full berth? Find it in pieces.",
    trainPlaceholder: "Train number (e.g. 12301)",
    search: "Find seats",
    disclaimer: "This is not for full tickets. If a full ticket from start to end is not available, you can check availability in pieces here.",
    warn: "With a split ticket you will have to change seats along the way.",
    contactText: "Questions or ideas? Write to us at the email below.",
    fbPlaceholder: "Tell us what to improve",
    fbSend: "Send feedback",
    fbThanks: "Thanks for your feedback!",
    footer: "This is not the official IRCTC app. Booking is done on IRCTC.",
    journey: "Happy Journey",
    searching: "Searching...",
    badInput: "Invalid input or a server problem.",
    none: "No split route found.",
    error: "Something went wrong, please try again.",
    option: "Option",
    pieces: "pieces",
    book: "Book on IRCTC"
  },
  hi: {
    contact: "संपर्क करें",
    feedback: "फीडबैक",
    tagline: "पूरी सीट नहीं मिली? टुकड़ों में ढूँढो।",
    trainPlaceholder: "ट्रेन नंबर (जैसे 12301)",
    search: "सीट ढूँढो",
    disclaimer: "यह पूरी टिकट के लिए नहीं है। अगर शुरू से आख़िर तक की पूरी टिकट नहीं मिल रही, तो यहाँ टुकड़ों में अवेलेबिलिटी देख सकते हैं।",
    warn: "टुकड़ों में टिकट लेने पर बीच में सीट बदलनी पड़ेगी।",
    contactText: "सवाल या सुझाव? नीचे दिए ईमेल पर लिखिए।",
    fbPlaceholder: "बताइए क्या सुधारें",
    fbSend: "फीडबैक भेजो",
    fbThanks: "फीडबैक के लिए धन्यवाद!",
    footer: "यह आईआरसीटीसी का आधिकारिक ऐप नहीं है। बुकिंग आईआरसीटीसी पर होती है।",
    journey: "शुभ यात्रा",
    searching: "ढूँढ रहे हैं...",
    badInput: "इनपुट गलत है या सर्वर में दिक्कत है।",
    none: "कोई टुकड़ों वाला रास्ता नहीं मिला।",
    error: "कुछ गड़बड़ हो गई, फिर कोशिश करो।",
    option: "विकल्प",
    pieces: "टुकड़े",
    book: "IRCTC पर बुक करें"
  }
};

let lang = localStorage.getItem("lang") || "en";
const t = (key) => TEXT[lang][key];

function applyLanguage() {
  document.documentElement.lang = lang;
  document.getElementById("lang").value = lang;
  document.querySelectorAll("[data-i18n]").forEach((el) => {
    el.textContent = t(el.dataset.i18n);
  });
  document.querySelectorAll("[data-i18n-placeholder]").forEach((el) => {
    el.placeholder = t(el.dataset.i18nPlaceholder);
  });
}

// Date starts at today and past dates cannot be picked.
const dateInput = document.getElementById("date");
const now = new Date();
const today = new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
dateInput.min = today;
dateInput.value = today;

document.getElementById("lang").addEventListener("change", (e) => {
  lang = e.target.value;
  localStorage.setItem("lang", lang);
  applyLanguage();
});

// Contact us and Feedback open their own panel, one at a time.
function showPanel(id) {
  ["contact", "feedback"].forEach((p) => {
    document.getElementById(p).hidden = p !== id;
  });
  document.getElementById(id).scrollIntoView({ behavior: "smooth" });
}
document.getElementById("navContact").addEventListener("click", (e) => {
  e.preventDefault();
  showPanel("contact");
});
document.getElementById("navFeedback").addEventListener("click", (e) => {
  e.preventDefault();
  showPanel("feedback");
});

// Feedback is only shown as received for now. It is not saved on a server.
document.getElementById("feedbackForm").addEventListener("submit", (e) => {
  e.preventDefault();
  e.target.reset();
  document.getElementById("fbThanks").hidden = false;
});

function show(text) {
  box.textContent = text;
  
}

// Each option is a ticket: title on top, a dotted tear line with side notches, then the pieces.
function card(path, index) {
  const div = document.createElement("div");
  div.className = "card";
  const h = document.createElement("h3");
  h.textContent = `${t("option")} ${index + 1}: ${path.length} ${t("pieces")}`;
  div.appendChild(h);
  const tear = document.createElement("div");
  tear.className = "tear";
  div.appendChild(tear);
  path.forEach((s) => {
    const p = document.createElement("p");
    p.textContent = `${s.from} → ${s.to}`;
    const tag = document.createElement("span");
    tag.className = "ok";
    tag.textContent = s.status;
    p.appendChild(tag);
    div.appendChild(p);
  });
  const a = document.createElement("a");
  a.href = "https://www.irctc.co.in";
  a.target = "_blank";
  a.rel = "noopener";
  a.textContent = t("book");
  div.appendChild(a);
  const joy = document.createElement("span");
  joy.className = "joy";
  joy.textContent = t("journey");
  div.appendChild(joy);
  return div;
}

document.getElementById("searchForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const train = document.getElementById("train").value.trim();
  const date = document.getElementById("date").value;
  const cls = document.getElementById("cls").value;
  show(t("searching"));
  try {
    const url = `${API}?train=${encodeURIComponent(train)}&date=${encodeURIComponent(date)}&cls=${encodeURIComponent(cls)}`;
    const res = await fetch(url);
    if (!res.ok) {
      show(t("badInput"));
      return;
    }
    const options = await res.json();
    if (!options.length) {
      show(t("none"));
      return;
    }
    box.textContent = "";
    options.forEach((path, i) => box.appendChild(card(path, i)));
    
  } catch (err) {
    show(t("error"));
  }
});

applyLanguage();