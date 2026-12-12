const sidebar = document.getElementById("adminSidebar");
const toggle = document.getElementById("adminSidebarToggle");
const overlay = document.getElementById("sidebarOverlay");

if (sidebar && toggle && overlay) {
  const mobile = window.matchMedia("(max-width: 767.98px)");
  const firstLink = sidebar.querySelector("a");
  for (const link of sidebar.querySelectorAll("a")) {
    if (link.pathname === window.location.pathname) {
      link.classList.add("active");
      link.setAttribute("aria-current", "page");
    }
  }

  function setOpen(open) {
    const expanded = mobile.matches && open;
    sidebar.classList.toggle("active", expanded);
    overlay.classList.toggle("active", expanded);
    toggle.setAttribute("aria-expanded", String(expanded));
    sidebar.inert = mobile.matches && !expanded;
    if (expanded) firstLink?.focus();
  }

  function closeAndFocusToggle() {
    toggle.focus();
    setOpen(false);
  }

  toggle.addEventListener("click", () => {
    setOpen(toggle.getAttribute("aria-expanded") !== "true");
  });

  overlay.addEventListener("click", closeAndFocusToggle);

  document.addEventListener("keydown", event => {
    if (event.key === "Escape" && toggle.getAttribute("aria-expanded") === "true") {
      event.preventDefault();
      closeAndFocusToggle();
    }
  });

  document.addEventListener("focusin", event => {
    if (event.target !== toggle && !sidebar.contains(event.target)) setOpen(false);
  });

  mobile.addEventListener("change", () => {
    if (mobile.matches && sidebar.contains(document.activeElement)) toggle.focus();
    setOpen(false);
  });
  setOpen(false);
}
