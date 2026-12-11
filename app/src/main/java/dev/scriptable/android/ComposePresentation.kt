@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package dev.scriptable.android

import android.app.Activity
import android.app.Dialog
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import org.json.JSONObject

/** Material chrome surrounding script-owned WebView and legacy native table content. */
object ComposePresentation {
    @JvmStatic fun mount(activity:Activity, dialog:Dialog, content:View, fullscreen:Boolean, settings:JSONObject) {
        val owner=activity as? ComponentActivity ?: throw IllegalArgumentException("ComponentActivity required")
        val root=ComposeView(activity).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent { StudioTheme(settings) {
                val english=settings.optString("language")=="en"
                Surface(shape=if(fullscreen)RoundedCornerShape(0.dp)else RoundedCornerShape(topStart=28.dp,topEnd=28.dp),modifier=Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize()) {
                        TopAppBar(title={Text(if(content is android.webkit.WebView)"WebView" else if(english)"Presentation" else "Просмотр")},actions={FilledTonalButton(onClick={dialog.dismiss()},modifier=Modifier.padding(end=12.dp)){Text(if(english)"Done" else "Готово")}})
                        AndroidView(factory={ (content.parent as? ViewGroup)?.removeView(content);content },modifier=Modifier.weight(1f).fillMaxWidth())
                    }
                }
            } }
        }
        dialog.setContentView(root)
    }
}
