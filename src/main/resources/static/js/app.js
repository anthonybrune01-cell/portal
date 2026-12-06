/* Portal da Pesca — interações de UI (sem dependências) */
(function () {
  "use strict";

  document.addEventListener("DOMContentLoaded", function () {
    /* Menu de navegação no mobile */
    document.querySelectorAll("[data-nav-toggle]").forEach(function (toggle) {
      var targetId = toggle.getAttribute("aria-controls");
      var nav = targetId ? document.getElementById(targetId) : null;
      if (!nav) return;

      toggle.addEventListener("click", function () {
        var open = nav.classList.toggle("is-open");
        toggle.setAttribute("aria-expanded", String(open));
        toggle.setAttribute("aria-label", open ? "Fechar menu" : "Abrir menu");
      });

      nav.addEventListener("click", function (event) {
        if (event.target.closest("a")) {
          nav.classList.remove("is-open");
          toggle.setAttribute("aria-expanded", "false");
        }
      });
    });

    /* Abas de login / cadastro */
    var authTabs = document.querySelectorAll("[data-auth-tab]");
    var authForms = document.querySelectorAll("[data-auth-form]");

    function activateAuth(name) {
      authTabs.forEach(function (tab) {
        var active = tab.getAttribute("data-auth-tab") === name;
        tab.classList.toggle("is-active", active);
        tab.setAttribute("aria-selected", String(active));
      });
      authForms.forEach(function (form) {
        form.classList.toggle("is-active", form.getAttribute("data-auth-form") === name);
      });
    }

    authTabs.forEach(function (tab) {
      tab.addEventListener("click", function () {
        activateAuth(tab.getAttribute("data-auth-tab"));
      });
    });

    /* Mostrar / ocultar senha */
    document.querySelectorAll("[data-password-toggle]").forEach(function (button) {
      button.addEventListener("click", function () {
        var input = document.getElementById(button.getAttribute("data-password-toggle"));
        if (!input) return;
        var show = input.type === "password";
        input.type = show ? "text" : "password";
        button.setAttribute("aria-pressed", String(show));
        button.setAttribute("aria-label", show ? "Ocultar senha" : "Mostrar senha");
      });
    });

    /* Confirmação de ações destrutivas */
    document.querySelectorAll("[data-confirm]").forEach(function (form) {
      form.addEventListener("submit", function (event) {
        if (!window.confirm(form.getAttribute("data-confirm"))) {
          event.preventDefault();
        }
      });
    });

    /* Confirmação de senha no cadastro */
    var registerForm = document.getElementById("register-form");
    var password = document.getElementById("register-password");
    var confirmPassword = document.getElementById("register-confirm-password");

    if (registerForm && password && confirmPassword) {
      confirmPassword.addEventListener("input", function () {
        confirmPassword.setCustomValidity("");
      });

      registerForm.addEventListener("submit", function (event) {
        if (password.value !== confirmPassword.value) {
          event.preventDefault();
          confirmPassword.setCustomValidity("As senhas não coincidem.");
          confirmPassword.reportValidity();
        }
      });
    }

    /* Filtro simples das normativas */
    var normSearch = document.getElementById("norm-search");
    var normItems = document.querySelectorAll("[data-norm]");
    var normChips = document.querySelectorAll("[data-norm-filter]");
    var activeCategory = "all";

    function filterNorms() {
      var term = normSearch ? normSearch.value.trim().toLowerCase() : "";
      normItems.forEach(function (item) {
        var category = item.getAttribute("data-norm");
        var matchesCategory = activeCategory === "all" || category === activeCategory;
        var matchesTerm = !term || item.textContent.toLowerCase().indexOf(term) !== -1;
        item.hidden = !(matchesCategory && matchesTerm);
      });
    }

    if (normSearch) {
      normSearch.addEventListener("input", filterNorms);
    }

    normChips.forEach(function (chip) {
      chip.addEventListener("click", function () {
        activeCategory = chip.getAttribute("data-norm-filter");
        normChips.forEach(function (other) {
          other.classList.toggle("is-active", other === chip);
        });
        filterNorms();
      });
    });
  });
})();
