(function () {
  "use strict";

  // 1. Theme toggle
  var themeBtn = document.getElementById("theme-toggle");
  if (themeBtn) {
    themeBtn.addEventListener("click", function () {
      var cur = document.documentElement.getAttribute("data-theme") === "light" ? "light" : "dark";
      var next = cur === "dark" ? "light" : "dark";
      document.documentElement.setAttribute("data-theme", next);
      var metaScheme = document.querySelector('meta[name="color-scheme"]');
      if (metaScheme) metaScheme.content = next;
      var metaColor = document.querySelector('meta[name="theme-color"]');
      if (metaColor) metaColor.content = next === "dark" ? "#080B10" : "#F6F7F5";
      try {
        localStorage.setItem("tasave_web_theme", next);
      } catch (e) {}
    });
  }

  // 2. Mobile drawer navigation
  var menuBtn = document.getElementById("menu-toggle");
  var mobileDrawer = document.getElementById("mobile-drawer");
  if (menuBtn && mobileDrawer) {
    function setDrawer(open) {
      mobileDrawer.classList.toggle("is-open", open);
      menuBtn.setAttribute("aria-expanded", open ? "true" : "false");
    }
    menuBtn.addEventListener("click", function () {
      setDrawer(!mobileDrawer.classList.contains("is-open"));
    });
    mobileDrawer.querySelectorAll("a").forEach(function (link) {
      link.addEventListener("click", function () {
        setDrawer(false);
      });
    });
    document.addEventListener("keydown", function (ev) {
      if (ev.key === "Escape") setDrawer(false);
    });
  }

  // 3. Hero interactive phone preview switcher
  var heroImg = document.getElementById("hero-phone-img");
  var heroTabs = document.querySelectorAll(".hero-tab-btn[data-src]");
  heroTabs.forEach(function (btn) {
    btn.addEventListener("click", function () {
      heroTabs.forEach(function (b) {
        b.classList.remove("is-active");
        b.setAttribute("aria-pressed", "false");
      });
      btn.classList.add("is-active");
      btn.setAttribute("aria-pressed", "true");
      if (heroImg) {
        var src = btn.getAttribute("data-src");
        var alt = btn.getAttribute("data-alt");
        if (src) heroImg.src = src;
        if (alt) heroImg.alt = alt;
      }
    });
  });

  // 4. Feature card screenshot switchers
  document.querySelectorAll(".seg-switch").forEach(function (group) {
    var targetId = group.getAttribute("data-target");
    var imgEl = targetId ? document.getElementById(targetId) : null;
    var frameEl = imgEl ? imgEl.closest(".feature-shot-frame") : null;
    var buttons = group.querySelectorAll(".seg-btn");
    buttons.forEach(function (btn) {
      btn.addEventListener("click", function () {
        buttons.forEach(function (b) {
          b.classList.remove("is-active");
          b.setAttribute("aria-pressed", "false");
        });
        btn.classList.add("is-active");
        btn.setAttribute("aria-pressed", "true");
        if (imgEl) {
          var src = btn.getAttribute("data-src");
          var alt = btn.getAttribute("data-alt");
          if (src) imgEl.src = src;
          if (alt) imgEl.alt = alt;
        }
        if (frameEl) {
          frameEl.classList.toggle("is-card-shot", btn.getAttribute("data-card") === "true");
        }
      });
    });
  });

  // 5. Billing toggle (Monthly $0.99 default vs Yearly $7.99)
  var billingBtns = document.querySelectorAll(".billing-btn[data-billing]");
  var priceVal = document.getElementById("ultra-price-val");
  var pricePeriod = document.getElementById("ultra-price-period");
  var priceNote = document.getElementById("ultra-price-note");

  billingBtns.forEach(function (btn) {
    btn.addEventListener("click", function () {
      var mode = btn.getAttribute("data-billing");
      billingBtns.forEach(function (b) {
        var active = b.getAttribute("data-billing") === mode;
        b.classList.toggle("is-active", active);
        b.setAttribute("aria-pressed", active ? "true" : "false");
      });
      if (!priceVal || !pricePeriod || !priceNote) return;
      if (mode === "yearly") {
        priceVal.textContent = "$7.99";
        pricePeriod.textContent = "/ año";
        priceNote.textContent = "Equivale a $0.67/mes · Ahorras 33% frente al plan mensual.";
      } else {
        priceVal.textContent = "$0.99";
        pricePeriod.textContent = "/ mes";
        priceNote.textContent = "Cancela en cualquier momento desde Google Play, sin permanencia.";
      }
    });
  });

  // 6. FAQ accordion
  document.querySelectorAll(".faq-trigger").forEach(function (trigger) {
    trigger.addEventListener("click", function () {
      var item = trigger.closest(".faq-item");
      if (!item) return;
      var willOpen = !item.classList.contains("is-open");
      document.querySelectorAll(".faq-item.is-open").forEach(function (openItem) {
        openItem.classList.remove("is-open");
        var t = openItem.querySelector(".faq-trigger");
        if (t) t.setAttribute("aria-expanded", "false");
      });
      if (willOpen) {
        item.classList.add("is-open");
        trigger.setAttribute("aria-expanded", "true");
      }
    });
  });

  // 7. Mobile sticky bar visibility
  var stickyBar = document.getElementById("mobile-sticky-bar");
  var heroSection = document.getElementById("inicio");
  if (stickyBar && heroSection && "IntersectionObserver" in window) {
    var io = new IntersectionObserver(
      function (entries) {
        entries.forEach(function (entry) {
          stickyBar.classList.toggle("is-visible", !entry.isIntersecting);
        });
      },
      { threshold: 0.12 }
    );
    io.observe(heroSection);
  }
})();
