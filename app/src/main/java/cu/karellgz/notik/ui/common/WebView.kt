package cu.karellgz.notik.ui.common

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.util.Log
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File
import java.io.FileOutputStream

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebView(
    content: State<String>,
    save: Boolean = false,
    modifier: Modifier = Modifier,
    baseUrl: String = "file:///android_asset/",
    onSaved: (String)->Unit = {},
    onInterceptLink: (WebResourceRequest)->Boolean,
) {

    val ctx = LocalContext.current

    AndroidView(factory = {
        android.webkit.WebView(it).apply {
            isClickable = false
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            settings.apply {
                javaScriptEnabled = true
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                webViewClient.apply {
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            return onInterceptLink(request ?: return true)
                        }
                    }
                }
            }
            android.webkit.WebView.enableSlowWholeDocumentDraw()
        }
    }, modifier = modifier, update = {
        it.loadDataWithBaseURL(baseUrl, content.value, "text/html", "utf-8", baseUrl)

        if(save){
            Log.i("NOTIK", "Saving as image...")
            val bitm = Bitmap.createBitmap(it.width, it.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitm)
            it.draw(canvas)
            val out = File(ctx.getExternalFilesDir(null), "doc.png")
            // Should probably try catch here
            FileOutputStream(out).apply {
                bitm.compress(Bitmap.CompressFormat.PNG, 100, this@apply)
                close()
            }
            onSaved(out.absolutePath)
        }
    })
}