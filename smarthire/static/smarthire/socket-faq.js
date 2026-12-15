(() => {
  const root = document.querySelector(".guidance-chat");
  const form = root?.querySelector(".chat-faq-number-form");
  if (!form) return;

  const input = form.querySelector("[name=number]");
  const button = form.querySelector("button[type=submit]");
  const csrf = form.querySelector("[name=csrfmiddlewaretoken]").value;
  const log = root.querySelector(".chat-messages");

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const number = input.value.trim();
    if (!/^[1-4]$/.test(number)) {
      input.setCustomValidity("Enter a FAQ number from 1 to 4.");
      input.reportValidity();
      return;
    }
    input.setCustomValidity("");
    const bubble = (text, kind) => {
      const node = document.createElement("p");
      node.className = `chat-bubble chat-${kind}`;
      node.textContent = text;
      log.append(node);
      log.scrollTop = log.scrollHeight;
      return node;
    };

    bubble(number, "user");
    button.disabled = true;
    const loading = bubble("Finding your answer…", "loading");
    try {
      const response = await fetch(form.dataset.endpoint, {
        method: "POST",
        credentials: "same-origin",
        headers: { "Content-Type": "application/json", "X-CSRFToken": csrf },
        body: JSON.stringify({ number }),
      });
      const data = await response.json();
      loading.remove();
      if (!response.ok) throw new Error(data.error || "Could not get the FAQ answer.");
      bubble(data.answer, "assistant");
      input.value = "";
    } catch (error) {
      loading.remove();
      bubble(error.message || "Your answer is temporarily unavailable. Please try again.", "assistant");
    } finally {
      button.disabled = false;
      input.focus();
    }
  });
})();
