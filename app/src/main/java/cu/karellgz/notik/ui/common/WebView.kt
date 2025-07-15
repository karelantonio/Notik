package cu.karellgz.notik.ui.common

import android.annotation.SuppressLint
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebView(
    content: State<String>,
    modifier: Modifier = Modifier,
    baseUrl: String = "file:///android_asset/"
) {
    AndroidView(factory = {
        android.webkit.WebView(it).apply {
            isClickable = false
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                allowFileAccess = true
            }
        }
    }, modifier = modifier, update = {
        it.loadDataWithBaseURL(baseUrl, content.value, "text/html", "utf-8", baseUrl)
    })
}