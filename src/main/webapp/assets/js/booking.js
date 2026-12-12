"use strict";

const bookingError = document.querySelector("[data-focus-on-load]");
bookingError?.focus();

const bookingForm = document.querySelector("[data-booking-form]");
if (bookingForm) {
    const confirmationButton = bookingForm.querySelector("[data-confirm]");
    const actions = bookingForm.querySelectorAll("button");
    const confirmLabel = confirmationButton.textContent;
    let submitting = false;

    bookingForm.addEventListener("submit", (event) => {
        if (submitting) {
            event.preventDefault();
            return;
        }
        if (event.submitter !== confirmationButton) return;

        submitting = true;
        confirmationButton.textContent = "Confirming\u2026";
        bookingForm.setAttribute("aria-busy", "true");
        for (const button of actions) button.setAttribute("aria-disabled", "true");
    });

    window.addEventListener("pageshow", () => {
        submitting = false;
        confirmationButton.textContent = confirmLabel;
        bookingForm.removeAttribute("aria-busy");
        for (const button of actions) button.removeAttribute("aria-disabled");
    });
}
