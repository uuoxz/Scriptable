package dev.scriptable.android

import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.util.Base64
import java.nio.ByteBuffer
import org.json.JSONObject
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.widget.ImageView
import android.widget.VideoView
import android.widget.MediaController
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.*

/** Preview user-selected media locally; this is not a new AppWidget content type. */
@Composable internal fun MediaPreviewPicker(active:Boolean,english:Boolean){
    fun tr(ru:String,en:String)=if(english)en else ru
    val context=LocalContext.current
    var uri by remember{mutableStateOf<Uri?>(null)}
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){if(it!=null)uri=it}
    OutlinedButton(onClick={picker.launch(arrayOf("video/*","image/*","text/html","application/xhtml+xml"))},modifier=Modifier.fillMaxWidth()){
        Text(tr("Предпросмотр медиа / HTML","Preview media / HTML"))
    }
    uri?.let{selected->
        key(selected){
            val mime=remember(selected){runCatching{context.contentResolver.getType(selected).orEmpty().lowercase(java.util.Locale.ROOT)}.getOrDefault("")}
            Text(tr("Медиа в приложении (не виджет лаунчера)","In-app media (not a launcher widget)"),style=MaterialTheme.typography.labelMedium)
            when{
                mime.startsWith("video/")->VideoMediaPreview(selected,active,english)
                mime=="text/html"||mime=="application/xhtml+xml"||mime=="image/svg+xml"->HtmlMediaPreview(selected,active,english)
                mime.startsWith("image/")->ImageMediaPreview(selected,active,english)
                else->Text(tr("Неизвестный тип файла: ","Unknown file type: ")+mime,color=MaterialTheme.colorScheme.error)
            }
            TextButton(onClick={uri=null}){Text(tr("Закрыть медиа","Close media"))}
        }
    }
}
@Composable private fun VideoMediaPreview(uri:Uri,active:Boolean,english:Boolean){
    val context=LocalContext.current
    var failure by remember{mutableStateOf(false)}
    var prepared by remember{mutableStateOf(false)}
    var position by remember{mutableIntStateOf(0)}
    val latestActive by rememberUpdatedState(active)
    val view=remember(uri){VideoView(context).apply{
        val controller=MediaController(context);controller.setAnchorView(this);setMediaController(controller)
        setOnPreparedListener{player->player.isLooping=true;prepared=true;if(position>0)seekTo(position);if(latestActive)start()}
        setOnErrorListener{_,_,_->failure=true;true}
        setVideoURI(uri)
    }}
    DisposableEffect(view){onDispose{view.stopPlayback()}}
    LaunchedEffect(active,prepared){if(prepared){if(active){if(position>0)view.seekTo(position);view.start()}else{position=view.currentPosition;view.pause()}}}
    AndroidView(factory={view},modifier=Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(20.dp)))
    if(failure)Text(if(english)"Cannot play this video (unsupported codec or unavailable file)." else "Не удалось воспроизвести видео (кодек или файл недоступен).",color=MaterialTheme.colorScheme.error)
}
@Composable private fun ImageMediaPreview(uri:Uri,active:Boolean,english:Boolean){
    val context=LocalContext.current
    var drawable by remember(uri){mutableStateOf<Drawable?>(null)}
    var failure by remember(uri){mutableStateOf<String?>(null)}
    LaunchedEffect(uri){
        try{drawable=withContext(Dispatchers.IO){
            val dm=context.resources.displayMetrics
            if(Build.VERSION.SDK_INT>=28){
                ImageDecoder.decodeDrawable(ImageDecoder.createSource(context.contentResolver,uri)){decoder,info,_->
                    val size=info.size;val ratio=minOf(1.0,dm.widthPixels.toDouble()/size.width,dm.heightPixels.toDouble()/size.height)
                    decoder.setTargetSize((size.width*ratio).toInt().coerceAtLeast(1),(size.height*ratio).toInt().coerceAtLeast(1))
                }
            }else{
                val options=BitmapFactory.Options().apply{inJustDecodeBounds=true}
                context.contentResolver.openInputStream(uri)?.use{BitmapFactory.decodeStream(it,null,options)}
                options.inSampleSize=1
                while(options.outWidth/options.inSampleSize>dm.widthPixels||options.outHeight/options.inSampleSize>dm.heightPixels)options.inSampleSize*=2
                options.inJustDecodeBounds=false
                val b=context.contentResolver.openInputStream(uri)?.use{BitmapFactory.decodeStream(it,null,options)}?:error("Cannot decode image")
                android.graphics.drawable.BitmapDrawable(context.resources,b)
            }
        }}catch(e:CancellationException){throw e}catch(e:Exception){failure=e.message?:e.toString()}catch(e:OutOfMemoryError){failure="Not enough memory for image preview"}
    }
    val d=drawable
    if(d!=null){
        AndroidView(factory={ImageView(it).apply{scaleType=ImageView.ScaleType.FIT_CENTER}},update={it.setImageDrawable(d)},modifier=Modifier.fillMaxWidth().height(240.dp))
        if(Build.VERSION.SDK_INT>=28&&d is AnimatedImageDrawable){DisposableEffect(d,active){if(active)d.start()else d.stop();onDispose{d.stop()}}}
        if(Build.VERSION.SDK_INT<28)Text(if(english)"Animated image playback needs Android 9+." else "Для анимации изображений нужен Android 9+.",style=MaterialTheme.typography.bodySmall)
    }else if(failure==null)CircularProgressIndicator()
    failure?.let{Text(it,color=MaterialTheme.colorScheme.error)}
}
@Composable private fun HtmlMediaPreview(uri:Uri,active:Boolean,english:Boolean){
    val context=LocalContext.current
    var source by remember(uri){mutableStateOf<String?>(null)}
    var failure by remember(uri){mutableStateOf<String?>(null)}
    LaunchedEffect(uri){try{source=withContext(Dispatchers.IO){context.contentResolver.openInputStream(uri)?.bufferedReader()?.use{it.readText()}?:error("Cannot open HTML")}}catch(e:CancellationException){throw e}catch(e:Exception){failure=e.message?:e.toString()}catch(e:OutOfMemoryError){failure="Not enough memory for HTML preview"}}
    val html=source
    if(html!=null)HtmlContentPreview(html,active,english)else if(failure==null)CircularProgressIndicator()
    failure?.let{Text(it,color=MaterialTheme.colorScheme.error)}
}
@Composable internal fun HtmlContentPreview(html:String,active:Boolean,english:Boolean){
    val context=LocalContext.current
    val view=remember(html){WebView(context).apply{
        webViewClient=object:WebViewClient(){override fun shouldOverrideUrlLoading(view:WebView,request:WebResourceRequest)=true}
        settings.javaScriptEnabled=true;settings.allowFileAccess=false;settings.allowContentAccess=false;settings.blockNetworkLoads=true
        settings.mediaPlaybackRequiresUserGesture=true
        loadDataWithBaseURL(null,html,"text/html","UTF-8",null)
    }}
    DisposableEffect(view){onDispose{view.stopLoading();view.destroy()}}
    LaunchedEffect(view,active){if(active)view.onResume()else view.onPause()}
    key(view){AndroidView(factory={view},modifier=Modifier.fillMaxWidth().height(280.dp).clip(RoundedCornerShape(20.dp)))}
    Text(if(english)"Offline, self-contained HTML/SVG. No native bridge." else "Автономный HTML/SVG. Без сети и системного моста.",style=MaterialTheme.typography.bodySmall)
}

/** Typed QuickLook events: never attempt to decode ordinary text as base64. */
@Composable internal fun QuickLookPreview(event:JSONObject,active:Boolean){
    val value=event.opt("value")
    if(event.optString("format")!="image"){
        Text(value?.toString().orEmpty(),fontFamily=androidx.compose.ui.text.font.FontFamily.Monospace);return
    }
    val context=LocalContext.current
    var drawable by remember(event){mutableStateOf<Drawable?>(null)}
    var failure by remember(event){mutableStateOf<String?>(null)}
    LaunchedEffect(event){try{drawable=withContext(Dispatchers.Default){
        val raw=if(value is JSONObject)value.optString("base64") else value?.toString().orEmpty()
        val bytes=Base64.decode(raw.substringAfter("base64,",raw),Base64.DEFAULT)
        val dm=context.resources.displayMetrics
        if(Build.VERSION.SDK_INT>=28)ImageDecoder.decodeDrawable(ImageDecoder.createSource(ByteBuffer.wrap(bytes))){decoder,info,_->
            val size=info.size;val ratio=minOf(1.0,dm.widthPixels.toDouble()/size.width,dm.heightPixels.toDouble()/size.height)
            decoder.setTargetSize((size.width*ratio).toInt().coerceAtLeast(1),(size.height*ratio).toInt().coerceAtLeast(1))
        }else{
            val options=BitmapFactory.Options().apply{inJustDecodeBounds=true};BitmapFactory.decodeByteArray(bytes,0,bytes.size,options);options.inSampleSize=1
            while(options.outWidth/options.inSampleSize>dm.widthPixels||options.outHeight/options.inSampleSize>dm.heightPixels)options.inSampleSize*=2
            options.inJustDecodeBounds=false
            BitmapDrawable(context.resources,BitmapFactory.decodeByteArray(bytes,0,bytes.size,options)?:error("Cannot decode image"))
        }
    }}catch(e:CancellationException){throw e}catch(e:Exception){failure=e.message?:e.toString()}catch(e:OutOfMemoryError){failure="Not enough memory for image preview"}}
    val d=drawable
    if(d!=null){
        AndroidView(factory={ImageView(it).apply{scaleType=ImageView.ScaleType.FIT_CENTER}},update={it.setImageDrawable(d)},modifier=Modifier.fillMaxWidth().height(280.dp))
        if(Build.VERSION.SDK_INT>=28&&d is AnimatedImageDrawable){DisposableEffect(d,active){if(active)d.start()else d.stop();onDispose{d.stop()}}}
    }else if(failure==null)CircularProgressIndicator()
    failure?.let{Text(it,color=MaterialTheme.colorScheme.error)}
}
