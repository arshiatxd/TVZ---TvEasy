package com.tveasy.app.ui.web

internal object PortalDisplayPolicy {
    fun pageFailed(main: Boolean, requested: String?, activeEmbed: String?): Boolean =
        main || (!activeEmbed.isNullOrBlank() && requested?.substringBefore('#') == activeEmbed.substringBefore('#'))

    fun needsHelp(visibleContent: String?, playing: Boolean): Boolean = !playing && visibleContent == "false"

    // Inspect only the top document. A visible cross-origin frame is opaque, not proof of playback.
    const val HAS_CONTENT = """
        (function () {
          var body = document.body;
          if (!body) return false;
          function visible(node) {
            var box = node.getBoundingClientRect(), style = getComputedStyle(node);
            return box.width > 40 && box.height > 20 && style.visibility !== 'hidden' &&
                   style.display !== 'none' && style.opacity !== '0';
          }
          var media = document.querySelectorAll('video,iframe,canvas');
          for (var i=0; i<media.length; i++) if (visible(media[i])) return true;
          var boot = document.getElementById('kboot');
          if (boot && visible(boot)) return false;
          return !!(body.innerText || '').trim() || !!body.querySelector('img');
        })()
    """
}
