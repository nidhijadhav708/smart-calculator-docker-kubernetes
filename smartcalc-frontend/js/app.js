const form = document.querySelector("#calculator-form");
const firstNumberInput = document.querySelector("#first-number");
const secondNumberInput = document.querySelector("#second-number");
const resultValue = document.querySelector("#result-value");
const resultMessage = document.querySelector("#result-message");
const calculateButton = document.querySelector("#calculate-button");

function showMessage(message, kind = "") {
  resultMessage.textContent = message;
  resultMessage.className = `result-message ${kind}`.trim();
}

function formatResult(value) {
  if (typeof value !== "number" || !Number.isFinite(value)) return String(value);
  return new Intl.NumberFormat(undefined, { maximumFractionDigits: 10 }).format(value);
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();

  const firstNumber = Number(firstNumberInput.value);
  const secondNumber = Number(secondNumberInput.value);
  const operation = new FormData(form).get("operation");

  if (firstNumberInput.value.trim() === "" || secondNumberInput.value.trim() === "") {
    resultValue.textContent = "—";
    showMessage("Please enter both numbers.", "error");
    return;
  }

  if (!Number.isFinite(firstNumber) || !Number.isFinite(secondNumber)) {
    resultValue.textContent = "—";
    showMessage("Enter valid numeric values.", "error");
    return;
  }

  calculateButton.disabled = true;
  calculateButton.querySelector("span:first-child").textContent = "Calculating…";
  resultValue.textContent = "…";
  showMessage("Sending the calculation to the Java backend.");

  try {
    const response = await fetch("/api/calculate", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ firstNumber, secondNumber, operation })
    });

    const payload = await response.json().catch(() => ({}));

    if (!response.ok) {
      throw new Error(payload.message || payload.error || `Request failed (${response.status}).`);
    }

    // Expected backend response: { "result": 30 }.
    // Also accepts { "value": 30 } to make backend integration straightforward.
    const result = payload.result ?? payload.value;
    if (result === undefined || result === null) {
      throw new Error("The backend response did not contain a 'result' field.");
    }

    const numericResult = typeof result === "number" ? result : Number(result);
    resultValue.textContent = Number.isFinite(numericResult) ? formatResult(numericResult) : String(result);
    showMessage("Calculation completed by the Java backend.", "success");
  } catch (error) {
    resultValue.textContent = "—";
    showMessage(
      `${error.message} Check that the backend is running and its API contract matches the README.`,
      "error"
    );
  } finally {
    calculateButton.disabled = false;
    calculateButton.querySelector("span:first-child").textContent = "Calculate result";
  }
});
