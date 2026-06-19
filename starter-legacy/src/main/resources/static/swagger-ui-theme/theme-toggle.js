(function () {
    var STORAGE_KEY = 'swagger-ui-theme';
    var root = document.documentElement;

    var SUN = '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" '
        + 'stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">'
        + '<circle cx="12" cy="12" r="4"></circle>'
        + '<path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41'
        + 'M2 12h2M20 12h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41"></path></svg>';

    var MOON = '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" '
        + 'stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">'
        + '<path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"></path></svg>';

    function currentTheme() {
        try {
            return localStorage.getItem(STORAGE_KEY) || 'light';
        } catch (e) {
            return 'light';
        }
    }

    function applyTheme(theme) {
        root.classList.toggle('dark-theme', theme === 'dark');
        var btn = document.getElementById('theme-toggle');
        if (btn) {
            var isDark = theme === 'dark';
            btn.innerHTML = isDark ? SUN : MOON;
            btn.setAttribute('aria-label', isDark ? 'Switch to light theme' : 'Switch to dark theme');
            btn.setAttribute('title', isDark ? 'Light theme' : 'Dark theme');
        }
    }

    function buildButton(container) {
        if (document.getElementById('theme-toggle')) {
            return;
        }
        var btn = document.createElement('button');
        btn.id = 'theme-toggle';
        btn.type = 'button';
        btn.addEventListener('click', function () {
            var next = currentTheme() === 'dark' ? 'light' : 'dark';
            try {
                localStorage.setItem(STORAGE_KEY, next);
            } catch (e) {
                /* ignore */
            }
            applyTheme(next);
        });
        container.appendChild(btn);
        applyTheme(currentTheme());
    }

    function waitForTopbar() {
        var topbar = document.querySelector('.topbar-wrapper');
        if (topbar) {
            buildButton(topbar);
            return;
        }
        var observer = new MutationObserver(function () {
            var wrapper = document.querySelector('.topbar-wrapper');
            if (wrapper) {
                observer.disconnect();
                buildButton(wrapper);
            }
        });
        observer.observe(document.body, { childList: true, subtree: true });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', waitForTopbar);
    } else {
        waitForTopbar();
    }
})();