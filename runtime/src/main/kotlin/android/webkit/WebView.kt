package android.webkit

import android.content.pm.PackageInfo

/**
 * Only the version check, answered as on a device with no web view installed. Extensions that load pages in one still
 * don't translate.
 */
class WebView private constructor() {
    companion object {
        @JvmStatic fun getCurrentWebViewPackage(): PackageInfo? = null
    }
}
