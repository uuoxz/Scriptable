@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package dev.scriptable.android

import android.graphics.Bitmap
import android.os.SystemClock
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import org.json.JSONObject

/** Local playback: no AppWidget registration, overlay permission or launcher IPC. */
@Composable internal fun WidgetPreview(tree:JSONObject,family:String,active:Boolean,english:Boolean){
    fun tr(ru:String,en:String)=if(english)en else ru
    val context=LocalContext.current
    val spec=tree.optJSONObject("homeAnimation")
    val widthDp=if(family=="small")160 else 320
    val heightDp=if(family=="large")320 else 160
    var paused by remember(tree,family){mutableStateOf(false)}
    var restart by remember(tree,family){mutableIntStateOf(0)}
    var bitmap by remember(tree,family){mutableStateOf<Bitmap?>(null)}
    var failure by remember(tree,family){mutableStateOf<String?>(null)}
    var info by remember(tree,family){mutableStateOf("")}
    var index by remember(tree,family,restart){mutableIntStateOf(0)}
    val density=LocalDensity.current.density
    val playing=active&&!paused
    LaunchedEffect(tree,family,restart,playing,density){
        failure=null
        if(!active)return@LaunchedEffect
        if(spec==null){
            try{bitmap=withContext(Dispatchers.Default){WidgetRenderer.render(tree,widthDp,heightDp,density).bitmap}}
            catch(e:CancellationException){throw e}catch(e:Exception){failure=e.message?:e.toString()}catch(e:OutOfMemoryError){failure="Not enough memory for widget preview"}
            return@LaunchedEffect
        }
        if(!playing&&bitmap!=null&&index!=0)return@LaunchedEffect
        try{
            val renderer=withContext(Dispatchers.Default){HomeWidgetAnimation.FrameRenderer(spec)}
            val hz=HomeWidgetAnimation.displayInfo(context).optDouble("refreshRate",60.0)
            val base=HomeAnimationModel.interval(renderer.requestedFps,hz)
            val timed=renderer.mode=="matrix"||renderer.mode=="frames"
            val desired=HomeAnimationModel.desiredFrames(renderer.requestedCount,renderer.speed,timed)
            val count=if(renderer.mode=="frames")minOf(renderer.requestedCount,desired)else desired
            val interval=HomeAnimationModel.playbackInterval(base,renderer.requestedCount,count,if(timed)renderer.speed else 1.0,hz)
            val vm=Runtime.getRuntime()
            val available=vm.maxMemory()-(vm.totalMemory()-vm.freeMemory())
            if(available<64L*1024)throw IllegalStateException("Not enough memory for widget preview")
            // Size one frame, not the entire animation. Keep room for decoding and display.
            val dimensions=HomeAnimationModel.size((widthDp*density).toInt(),(heightDp*density).toInt(),2,available/8,renderer.bpp,renderer.side)
            val w=dimensions[0];val h=dimensions[1]
            info="${w} × ${h} · ${count} ${tr("кадров","frames")} · ${String.format(java.util.Locale.ROOT,"%.1f",1000.0/interval)} FPS ${tr("(цель)","(target)")}" 
            val cache=object:LruCache<Int,Bitmap>((available/16).coerceIn(4096L,24L*1024*1024).toInt()){
                override fun sizeOf(key:Int,value:Bitmap)=value.allocationByteCount
            }
            // Stateful effects restart when resuming; Matrix and custom images resume at the selected frame.
            if(!timed)index=0
            try{
                do{
                    ensureActive()
                    val started=SystemClock.uptimeMillis()
                    val i=index.coerceIn(0,count-1)
                    bitmap=withContext(Dispatchers.Default){
                        if(renderer.mode=="frames")cache.get(i)?:renderer.render(w,h,i,count,interval).also{cache.put(i,it)}
                        else renderer.render(w,h,i,count,interval)
                    }
                    if(!playing)break
                    delay((interval.toLong()-(SystemClock.uptimeMillis()-started)).coerceAtLeast(1L))
                    index=if(i==count-1)0 else i+1
                }while(isActive)
            }finally{cache.evictAll()}
        }catch(e:CancellationException){throw e}catch(e:Exception){failure=e.message?:e.toString()}catch(e:OutOfMemoryError){failure="Not enough memory for widget preview"}
    }
    Surface(shape=RoundedCornerShape(24.dp),color=MaterialTheme.colorScheme.surfaceContainerHigh,modifier=Modifier.fillMaxWidth()){
        Box(Modifier.fillMaxWidth().padding(12.dp).aspectRatio(widthDp.toFloat()/heightDp),contentAlignment=Alignment.Center){
            val frame=bitmap
            if(frame!=null)Image(frame.asImageBitmap(),tr("Виджет","Widget"),Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp)),contentScale=ContentScale.Fit)
            else if(failure==null)CircularProgressIndicator()
            failure?.let{Surface(shape=RoundedCornerShape(16.dp),color=MaterialTheme.colorScheme.errorContainer){Text(it,Modifier.padding(12.dp),color=MaterialTheme.colorScheme.onErrorContainer)}}
        }
    }
    if(spec!=null){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            FilledTonalButton(onClick={paused=!paused}){Icon(if(paused)Icons.Rounded.PlayArrow else Icons.Rounded.Pause,null);Spacer(Modifier.width(6.dp));Text(if(paused)tr("Играть","Play")else tr("Пауза","Pause"))}
            OutlinedButton(onClick={bitmap=null;restart++}){Icon(Icons.Rounded.Refresh,null);Spacer(Modifier.width(6.dp));Text(tr("Сначала","Restart"))}
        }
        Text(info,style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text(tr("Локальный предпросмотр. Разрешение и частота в лаунчере могут отличаться.","Local preview. Launcher resolution and frame rate may differ."),style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
