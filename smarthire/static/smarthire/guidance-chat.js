(() => {
  const root = document.querySelector(".guidance-chat");
  if (!root) return;

  const launcher = root.querySelector(".chat-launcher");
  const panel = root.querySelector(".chat-panel");
  const closeButton = root.querySelector(".chat-close");
  const form = root.querySelector(".chat-form");
  const input = root.querySelector("#guidance-chat-input");
  const log = root.querySelector(".chat-messages");
  const sendButton = form.querySelector("button[type=submit]");
  const csrf = form.querySelector("[name=csrfmiddlewaretoken]").value;

  const openChat = (open) => {
    panel.hidden = !open;
    launcher.setAttribute("aria-expanded", String(open));
    if (open) input.focus();
    else launcher.focus();
  };
  launcher.addEventListener("click", () => openChat(panel.hidden));
  closeButton.addEventListener("click", () => openChat(false));

  const addBubble = (text, kind = "assistant") => {
    const bubble = document.createElement("p");
    bubble.className = `chat-bubble chat-${kind}`;
    bubble.textContent = text;
    log.append(bubble);
    log.scrollTop = log.scrollHeight;
    return bubble;
  };

  const sendNumber = async (value) => {
    const number = value.trim();
    if (sendButton.disabled || !number) return;
    addBubble(number, "user");
    input.value = "";
    sendButton.disabled = true;

    if (!/^[1-4]$/.test(number)) {
      addBubble("Please enter one of the FAQ numbers: 1, 2, 3, or 4.");
      sendButton.disabled = false;
      input.focus();
      return;
    }

    const loading = addBubble("Finding your answer…", "loading");
    try {
      const response = await fetch(root.dataset.faqEndpoint, {
        method: "POST",
        credentials: "same-origin",
        headers: { "Content-Type": "application/json", "X-CSRFToken": csrf },
        body: JSON.stringify({ number }),
      });
      const data = await response.json();
      loading.remove();
      if (!response.ok) throw new Error(data.error || "Your answer is temporarily unavailable. Please try again.");
      addBubble(data.answer);
    } catch (error) {
      loading.remove();
      addBubble(error.message || "Your answer is temporarily unavailable. Please try again.");
    } finally {
      sendButton.disabled = false;
      input.focus();
    }
  };

  form.addEventListener("submit", (event) => {
    event.preventDefault();
    sendNumber(input.value);
  });
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && !panel.hidden) openChat(false);
  });
})();
