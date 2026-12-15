(() => {
  const form = document.querySelector(".socket-math-form");
  if (!form) return;

  const input = form.querySelector("input[name=number]");
  const output = form.querySelector("[data-socket-result]");
  const buttons = [...form.querySelectorAll("button[data-operation]")];
  const csrf = form.querySelector("[name=csrfmiddlewaretoken]").value;

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const operation = event.submitter?.dataset.operation || "square";
    if (!input.value.trim()) {
      output.textContent = "Enter a number first.";
      input.focus();
      return;
    }

    buttons.forEach((button) => { button.disabled = true; });
    output.textContent = "Sending request to the Java socket server…";
    try {
      const response = await fetch(form.dataset.endpoint, {
        method: "POST",
        credentials: "same-origin",
        headers: { "Content-Type": "application/json", "X-CSRFToken": csrf },
        body: JSON.stringify({ operation, number: input.value }),
      });
      const data = await response.json();
      if (!response.ok) throw new Error(data.error || "The calculation could not be completed.");
      output.textContent = data.result;
    } catch (error) {
      output.textContent = error.message || "Could not reach the Java socket server.";
    } finally {
      buttons.forEach((button) => { button.disabled = false; });
    }
  });
})();
