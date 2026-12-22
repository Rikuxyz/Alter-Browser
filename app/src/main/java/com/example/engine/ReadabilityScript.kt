package com.example.engine

/**
 * Lightweight JS readability toggle for cleaner text-focused reading on mobile.
 * Applied only when explicitly toggled by the user — zero background overhead.
 */
object ReadabilityScript {
    val TOGGLE_CLEAN_STYLE_JS: String = """
        (function() {
          var id = 'alter-browser-reader-style';
          var existing = document.getElementById(id);
          if (existing) {
            existing.remove();
            return 'off';
          }
          var style = document.createElement('style');
          style.id = id;
          style.textContent = [
            'html, body { background: #f3f9ff !important; color: #0b243c !important; font-family: sans-serif !important; line-height: 1.65 !important; }',
            'body { max-width: 720px !important; margin: 0 auto !important; padding: 18px 16px 64px 16px !important; }',
            'p, li, article, main { font-size: 1.05em !important; color: #0b243c !important; }',
            'a { color: #0c5cb5 !important; }',
            'img, video, svg { max-width: 100% !important; height: auto !important; border-radius: 8px !important; }',
            'aside, footer, nav, [role="banner"], [class*="cookie"], [class*="popup"], [class*="modal"], [class*="banner-ad"], [id*="ad-"] { display: none !important; }'
          ].join('\n');
          document.head.appendChild(style);
          return 'on';
        })();
    """.trimIndent()
}
