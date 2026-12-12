@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package dev.scriptable.android

import android.os.Build
import android.content.Context
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.util.UUID

internal fun obj(vararg pairs: Pair<String, Any?>) = JSONObject().apply { pairs.forEach { (k,v) -> put(k,v ?: JSONObject.NULL) } }
internal fun JSONArray?.objects(): List<JSONObject> = if(this==null) emptyList() else (0 until length()).mapNotNull { optJSONObject(it) }
internal fun JSONObject.copyJson() = JSONObject(toString())
internal fun colorOf(s:String, fallback:Color=Color(0xFF6750A4)):Color = runCatching { Color(android.graphics.Color.parseColor(s)) }.getOrDefault(fallback)
private fun hex(c:Color) = String.format(java.util.Locale.ROOT,"#%06X",c.toArgb() and 0xffffff)
private const val HTML_PREFIX = "// Scriptable HTML Studio v1\nconst html = "
private const val HTML_SUFFIX = ";\nconst view = new WebView();\nview.mediaAutoplay = true;\nawait view.loadHTML(html);\ntry { await view.present(); } finally { await view.close(); }\n"
private fun encodeHtml(s:String) = HTML_PREFIX+JSONObject.quote(s)+HTML_SUFFIX
private fun htmlSource(s:String):String? = if(s.startsWith(HTML_PREFIX)&&s.endsWith(HTML_SUFFIX)) runCatching { JSONTokener(s.substring(HTML_PREFIX.length,s.length-HTML_SUFFIX.length)).nextValue() as? String }.getOrNull() else null
private val palettes = listOf("#6750A4","#006A60","#435CBA","#A34B79","#9C4600","#476A30","#A32A40","#795C00","#52636F","#00769A","#713B99","#006D40")
private val glyphs:Map<String,ImageVector> = mapOf("code" to Icons.Rounded.Code,"terminal" to Icons.Rounded.Terminal,"spark" to Icons.Rounded.AutoAwesome,"widget" to Icons.Rounded.Widgets,"clock" to Icons.Rounded.Schedule,"book" to Icons.Rounded.MenuBook,"globe" to Icons.Rounded.Language,"image" to Icons.Rounded.Image,"music" to Icons.Rounded.MusicNote,"play" to Icons.Rounded.PlayArrow,"heart" to Icons.Rounded.Favorite,"star" to Icons.Rounded.Star,"folder" to Icons.Rounded.Folder,"cloud" to Icons.Rounded.Cloud,"settings" to Icons.Rounded.Settings,"game" to Icons.Rounded.SportsEsports,"palette" to Icons.Rounded.Palette,"bolt" to Icons.Rounded.Bolt,"calendar" to Icons.Rounded.CalendarMonth,"lock" to Icons.Rounded.Lock,"video" to Icons.Rounded.Videocam,"motion" to Icons.Rounded.Animation,"device" to Icons.Rounded.PhoneAndroid,"html" to Icons.Rounded.Html,"search" to Icons.Rounded.Search,"grid" to Icons.Rounded.GridView,"check" to Icons.Rounded.Check,"bell" to Icons.Rounded.Notifications,"edit" to Icons.Rounded.Edit,"chart" to Icons.Rounded.BarChart,"wallet" to Icons.Rounded.AccountBalanceWallet,"camera" to Icons.Rounded.CameraAlt,"map" to Icons.Rounded.Map,"chat" to Icons.Rounded.Chat,"wifi" to Icons.Rounded.Wifi,"alarm" to Icons.Rounded.Alarm,"rocket" to Icons.Rounded.RocketLaunch,"data" to Icons.Rounded.DataObject,"wand" to Icons.Rounded.AutoFixHigh,"explore" to Icons.Rounded.Explore,"science" to Icons.Rounded.Science,"memory" to Icons.Rounded.Memory,"dashboard" to Icons.Rounded.Dashboard,"shield" to Icons.Rounded.Shield,"headphones" to Icons.Rounded.Headphones,"download" to Icons.Rounded.Download,"light" to Icons.Rounded.LightMode,"night" to Icons.Rounded.DarkMode,"brush" to Icons.Rounded.Brush,"build" to Icons.Rounded.Build,"speed" to Icons.Rounded.Speed,"link" to Icons.Rounded.Link)

@Composable internal fun StudioTheme(settings:JSONObject, revision:Int=0, content:@Composable ()->Unit) {
    val context=LocalContext.current
    val mode=settings.optString("theme","auto")
    val dark=mode=="dark"||mode=="amoled"||(mode=="auto"&&isSystemInDarkTheme())
    val seed=colorOf(settings.optString("accent","#6750A4"))
    val scheme=remember(settings,revision,dark) {
        if(settings.optBoolean("monet",true)&&Build.VERSION.SDK_INT>=31) {
            if(dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            val base=if(dark) darkColorScheme() else lightColorScheme()
            val p=lerp(seed,if(dark) Color.White else Color.Black,if(dark) .48f else .20f)
            val container=lerp(seed,if(dark) Color.Black else Color.White,if(dark) .65f else .80f)
            fun on(c:Color)=if(c.luminance()>.42f) Color(0xFF151515) else Color.White
            val surface=lerp(seed,if(dark) Color(0xFF141218) else Color(0xFFFFFBFF),.94f)
            base.copy(primary=p,onPrimary=on(p),primaryContainer=container,onPrimaryContainer=on(container),secondary=p, onSecondary=on(p),secondaryContainer=container,onSecondaryContainer=on(container),tertiary=p,onTertiary=on(p),tertiaryContainer=container,onTertiaryContainer=on(container),surface=surface,background=surface,surfaceContainer=lerp(surface,seed,.09f),surfaceContainerLow=lerp(surface,seed,.05f),surfaceContainerHigh=lerp(surface,seed,.14f),surfaceContainerHighest=lerp(surface,seed,.18f),surfaceContainerLowest=surface)
        }.let { if(mode=="amoled") it.copy(background=Color.Black,surface=Color.Black,surfaceContainerLowest=Color.Black,surfaceContainerLow=Color(0xFF111111),surfaceContainer=Color(0xFF161616),surfaceContainerHigh=Color(0xFF1C1C1C),surfaceContainerHighest=Color(0xFF242424)) else it }
    }
    MaterialExpressiveTheme(colorScheme=scheme,motionScheme=MotionScheme.expressive(),content=content)
}

class ComposeStudio(private val activity:MainActivity, private val repo:ScriptRepository) {
    private var scripts by mutableStateOf<List<JSONObject>>(emptyList())
    private var settings by mutableStateOf(JSONObject())
    private var examples by mutableStateOf<List<JSONObject>>(emptyList())
    private var docs by mutableStateOf<List<JSONObject>>(emptyList())
    private var screen by mutableStateOf("scripts")
    private var fileDirty=false
    private var filePicker by mutableStateOf(false)
    private var fileStart by mutableStateOf("")
    private var fileReturn by mutableStateOf("scripts")
    private var fileSession by mutableIntStateOf(0)
    private var cloudBusy by mutableStateOf(false)
    private var cloudStatus by mutableStateOf(JSONObject())
    private var current by mutableStateOf<JSONObject?>(null)
    private var draft by mutableStateOf("")
    private var html by mutableStateOf(false)
    private var selection by mutableStateOf(TextRange.Zero)
    private var composition by mutableStateOf<TextRange?>(null)
    private var appActive by mutableStateOf(true)
    private val installedVersion by lazy { runCatching { activity.packageManager.getPackageInfo(activity.packageName,0).versionName }.getOrNull().orEmpty() }
    private var ready by mutableStateOf(false)
    private var revision by mutableIntStateOf(0)
    private var runState by mutableStateOf("idle")
    private var logs by mutableStateOf<List<String>>(emptyList())
    private var preview by mutableStateOf<JSONObject?>(null)
    private var tree by mutableStateOf<JSONObject?>(null)
    private var treeFamily by mutableStateOf("medium")
    private var message by mutableStateOf<String?>(null)
    private var properties by mutableStateOf(false)
    private var newScript by mutableStateOf(false)
    private var deleteConfirm by mutableStateOf(false)
    private var chooser by mutableStateOf("")
    private var welcome by mutableStateOf(-1)
    private var alert by mutableStateOf<Pair<String,JSONObject>?>(null)
    private val alerts=ArrayDeque<Pair<String,JSONObject>>()
    private val replies=mutableMapOf<String,(Any?)->Unit>()
    private var pendingRun=false
    private var intentArgs=false
    private var refreshToken by mutableIntStateOf(0)
    private fun tr(ru:String,en:String)=if(settings.optString("language","ru")=="en") en else ru
    private fun error(e:Throwable){ message=e.message?:e.toString() }
    init {
        try { settings=repo.settings(); refresh(); examples=asset("examples.json")+asset("ios-examples.json"); docs=asset("docs.json"); readCloudStatus(); if(!settings.optBoolean("welcome21",false))welcome=0 } catch(e:Exception){error(e)}
    }
    private fun asset(name:String)=JSONArray(activity.assets.open(name).bufferedReader().use{it.readText()}).objects()
    private fun refresh(){try{scripts=repo.list().objects()}catch(e:Exception){error(e)}}
    private fun set(vararg changes:Pair<String,Any?>){try{settings=repo.setSettings(obj(*changes))}catch(e:Exception){error(e)}}
    private fun save():Boolean {
        val item=current?:return true
        val code=if(html)encodeHtml(draft) else draft
        if(code==item.optString("code"))return true
        return try { current=repo.save(item.copyJson().put("code",code)); refresh(); true }catch(e:Exception){error(e);false}
    }
    private fun open(item:JSONObject, fromIntent:Boolean=false):Boolean {
        if(!save())return false
        if(runState=="running"){message=tr("Сначала остановите скрипт","Stop the running script first");return false}
        current=item.copyJson(); val source=htmlSource(item.optString("code"));html=source!=null;draft=source?:item.optString("code");selection=TextRange.Zero;composition=null;screen="editor";logs=emptyList();tree=null;preview=null;runState="idle";intentArgs=fromIntent;return true
    }
    private fun navigate(value:String){if(screen=="files"&&value!="files"&&fileDirty){message=tr("Сохраните файл или отмените изменения перед выходом","Save or discard file changes before leaving");return};if(runState=="running"&&value!="editor"){message=tr("Остановите или завершите скрипт перед выходом из редактора","Stop or finish the script before leaving the editor");return};if(save()){screen=value;refresh()}}
    private fun run(){if(!ready){message=tr("Движок загружается","Runtime is loading");return};if(!save()||runState=="running")return;val item=current?:return;if(!intentArgs)activity.composeResetArgs();intentArgs=false;logs=emptyList();preview=null;tree=null;runState="running";activity.composeRun(item)}
    private fun call(action:String,payload:JSONObject=JSONObject(),onReply:(Any?)->Unit={}){if(!ready){message=tr("Движок загружается","Runtime is loading");return};val id=UUID.randomUUID().toString();replies[id]=onReply;activity.composeCall(action,payload,id)}
    fun ready(){ready=true;if(pendingRun){pendingRun=false;run()}}
    fun onResume(){appActive=true;revision++;refreshToken++;readCloudStatus()}
    private fun readCloudStatus(){runCatching{NativeCloudFolder.status(activity)}.onSuccess{cloudStatus=it}}
    private fun openFiles(picker:Boolean=false,start:String="",returnTo:String="scripts"){if(fileDirty)return; if(!save())return;filePicker=picker;fileStart=start;fileReturn=returnTo;fileSession++;screen="files";chooser=""}
    private fun cloudAction(action:String){if(cloudBusy)return;cloudBusy=true;call(action){v->cloudBusy=false;readCloudStatus();refreshToken++;if(v is JSONObject)message=tr("Облачная папка обновлена","Cloud folder updated")};if(!ready)cloudBusy=false}
    fun onPause(){appActive=false;save()}
    fun openFromIntent(id:String,run:Boolean,propertiesRequested:Boolean){try{if(open(repo.find(id),true)){welcome=-1;properties=propertiesRequested;newScript=false;if(run){if(ready)run()else pendingRun=true}}}catch(e:Exception){error(e)}}
    fun scriptAlert(id:String,payload:JSONObject){if(alert==null)alert=id to payload else alerts.addLast(id to payload)}
    fun cancelAlert(id:String){alerts.removeAll{it.first==id};if(alert?.first==id)alert=alerts.removeFirstOrNull()}
    private fun answer(index:Int,values:List<String>){val a=alert?:return;alert=alerts.removeFirstOrNull();activity.composeAlertResult(a.first,obj("index" to index,"values" to JSONArray(values)))}
    fun event(raw:String){try{val e=JSONObject(raw);when(e.optString("type")){
        "state"->{runState=e.optString("status");if(runState!="running"){val old=current;val original=old?.optString("code");val draftCode=if(html)encodeHtml(draft)else draft;refresh();if(old!=null&&original==draftCode){val updated=scripts.firstOrNull{it.optString("id")==old.optString("id")};if(updated==null){current=null;screen="scripts";draft="";selection=TextRange.Zero}else if(updated.optString("code")!=original){current=updated;val source=htmlSource(updated.optString("code"));html=source!=null;draft=source?:updated.optString("code");selection=TextRange.Zero;composition=null}}};if(e.has("message"))logs=(logs+e.optString("message")).takeLast(500)}
        "log"->logs=(logs+"[${e.optString("level")}] ${e.optString("text")}").takeLast(500)
        "widget"->{tree=e.optJSONObject("tree");treeFamily=e.optString("family","medium")}
        "preview"->preview=e
        "error"->{runState="error";logs=(logs+e.optString("message")).takeLast(500)}
        "reply"->{val cb=replies.remove(e.optString("token"));if(e.optBoolean("ok"))cb?.invoke(e.opt("value"))else {cloudBusy=false;readCloudStatus();message=e.optString("message")}}
    }}catch(e:Exception){error(e)}}
    fun createView():View = ComposeView(activity).apply { setContent { StudioTheme(settings,revision){ App() } } }

    @Composable private fun App(){
        val scheme=MaterialTheme.colorScheme
        val dark=scheme.background.luminance()<.5f
        LaunchedEffect(scheme.background,dark,revision) { activity.composeSystemBars(scheme.background.toArgb(), dark) }
        LaunchedEffect(draft,current?.optString("id")){if(current!=null){delay(1100);save()}}
        BackHandler(screen!="scripts"||welcome>=0){if(welcome>0)welcome-- else if(welcome==0)finishWelcome() else if(screen=="files")navigate(fileReturn) else navigate("scripts")}
        val tabs=listOf(Triple("scripts",tr("Скрипты","Scripts"),Icons.Rounded.Code),Triple("widgets",tr("Виджеты","Widgets"),Icons.Rounded.Widgets),Triple("examples",tr("Примеры","Examples"),Icons.Rounded.AutoAwesome),Triple("api","API",Icons.Rounded.MenuBook),Triple("settings",tr("Настройки","Settings"),Icons.Rounded.Settings))
        Scaffold(modifier=Modifier.fillMaxSize().background(scheme.background).safeDrawingPadding().imePadding(),containerColor=scheme.background,contentWindowInsets=WindowInsets(0,0,0,0),topBar={if(welcome<0)TopAppBar(windowInsets=WindowInsets(0,0,0,0),title={Text(if(screen=="editor")current?.optString("name").orEmpty() else if(screen=="files")tr("Файлы","Files") else "Scriptable",maxLines=1,overflow=TextOverflow.Ellipsis)},navigationIcon={if(screen=="editor"||screen=="files")IconButton(onClick={navigate(if(screen=="files")fileReturn else "scripts")}){Icon(Icons.Rounded.ArrowBack,tr("Назад","Back"))}},actions={if(screen=="editor"){IconButton(onClick={if(save()){properties=true;newScript=false}}){Icon(Icons.Rounded.Tune,tr("Свойства","Properties"))};IconButton(onClick={if(runState=="running")activity.composeStop()else run()}){Icon(if(runState=="running")Icons.Rounded.Stop else Icons.Rounded.PlayArrow,tr("Запуск / остановка","Run / stop"))}}else if(screen=="scripts")IconButton(onClick={openFiles(picker=true)}){Icon(Icons.Rounded.FileDownload,tr("Загрузить файл","Load file"))}})},bottomBar={if(screen!="editor"&&screen!="files"&&welcome<0)NavigationBar(windowInsets=WindowInsets(0,0,0,0)){tabs.forEach{(id,label,icon)->NavigationBarItem(selected=(screen==id),onClick={navigate(id)},icon={val scale by animateFloatAsState(if(screen==id)1.14f else 1f,animationSpec=if(settings.optBoolean("motion",true))MotionScheme.expressive().fastSpatialSpec()else snap(),label="navigation icon");Icon(icon,null,Modifier.scale(scale))},label={Text(label,maxLines=1,fontSize=10.sp)})}}},floatingActionButton={if(screen=="scripts"&&welcome<0)ExtendedFloatingActionButton(onClick={newScript=true;properties=true},icon={Icon(Icons.Rounded.Add,null)},text={Text(tr("Создать","Create"))})}){padding->
            Box(Modifier.fillMaxSize().padding(padding)){
                val page=if(welcome>=0)"welcome" else screen
                AnimatedContent(targetState=page,transitionSpec={if(settings.optBoolean("motion",true)) (fadeIn(MotionScheme.expressive().defaultEffectsSpec())+slideInHorizontally(MotionScheme.expressive().defaultSpatialSpec()){it/12}) togetherWith fadeOut(MotionScheme.expressive().fastEffectsSpec()) else EnterTransition.None togetherWith ExitTransition.None},label="screen"){p->when(p){"scripts"->Scripts();"widgets"->Widgets();"examples"->Examples();"files"->key(fileSession){FileCatalog(repo,refreshToken,settings.optString("language")=="en",settings.optBoolean("motion",true),fileStart,filePicker,{importScript()},{filePicker=false},{fileDirty=it},{name,code,isHtml->fileDirty=false;addExample(name,if(isHtml)encodeHtml(code)else code)})};"api"->Docs();"settings"->Settings();"editor"->Editor();"welcome"->Welcome()}}
            }
        }
        if(properties)Properties()
        if(deleteConfirm)AlertDialog(onDismissRequest={deleteConfirm=false},title={Text(tr("Удалить скрипт?","Delete script?"))},text={Text(current?.optString("name").orEmpty())},confirmButton={TextButton(onClick={try{current?.let{repo.delete(it.optString("id"))};current=null;draft="";selection=TextRange.Zero;composition=null;deleteConfirm=false;screen="scripts";refresh()}catch(e:Exception){error(e)}}){Text(tr("Удалить","Delete"))}},dismissButton={TextButton(onClick={deleteConfirm=false}){Text(tr("Отмена","Cancel"))}})
        if(chooser.isNotEmpty())Chooser()
        alert?.let{(id,data)->key(id){ScriptAlert(data)}}
        message?.let{value->AlertDialog(onDismissRequest={message=null},title={Text("Scriptable")},text={Text(value)},confirmButton={TextButton(onClick={message=null}){Text("OK")}})}
    }
    @Composable private fun Heading(title:String,subtitle:String=""){Column(Modifier.padding(bottom=12.dp)){Text(title,style=MaterialTheme.typography.headlineLarge);if(subtitle.isNotEmpty())Text(subtitle,style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)}}
    @Composable private fun Search(value:String,change:(String)->Unit,label:String){OutlinedTextField(value,change,Modifier.fillMaxWidth(),placeholder={Text(label)},leadingIcon={Icon(Icons.Rounded.Search,null)},singleLine=true,shape=RoundedCornerShape(28.dp))}
    @Composable private fun Tile(title:String,detail:String,icon:ImageVector=Icons.Rounded.ChevronRight,tint:Color?=null,onClick:()->Unit){val interaction=remember{MutableInteractionSource()};val pressed by interaction.collectIsPressedAsState();val motion=settings.optBoolean("motion",true);val radius by animateDpAsState(if(pressed&&motion)16.dp else 24.dp,animationSpec=if(motion)MotionScheme.expressive().fastSpatialSpec()else snap(),label="tile shape");val scale by animateFloatAsState(if(pressed&&motion).98f else 1f,animationSpec=if(motion)MotionScheme.expressive().fastSpatialSpec()else snap(),label="tile press");Surface(onClick=onClick,interactionSource=interaction,shape=RoundedCornerShape(radius),color=MaterialTheme.colorScheme.surfaceContainerLow,modifier=Modifier.fillMaxWidth().scale(scale)){ListItem(headlineContent={Text(title)},supportingContent={if(detail.isNotEmpty())Text(detail,maxLines=3,overflow=TextOverflow.Ellipsis)},leadingContent={Surface(shape=RoundedCornerShape(17.dp),color=tint?:MaterialTheme.colorScheme.secondaryContainer){Box(Modifier.size(48.dp),contentAlignment=Alignment.Center){Icon(icon,null,tint=if(tint!=null){if(tint.luminance()>.45f)Color.Black else Color.White}else MaterialTheme.colorScheme.onSecondaryContainer)}}},trailingContent={Icon(Icons.Rounded.ChevronRight,null)},colors=ListItemDefaults.colors(containerColor=Color.Transparent))}}
    @Composable private fun Scripts(){var q by remember{mutableStateOf("")};var filter by remember{mutableStateOf("all")};var order by remember{mutableStateOf("recent")};val list=scripts.filter{it.optString("name").contains(q,true)&&(filter=="all"||(htmlSource(it.optString("code"))!=null)==(filter=="html"))}.let{if(order=="name")it.sortedBy{a->a.optString("name").lowercase()}else it.sortedByDescending{a->a.optLong("updatedAt")}}
        LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp,12.dp,20.dp,104.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
            item{Heading(tr("Мои скрипты","My scripts"),tr("Рабочее пространство JavaScript и HTML","JavaScript and HTML workspace"));Search(q,{q=it},tr("Поиск скриптов","Search scripts"));Row(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){listOf("all" to tr("Все","All"),"js" to "JS","html" to "HTML").forEach{(id,label)->FilterChip(selected=filter==id,onClick={filter=id},label={Text(label)})};Spacer(Modifier.weight(1f));IconButton(onClick={order=if(order=="name")"recent" else "name"}){Icon(Icons.Rounded.Sort,tr("Сортировка","Sort"))}}}
            if(list.isEmpty())item{Tile(tr("Создать первый скрипт","Create a script"),tr("Начните с JavaScript или HTML","Start with JavaScript or HTML"),Icons.Rounded.Add){newScript=true;properties=true}}
            items(list,key={it.optString("id")}){s->Tile(s.optString("name"),(if(htmlSource(s.optString("code"))!=null)"HTML" else "JavaScript"),glyphs[s.optString("icon")]?:Icons.Rounded.Code,colorOf(s.optString("color"))){open(s)}}
        }
    }
    @Composable private fun Examples(){var q by remember{mutableStateOf("")};LazyColumn(contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{Heading(tr("Библиотека","Library"),tr("Готовые примеры для ваших проектов","Ready-made script examples"));Search(q,{q=it},tr("Найти пример","Find an example"))};items(examples.filter{it.toString().contains(q,true)}){e->Tile(e.optString("name"),e.optString("description"),glyphs[e.optString("icon")]?:Icons.Rounded.AutoAwesome){addExample(e.optString("name"),e.optString("code"),e.optString("icon","code"),e.optString("color","#6750A4"))}}}}
    private fun addExample(name:String,code:String,icon:String="code",color:String="#6750A4"){try{if(save()){val s=repo.save(obj("name" to name,"code" to code,"icon" to icon,"color" to color));refresh();open(s)}}catch(e:Exception){error(e)}}
    @Composable private fun Docs(){var q by remember{mutableStateOf("")};var selected by remember{mutableStateOf<JSONObject?>(null)};LazyColumn(contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{Heading(tr("Справочник API","API reference"),"${docs.size} · Scriptable / Android");Search(q,{q=it},tr("Найти класс или метод","Find class or method"))};items(docs.filter{it.toString().contains(q,true)}){d->Tile(d.optString("name"),d.optString("description"),Icons.Rounded.MenuBook){selected=d}}};selected?.let{d->ModalBottomSheet(onDismissRequest={selected=null}){Column(Modifier.padding(24.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){Heading(d.optString("name"),d.optString("description"));Text(d.optString("detail"));Text(d.optJSONArray("members")?.let{a->(0 until a.length()).joinToString("\n"){a.optString(it)}}.orEmpty(),fontFamily=FontFamily.Monospace);Text(d.optString("limit"));Text(d.optString("code"),fontFamily=FontFamily.Monospace);Button(onClick={selected=null;addExample(d.optString("name"),d.optString("code"))}){Text(tr("Создать пример","Create example"))};Spacer(Modifier.height(24.dp))}}}}
    private fun insertCode(code:String){val a=selection.min.coerceIn(0,draft.length);val b=selection.max.coerceIn(a,draft.length);draft=draft.replaceRange(a,b,code);selection=TextRange(a+code.length);composition=null}
    @Composable private fun Editor(){val item=current?:return;var showConsole by remember(item.optString("id")){mutableStateOf(true)};var snippets by remember{mutableStateOf(false)};var menu by remember{mutableStateOf(false)};val scheme=MaterialTheme.colorScheme
        val motion=settings.optBoolean("motion",true)
        val focus=LocalFocusManager.current;val keyboard=LocalSoftwareKeyboardController.current
        val keyboardVisible=WindowInsets.ime.getBottom(LocalDensity.current)>0
        LaunchedEffect(keyboardVisible){showConsole=!keyboardVisible}
        Column(Modifier.fillMaxSize().padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){AssistChip(onClick={properties=true;newScript=false},label={Text(if(html)"HTML" else "JavaScript")},leadingIcon={Icon(if(html)Icons.Rounded.Html else Icons.Rounded.Code,null)});Spacer(Modifier.weight(1f));IconButton(onClick={snippets=true}){Icon(Icons.Rounded.AddCircleOutline,tr("Вставка кода","Snippets"))};IconButton(onClick={save()}){Icon(Icons.Rounded.Save,tr("Сохранить","Save"))};Box{IconButton(onClick={menu=true}){Icon(Icons.Rounded.MoreVert,tr("Меню","Menu"))};DropdownMenu(expanded=menu,onDismissRequest={menu=false}){DropdownMenuItem(text={Text(tr("Экспорт","Export"))},onClick={menu=false;export()});DropdownMenuItem(text={Text(tr("Предпросмотр медиа / HTML","Preview media / HTML"))},onClick={menu=false;focus.clearFocus();keyboard?.hide();chooser="media"});if(html)DropdownMenuItem(text={Text(tr("Предпросмотр HTML","HTML preview"))},onClick={menu=false;focus.clearFocus();keyboard?.hide();chooser="htmlPreview"});if(tree!=null)DropdownMenuItem(text={Text(tr("Предпросмотр виджета","Widget preview"))},onClick={menu=false;focus.clearFocus();keyboard?.hide();chooser="preview"});DropdownMenuItem(text={Text(tr("Добавить виджет","Pin widget"))},onClick={menu=false;if(save())pin(item.optString("id"))});DropdownMenuItem(text={Text(tr("Ярлык на экран","Pin shortcut"))},onClick={menu=false;if(save())call("shortcut.pin",obj("scriptId" to item.optString("id")))});DropdownMenuItem(text={Text(tr("Копировать скрипт","Duplicate"))},onClick={menu=false;addExample(item.optString("name")+" copy",if(html)encodeHtml(draft)else draft,item.optString("icon"),item.optString("color"))});DropdownMenuItem(text={Text(tr("Удалить","Delete"))},onClick={menu=false;deleteConfirm=true})}}}
            Surface(shape=RoundedCornerShape(24.dp),color=scheme.surfaceContainerLow,modifier=Modifier.weight(1f).fillMaxWidth()){
                BasicTextField(value=TextFieldValue(draft,selection,composition),onValueChange={draft=it.text;selection=it.selection;composition=it.composition},modifier=Modifier.fillMaxSize().padding(16.dp),textStyle=TextStyle(color=scheme.onSurface,fontFamily=FontFamily.Monospace,fontSize=settings.optInt("fontSize",14).coerceIn(10,24).sp,lineHeight=(settings.optInt("fontSize",14).coerceIn(10,24)*1.45).sp),cursorBrush=SolidColor(scheme.primary),decorationBox={inner->Box{if(draft.isEmpty())Text(tr("Введите код…","Enter code…"),color=scheme.onSurfaceVariant);inner()}})
            }
            if(!html&&settings.optBoolean("completion",true)&&selection.collapsed){
                val end=selection.end.coerceIn(0,draft.length)
                val prefix=draft.substring((end-64).coerceAtLeast(0),end).takeLastWhile{it.isLetterOrDigit()||it=='_'}
                val suggestions=if(prefix.length>=2)remember(prefix,docs){(docs.map{it.optString("name")}+listOf("console","const","await","function","return","async","Script")).distinct().filter{it.startsWith(prefix,true)&&it!=prefix}.take(5)}else emptyList()
                if(suggestions.isNotEmpty())Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)){suggestions.forEach{word->SuggestionChip(onClick={selection=TextRange(end-prefix.length,end);insertCode(word)},label={Text(word)})}}
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("Tab" to "  ","()" to "()","{}" to "{}","[]" to "[]",";" to ";","await" to "await ","log" to "console.log()").forEach{(label,code)->AssistChip(onClick={insertCode(code)},label={Text(label)})}}
            Row(verticalAlignment=Alignment.CenterVertically){Text("${draft.length} · ${when(runState){"running"->tr("выполняется","running");"done"->tr("готово","done");"error"->tr("ошибка","error");else->tr("ожидание","idle")}}",style=MaterialTheme.typography.labelMedium);Spacer(Modifier.weight(1f));TextButton(onClick={showConsole=!showConsole}){Text(tr("Консоль","Console"));val angle by animateFloatAsState(if(showConsole)0f else 180f,animationSpec=if(motion)MotionScheme.expressive().fastSpatialSpec()else snap(),label="console chevron");Icon(Icons.Rounded.ExpandMore,null,Modifier.rotate(angle))}}
            AnimatedVisibility(showConsole,enter=if(motion)fadeIn(MotionScheme.expressive().fastEffectsSpec())+expandVertically(MotionScheme.expressive().fastSpatialSpec())else EnterTransition.None,exit=if(motion)fadeOut(MotionScheme.expressive().fastEffectsSpec())+shrinkVertically(MotionScheme.expressive().fastSpatialSpec())else ExitTransition.None){Surface(shape=RoundedCornerShape(24.dp),color=scheme.surfaceContainer,modifier=Modifier.fillMaxWidth().heightIn(max=180.dp)){Column(Modifier.padding(14.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)){if(logs.isEmpty())Text(if(runState=="done")tr("Скрипт завершён без вывода в консоль","Script finished without console output")else tr("Вывод скрипта появится здесь","Script output appears here"),color=scheme.onSurfaceVariant);logs.forEach{Text(it,fontFamily=FontFamily.Monospace,fontSize=12.sp)};if(tree!=null)Button(onClick={focus.clearFocus();keyboard?.hide();chooser="preview"}){Text(tr("Предпросмотр виджета","Widget preview"))};if(preview!=null)TextButton(onClick={chooser="result"}){Text(tr("Результат","Result"))}}}}
            Row(Modifier.fillMaxWidth().padding(bottom=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){FilledTonalButton(onClick={if(save())pin(item.optString("id"))},modifier=Modifier.weight(1f)){Icon(Icons.Rounded.Widgets,null);Spacer(Modifier.width(8.dp));Text(tr("Виджет","Widget"))};Button(onClick={focus.clearFocus();keyboard?.hide();if(runState=="running")activity.composeStop()else run()},modifier=Modifier.weight(1f)){AnimatedContent(targetState=runState=="running",transitionSpec={if(motion)fadeIn(MotionScheme.expressive().fastEffectsSpec()) togetherWith fadeOut(MotionScheme.expressive().fastEffectsSpec())else EnterTransition.None togetherWith ExitTransition.None},label="run action"){running->Row(verticalAlignment=Alignment.CenterVertically){Icon(if(running)Icons.Rounded.Stop else Icons.Rounded.PlayArrow,null);Spacer(Modifier.width(8.dp));Text(if(running)tr("Стоп","Stop")else tr("Запуск","Run"))}}}}
        }
        if(snippets)ModalBottomSheet(onDismissRequest={snippets=false}){val list=if(html)listOf("HTML" to "\n<h1>Hello!</h1>\n","CSS" to "\n<style>body{background:#000;color:white}</style>\n","SVG" to "\n<svg viewBox=\"0 0 100 100\"><circle cx=\"50\" cy=\"50\" r=\"30\" fill=\"#00FF41\"/></svg>\n","Video" to "\n<video controls autoplay muted loop src=\"https://example.com/video.mp4\"></video>\n")else listOf("ListWidget" to "\nconst widget = new ListWidget();\nwidget.addText(\"Hello!\");\nScript.setWidget(widget);\nScript.complete();\n","WebView" to "\nconst view = new WebView();\nawait view.loadHTML('<h1>Hello</h1>');\nawait view.presentFullScreen();\n","Matrix Rain" to "\nconst widget = new ListWidget();\nwidget.setAnimation('matrix',{quality:'4k',fps:30,frames:48});\nScript.setWidget(widget);\nScript.complete();\n","Request" to "\nconst request = new Request('https://example.com');\nconsole.log(await request.loadString());\n");Column(Modifier.padding(20.dp)){Heading(tr("Вставка кода","Insert code"));list.forEach{(name,code)->Tile(name,"",Icons.Rounded.Code){insertCode(code);snippets=false}};Spacer(Modifier.height(20.dp))}}
    }
    private fun importScript(){call("repo.import"){v->if(v is JSONObject){val code=v.optString("code");addExample(v.optString("name"),if(v.optString("format")=="html")encodeHtml(code)else code)}}}
    private fun export(){val s=current?:return;if(save())call("repo.export",obj("id" to s.optString("id"),"html" to html,"content" to draft))}
    private fun pin(id:String,family:String="medium"){call("widget.pin",obj("scriptId" to id,"family" to family,"parameter" to "")){v->message=if((v as? JSONObject)?.optBoolean("requested")==true)tr("Подтвердите добавление в лаунчере","Confirm in your launcher")else tr("Лаунчер не подтвердил закрепление","Launcher did not confirm pinning")}}
    @Composable private fun Properties(){val initial=if(newScript)null else current;var name by remember{mutableStateOf(initial?.optString("name").orEmpty())};var type by remember{mutableStateOf(if(initial!=null&&html)"html" else "js")};var icon by remember{mutableStateOf(initial?.optString("icon","code")?:"code")};var tint by remember{mutableStateOf(initial?.optString("color","#6750A4")?:"#6750A4")};var q by remember{mutableStateOf("")}
        ModalBottomSheet(onDismissRequest={properties=false}){Column(Modifier.padding(horizontal=20.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){Heading(if(newScript)tr("Новый скрипт","New script")else tr("Свойства скрипта","Script properties"));Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)){Surface(shape=RoundedCornerShape(24.dp),color=colorOf(tint)){Box(Modifier.size(72.dp),contentAlignment=Alignment.Center){Icon(glyphs[icon]?:Icons.Rounded.Code,null,tint=if(colorOf(tint).luminance()>.45f)Color.Black else Color.White,modifier=Modifier.size(34.dp))}};OutlinedTextField(name,{name=it},Modifier.weight(1f),label={Text(tr("Название","Name"))},singleLine=true)}
            if(newScript)Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){FilterChip(type=="js",{type="js"},label={Text("JavaScript")});FilterChip(type=="html",{type="html"},label={Text("HTML Studio")})}
            Text(tr("Цвет значка","Icon color"));ColorGrid(tint){tint=it};OutlinedTextField(tint,{tint=it.take(7)},label={Text("HEX")},singleLine=true,modifier=Modifier.fillMaxWidth());Search(q,{q=it},tr("Поиск значков","Search icons"));glyphs.entries.filter{it.key.contains(q,true)}.chunked(5).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){row.forEach{(key,vector)->val chosen=icon==key;val radius by animateDpAsState(if(chosen)16.dp else 28.dp,animationSpec=if(settings.optBoolean("motion",true)) MotionScheme.expressive().fastSpatialSpec() else snap(),label="icon");Surface(onClick={icon=key},shape=RoundedCornerShape(radius),color=if(chosen)MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh){Box(Modifier.size(48.dp),contentAlignment=Alignment.Center){Icon(vector,key,tint=if(chosen)MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)}}}}}
            Button(onClick={try{if(name.isBlank()||!tint.matches(Regex("#[0-9a-fA-F]{6}")))return@Button;if(newScript){val code=if(type=="html")encodeHtml("<!doctype html>\n<html><body><h1>Hello!</h1></body></html>")else "console.log(\"Hello, Android!\");\n";if(save()){val item=repo.save(obj("name" to name,"code" to code,"icon" to icon,"color" to tint));refresh();if(open(item))properties=false}}else if(save()){current?.let{current=repo.save(it.copyJson().put("name",name).put("color",tint).put("icon",icon));refresh();properties=false}}}catch(e:Exception){error(e)}},enabled=name.isNotBlank()&&tint.matches(Regex("#[0-9a-fA-F]{6}")),modifier=Modifier.fillMaxWidth().height(56.dp)){Text(tr("Сохранить","Save"))};Spacer(Modifier.height(30.dp))}}
    }
    @Composable private fun ColorGrid(selected:String,choose:(String)->Unit){
        val motion=settings.optBoolean("motion",true)
        val spatial=MotionScheme.expressive()
        palettes.chunked(4).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){row.forEach{value->
            val c=colorOf(value);val active=value.equals(selected,true)
            val radius by animateDpAsState(if(active)16.dp else 30.dp,animationSpec=if(motion)spatial.fastSpatialSpec()else snap(),label="palette shape")
            Surface(onClick={choose(value)},shape=RoundedCornerShape(radius),color=c){Box(Modifier.size(55.dp),contentAlignment=Alignment.Center){
                Row(Modifier.fillMaxSize()){Box(Modifier.weight(1f).fillMaxHeight().background(c));Column(Modifier.weight(1f).fillMaxHeight()){Box(Modifier.weight(1f).fillMaxWidth().background(lerp(c,Color.White,.65f)));Box(Modifier.weight(1f).fillMaxWidth().background(lerp(c,Color.Black,.27f)))}}
                if(active)Surface(shape=CircleShape,color=MaterialTheme.colorScheme.surface){Icon(Icons.Rounded.Check,tr("Выбрано","Selected"),Modifier.padding(4.dp),tint=MaterialTheme.colorScheme.onSurface)}
            }}
        }}}
    }
    @Composable private fun SettingSwitch(title:String,description:String,checked:Boolean,change:(Boolean)->Unit){Surface(shape=RoundedCornerShape(24.dp),color=MaterialTheme.colorScheme.surfaceContainerLow){ListItem(headlineContent={Text(title)},supportingContent={Text(description)},trailingContent={Switch(checked,change)},colors=ListItemDefaults.colors(containerColor=Color.Transparent))}}
    @Composable private fun ThemeChoices(){
        val current=settings.optString("theme","auto")
        listOf(Triple("auto",tr("Как в системе","System default"),Icons.Rounded.PhoneAndroid),Triple("light",tr("Светлая","Light"),Icons.Rounded.LightMode),Triple("dark",tr("Тёмная","Dark"),Icons.Rounded.DarkMode),Triple("amoled","AMOLED",Icons.Rounded.Bolt)).forEach{(id,label,icon)->
            ExpressiveChoice(label,when(id){"auto"->tr("Следует настройкам Android","Follows Android settings");"amoled"->tr("Абсолютно чёрный фон","Pure black background");else->tr("Всегда активна","Always active")},icon,current==id){set("theme" to id)}
        }
    }
    @Composable private fun PaletteChoices(){
        var custom by remember(settings.optString("accent")){mutableStateOf(settings.optString("accent","#6750A4"))}
        val monet=settings.optBoolean("monet",true)&&Build.VERSION.SDK_INT>=31
        val colors=MaterialTheme.colorScheme
        if(Build.VERSION.SDK_INT>=31)ExpressiveChoice(tr("Динамические цвета","Dynamic colors"),tr("Monet · палитра обоев Android","Monet · Android wallpaper palette"),Icons.Rounded.Palette,monet){set("monet" to true)}
        else Text(tr("Monet требует Android 12+","Monet requires Android 12+"),color=colors.onSurfaceVariant)
        Text(tr("Готовые палитры","Color presets"),style=MaterialTheme.typography.titleMedium)
        ColorGrid(if(monet)"" else settings.optString("accent","#6750A4")){set("accent" to it,"monet" to false)}
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            OutlinedTextField(custom,{custom=it.take(7)},label={Text("HEX")},singleLine=true,modifier=Modifier.weight(1f));Button(onClick={set("accent" to custom,"monet" to false)},enabled=custom.matches(Regex("#[a-fA-F0-9]{6}"))){Text(tr("Применить","Apply"))}
        }
        Text(tr("Предпросмотр","Preview"),style=MaterialTheme.typography.titleMedium)
        Surface(shape=RoundedCornerShape(28.dp),color=colors.surfaceContainerHigh,modifier=Modifier.fillMaxWidth()){
            Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(colors.primary,colors.primaryContainer,colors.secondaryContainer,colors.tertiaryContainer).forEach{Box(Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(16.dp)).background(it))}}
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Rounded.AutoAwesome,null,tint=colors.primary);Spacer(Modifier.width(8.dp));Text(tr("Твой Scriptable","Your Scriptable"),modifier=Modifier.weight(1f));Surface(shape=CircleShape,color=colors.primary,contentColor=colors.onPrimary){Text("JS",Modifier.padding(horizontal=14.dp,vertical=8.dp))}}
            }
        }
    }
    @Composable private fun Settings(){var q by remember{mutableStateOf("")};fun match(s:String)=q.isBlank()||s.contains(q,true)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Heading(tr("Настройки","Settings"),"Material 3 Expressive · Compose");Search(q,{q=it},tr("Поиск настроек","Search settings"));if(match("Тема Цвет Monet Theme Color Palette Оформление")){Tile(tr("Цветовая схема","Color scheme"),tr("Monet, 12 палитр, HEX","Monet, 12 palettes, HEX"),Icons.Rounded.Palette){chooser="palette"};Text(tr("Тема приложения","App theme"),style=MaterialTheme.typography.titleMedium);ThemeChoices()};if(match("Язык Language"))Tile(tr("Язык","Language"),if(settings.optString("language")=="en")"English" else "Русский",Icons.Rounded.Language){chooser="language"};if(match("Анимации Animations Motion"))SettingSwitch(tr("Анимации Expressive","Expressive animations"),tr("Переходы, формы и эффекты приветствия","Transitions, shapes and welcome effects"),settings.optBoolean("motion",true)){set("motion" to it)};if(match("Редактор Editor Шрифт Font")){Text(tr("Редактор","Editor"),style=MaterialTheme.typography.titleLarge);Text(tr("Размер шрифта","Font size")+" · ${settings.optInt("fontSize",14)} sp");Slider(settings.optInt("fontSize",14).toFloat().coerceIn(10f,24f),{set("fontSize" to it.toInt())},valueRange=10f..24f,steps=13);SettingSwitch(tr("Автодополнение","Autocomplete"),tr("Подсказки классов API","API class suggestions"),settings.optBoolean("completion",true)){set("completion" to it)}};if(match("Виджеты Widgets Обои Wallpaper")){Tile("Live Wallpaper Studio",tr("Видео, GIF и HTML","Video, GIF and HTML"),Icons.Rounded.Wallpaper){chooser="wallpaper"};Tile("Live Widget Studio",tr("Дополнительные плавающие окна","Optional floating windows"),Icons.Rounded.Layers){chooser="overlay"}};if(match("Облако Cloud Sync Синхронизация Файлы Files Хранилище")){Text(tr("Хранилище","Storage"),style=MaterialTheme.typography.titleLarge);Tile(tr("Файлы Scriptable","Scriptable files"),tr("Внутренние папки и импорт","Private folders and import"),Icons.Rounded.Folder){openFiles(returnTo="settings")};Tile(tr("Облачная папка","Cloud folder"),if(cloudStatus.optBoolean("configured"))tr("Подключена · /cloud","Connected · /cloud")else tr("Не подключена","Not connected"),Icons.Rounded.Cloud){readCloudStatus();chooser="cloud"}};if(match("Расписание Alarm Автоматизация"))Tile(tr("Разрешения расписания","Scheduling permissions"),"",Icons.Rounded.Schedule){call("alarm.settings")};if(match("Приветствие Welcome О приложении About")){Tile(tr("Мастер приветствия","Welcome setup"),"",Icons.Rounded.AutoAwesome){welcome=0};Text("Scriptable · $installedVersion",style=MaterialTheme.typography.labelLarge)};Spacer(Modifier.height(16.dp))}}
    @Composable private fun CloudSettings(){
        val configured=cloudStatus.optBoolean("configured")
        Heading(tr("Облачная папка","Cloud folder"),tr("FileManager.iCloud() · /cloud","FileManager.iCloud() · /cloud"))
        Surface(shape=RoundedCornerShape(28.dp),color=MaterialTheme.colorScheme.secondaryContainer){Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Icon(if(configured)Icons.Rounded.CloudDone else Icons.Rounded.Cloud,null,Modifier.size(36.dp))
            Text(if(configured)tr("Папка подключена","Folder connected")else tr("Папка не подключена","No folder connected"),style=MaterialTheme.typography.titleLarge)
            if(configured)Text(cloudStatus.optJSONObject("folders")?.optString("Cloud").orEmpty().let{android.net.Uri.decode(it).substringAfterLast("/tree/")},style=MaterialTheme.typography.bodyMedium)
            Text(tr("Выберите папку через Android. Это может быть локальное хранилище или облачный провайдер, если он поддерживает выбор папок.","Choose an Android folder, local or a cloud provider that supports folder access."))
            Text(tr("Ожидают синхронизации: ","Pending sync: ")+cloudStatus.optInt("pending",0),style=MaterialTheme.typography.bodySmall)
            val lastError=cloudStatus.optString("lastError")
            if(lastError.isNotEmpty())Text(lastError,color=MaterialTheme.colorScheme.error)
        }}
        if(cloudBusy)LinearProgressIndicator(Modifier.fillMaxWidth())
        Text(tr("При подключении или синхронизации локальная папка /cloud обновляется содержимым выбранной папки. Сначала экспортируйте нужные локальные файлы.","Linking or syncing refreshes /cloud from the selected folder. Export any important local files first."),style=MaterialTheme.typography.bodySmall)
        Button(onClick={cloudAction("cloud.configure")},enabled=!cloudBusy,modifier=Modifier.fillMaxWidth()){Icon(Icons.Rounded.FolderOpen,null);Spacer(Modifier.width(8.dp));Text(if(configured)tr("Изменить папку","Change folder")else tr("Подключить папку","Connect folder"))}
        FilledTonalButton(onClick={cloudAction("cloud.sync")},enabled=configured&&!cloudBusy,modifier=Modifier.fillMaxWidth()){Icon(Icons.Rounded.Sync,null);Spacer(Modifier.width(8.dp));Text(tr("Синхронизировать","Sync now"))}
        OutlinedButton(onClick={openFiles(start="/cloud",returnTo="settings")},enabled=!cloudBusy,modifier=Modifier.fillMaxWidth()){Icon(Icons.Rounded.Folder,null);Spacer(Modifier.width(8.dp));Text(tr("Открыть облачную папку","Open cloud folder"))}
    }
    private fun finishWelcome(){set("welcome21" to true,"welcome5" to true);welcome=-1}
    @Composable private fun Welcome(){
        val colors=MaterialTheme.colorScheme
        val motion=settings.optBoolean("motion",true)
        val step=welcome.coerceIn(0,3)
        val spatial=MotionScheme.expressive()
        Column(Modifier.fillMaxSize().padding(horizontal=24.dp),horizontalAlignment=Alignment.CenterHorizontally){
            Row(Modifier.fillMaxWidth().padding(top=4.dp,bottom=8.dp),verticalAlignment=Alignment.CenterVertically){
                if(step>0) IconButton(onClick={welcome--}){Icon(Icons.Rounded.ArrowBack,tr("Назад","Back"))}
                else Icon(Icons.Rounded.AutoAwesome,null,Modifier.padding(start=12.dp).size(26.dp),tint=colors.primary)
                Spacer(Modifier.weight(1f))
                Text("${step+1} / 4",style=MaterialTheme.typography.labelLarge,color=colors.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                TextButton(onClick={finishWelcome()}){Text(tr("Пропустить","Skip"))}
            }
            Row(Modifier.fillMaxWidth().padding(bottom=8.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                repeat(4){ i ->
                    val weight by animateFloatAsState(if(i==step)2.2f else 1f,animationSpec=if(motion)spatial.fastSpatialSpec()else snap(),label="step width")
                    val color by animateColorAsState(if(i<=step)colors.primary else colors.surfaceContainerHighest,animationSpec=if(motion)spatial.fastEffectsSpec()else snap(),label="step color")
                    Box(Modifier.weight(weight).height(7.dp).clip(CircleShape).background(color))
                }
            }
            AnimatedContent(targetState=step,modifier=Modifier.weight(1f).fillMaxWidth(),transitionSpec={
                if(!motion) EnterTransition.None togetherWith ExitTransition.None
                else {
                    val dir=if(targetState>initialState)1 else -1
                    (fadeIn(spatial.defaultEffectsSpec())+slideInHorizontally(spatial.defaultSpatialSpec()){it*dir/3}) togetherWith
                        (fadeOut(spatial.fastEffectsSpec())+slideOutHorizontally(spatial.fastSpatialSpec()){-it*dir/4})
                }
            },label="welcome step"){ page ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical=12.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
                    WelcomeArt(page,motion)
                    Text(when(page){0->tr("Твои идеи.\nТвои правила.","Your ideas.\nYour rules.");1->tr("На твоём языке","Make it yours");2->tr("Свет или тьма?","Light or dark?");else->tr("Цвет твоего мира","Your world in color")},style=MaterialTheme.typography.displaySmall,fontWeight=FontWeight.Bold,color=colors.onSurface)
                    Text(when(page){0->tr("Scriptable — пространство для кода, автоматизации и живых виджетов.","Scriptable — a space for code, automation and live widgets.");1->tr("Выбери язык интерфейса. Его можно изменить в настройках.","Choose your interface language. You can change it later.");2->tr("Выбери оформление. Предпросмотр меняется сразу.","Pick an appearance. The preview changes instantly.");else->tr("Палитра Monet из обоев или любимый акцент — решаешь ты.","Use Monet from your wallpaper or choose your favorite accent.")},style=MaterialTheme.typography.bodyLarge,color=colors.onSurfaceVariant)
                    when(page){
                        0->{WelcomeFeature(Icons.Rounded.DataObject,"JavaScript & HTML",tr("Пиши и запускай собственный код","Write and run your code"));WelcomeFeature(Icons.Rounded.Widgets,tr("Виджеты","Widgets"),tr("Настраивай рабочий стол","Personalize your home screen"));WelcomeFeature(Icons.Rounded.Palette,"Material 3 Expressive",tr("Нативный интерфейс с Monet","Native interface with Monet"))}
                        1->LanguageChoices()
                        2->ThemeChoices()
                        else->PaletteChoices()
                    }
                }
            }
            val interaction=remember{MutableInteractionSource()}
            val pressed by interaction.collectIsPressedAsState()
            val radius by animateDpAsState(if(pressed)18.dp else 32.dp,animationSpec=if(motion)spatial.fastSpatialSpec()else snap(),label="continue shape")
            Button(onClick={if(step<3)welcome++ else finishWelcome()},modifier=Modifier.fillMaxWidth().height(60.dp),shape=RoundedCornerShape(radius),interactionSource=interaction){
                Text(if(step==3)tr("Начать работу","Get started") else tr("Продолжить","Continue"),style=MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(12.dp));Icon(if(step==3)Icons.Rounded.Check else Icons.Rounded.ArrowForward,null)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    @Composable private fun WelcomeArt(page:Int,motion:Boolean){
        val colors=MaterialTheme.colorScheme
        val spatial=MotionScheme.expressive()
        var entered by remember(page){mutableStateOf(false)}
        LaunchedEffect(page){entered=true}
        val scale by animateFloatAsState(if(entered||!motion)1f else .76f,animationSpec=if(motion)spatial.defaultSpatialSpec()else snap(),label="hero scale")
        val angle by animateFloatAsState(if(entered||!motion)0f else -20f,animationSpec=if(motion)spatial.defaultSpatialSpec()else snap(),label="hero rotation")
        Box(Modifier.fillMaxWidth().height(152.dp).clip(RoundedCornerShape(36.dp)).background(colors.surfaceContainerLow),contentAlignment=Alignment.Center){
            Box(Modifier.align(Alignment.TopStart).padding(16.dp).size(58.dp).rotate(-16f).clip(RoundedCornerShape(20.dp)).background(colors.secondaryContainer),contentAlignment=Alignment.Center){Icon(Icons.Rounded.AutoAwesome,null,tint=colors.onSecondaryContainer,modifier=Modifier.size(29.dp))}
            Box(Modifier.align(Alignment.BottomEnd).padding(16.dp).size(65.dp).rotate(13f).clip(CircleShape).background(colors.tertiaryContainer),contentAlignment=Alignment.Center){Icon(Icons.Rounded.Widgets,null,tint=colors.onTertiaryContainer,modifier=Modifier.size(32.dp))}
            Box(Modifier.size(116.dp).scale(scale).rotate(angle).clip(RoundedCornerShape(topStart=38.dp,topEnd=22.dp,bottomEnd=38.dp,bottomStart=22.dp)).background(colors.primary),contentAlignment=Alignment.Center){
                Icon(when(page){0->Icons.Rounded.Code;1->Icons.Rounded.Language;2->Icons.Rounded.DarkMode;else->Icons.Rounded.Palette},null,tint=colors.onPrimary,modifier=Modifier.size(62.dp))
            }
        }
    }
    @Composable private fun WelcomeFeature(icon:ImageVector,title:String,detail:String){
        val colors=MaterialTheme.colorScheme
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(colors.surfaceContainerLow).padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(18.dp)).background(colors.secondaryContainer),contentAlignment=Alignment.Center){Icon(icon,null,tint=colors.onSecondaryContainer)}
            Column(Modifier.weight(1f)){Text(title,style=MaterialTheme.typography.titleMedium);Text(detail,style=MaterialTheme.typography.bodyMedium,color=colors.onSurfaceVariant)}
        }
    }
    @Composable private fun ExpressiveChoice(title:String,detail:String,icon:ImageVector,selected:Boolean,choose:()->Unit){
        val colors=MaterialTheme.colorScheme
        val motion=settings.optBoolean("motion",true)
        val spatial=MotionScheme.expressive()
        val radius by animateDpAsState(if(selected)20.dp else 32.dp,animationSpec=if(motion)spatial.fastSpatialSpec()else snap(),label="choice shape")
        val background by animateColorAsState(if(selected)colors.primaryContainer else colors.surfaceContainerLow,animationSpec=if(motion)spatial.defaultEffectsSpec()else snap(),label="choice color")
        Surface(onClick=choose,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(radius),color=background,contentColor=if(selected)colors.onPrimaryContainer else colors.onSurface){
            Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){
                Box(Modifier.size(48.dp).clip(if(selected)RoundedCornerShape(15.dp)else CircleShape).background(if(selected)colors.primary else colors.surfaceContainerHighest),contentAlignment=Alignment.Center){Icon(icon,null,tint=if(selected)colors.onPrimary else colors.onSurfaceVariant)}
                Column(Modifier.weight(1f)){Text(title,style=MaterialTheme.typography.titleMedium);if(detail.isNotBlank())Text(detail,style=MaterialTheme.typography.bodyMedium)}
                RadioButton(selected=selected,onClick=null)
            }
        }
    }
    @Composable private fun LanguageChoices(){
        ExpressiveChoice("Русский",tr("Интерфейс на русском","Russian interface"),Icons.Rounded.Language,settings.optString("language","ru")=="ru"){set("language" to "ru")}
        ExpressiveChoice("English",tr("Интерфейс на английском","English interface"),Icons.Rounded.Translate,settings.optString("language","ru")=="en"){set("language" to "en")}
    }
    @Composable private fun Widgets(){val installed=remember(refreshToken){runCatching{ScriptWidgetProvider.instanceConfigs(activity).objects()}.getOrDefault(emptyList())};LazyColumn(contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{Heading(tr("Виджеты","Widgets"),tr("Обычные виджеты Android","Standard Android home widgets"));Tile(tr("Добавить на рабочий стол","Add to home screen"),"HomeWidget Ultra · 4K / 8K profiles",Icons.Rounded.Widgets){chooser="pin"};Tile(tr("Обновить виджеты","Refresh widgets"),"",Icons.Rounded.Refresh){call("widget.refresh"){refreshToken++}};Text(tr("Установленные","Installed")+" · ${installed.size}",style=MaterialTheme.typography.titleMedium)};items(installed){w->Text(w.optString("scriptId")+" · "+w.optString("family"))};item{Text(tr("Скрипты","Scripts"),style=MaterialTheme.typography.titleMedium)};items(scripts){s->Tile(s.optString("name"),tr("Открыть скрипт","Open script"),Icons.Rounded.Code){open(s)}};item{Tile("Live Wallpaper Studio",tr("Отдельно от виджетов","Separate from widgets"),Icons.Rounded.Wallpaper){chooser="wallpaper"};Tile("Live Widget Studio",tr("Плавающие окна","Floating windows"),Icons.Rounded.Layers){chooser="overlay"}}}}
    @Composable private fun Chooser(){val kind=chooser;ModalBottomSheet(onDismissRequest={chooser=""},sheetState=rememberModalBottomSheetState(skipPartiallyExpanded=kind in listOf("preview","media","htmlPreview","result"))){Column(Modifier.fillMaxWidth().padding(horizontal=20.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){when(kind){"palette"->{Heading(tr("Цветовая схема","Color scheme"));PaletteChoices()};"language"->{Heading(tr("Язык","Language"));LanguageChoices()};"cloud"->{CloudSettings()};"pin"->{Heading(tr("Выберите скрипт","Choose script"));if(scripts.isEmpty())Text(tr("Сначала создайте скрипт","Create a script first"));scripts.forEach{s->Tile(s.optString("name"),"",Icons.Rounded.Widgets){chooser="";pin(s.optString("id"))}}};"wallpaper","overlay"->MediaStudio(kind=="overlay");"preview"->{Heading(tr("Предпросмотр виджета","Widget preview"));val t=tree;var family by remember(t,treeFamily){mutableStateOf(if(treeFamily in listOf("small","medium","large"))treeFamily else "medium")};if(t!=null){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("small" to tr("Малый","Small"),"medium" to tr("Средний","Medium"),"large" to tr("Большой","Large")).forEach{(id,label)->FilterChip(selected=family==id,onClick={family=id},label={Text(label)})}};WidgetPreview(t,family,appActive,settings.optString("language")=="en")};Button(onClick={current?.let{pin(it.optString("id"),family)};chooser=""},modifier=Modifier.fillMaxWidth()){Text(tr("Добавить виджет","Pin widget"))};MediaPreviewPicker(appActive,settings.optString("language")=="en")};"media"->{Heading(tr("Предпросмотр медиа","Media preview"));MediaPreviewPicker(appActive,settings.optString("language")=="en")};"result"->{Heading(tr("Результат","Result"));preview?.let{QuickLookPreview(it,appActive)};MediaPreviewPicker(appActive,settings.optString("language")=="en")};"htmlPreview"->{Heading(tr("Предпросмотр HTML","HTML preview"));HtmlContentPreview(draft,appActive,settings.optString("language")=="en")}};Spacer(Modifier.height(28.dp))}}}
    @Composable private fun MediaStudio(overlay:Boolean){var preset by remember{mutableStateOf("matrix")};var fps by remember{mutableStateOf(30f)};var speed by remember{mutableStateOf(1f)};var density by remember{mutableStateOf(100f)};var fg by remember{mutableStateOf("#00FF41")};var bg by remember{mutableStateOf("#000000")};var touch by remember{mutableStateOf(true)};var width by remember{mutableStateOf(240f)};var height by remember{mutableStateOf(240f)};var network by remember{mutableStateOf(false)};Heading(if(overlay)"Live Widget Studio" else "Live Wallpaper Studio");Text(if(overlay)tr("Плавающее окно, не AppWidget","Floating window, not an AppWidget")else tr("Живые обои","Live wallpapers"));listOf("matrix","stars","snow","rain","particles","waves","aurora","orbits","clock","fireflies").chunked(3).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{v->FilterChip(preset==v,{preset=v},label={Text(v)})}}};Text("FPS · ${fps.toInt()}");Slider(fps,{fps=it},valueRange=15f..60f,steps=8);Text(tr("Скорость","Speed")+" · ${String.format(java.util.Locale.ROOT,"%.1f",speed)}");Slider(speed,{speed=it},valueRange=.2f..3f);Text(tr("Плотность","Density")+" · ${density.toInt()}");Slider(density,{density=it},valueRange=20f..200f);OutlinedTextField(fg,{fg=it.take(7)},label={Text(tr("Цвет","Color"))},singleLine=true);OutlinedTextField(bg,{bg=it.take(7)},label={Text(tr("Фон","Background"))},singleLine=true);SettingSwitch(tr("Касания","Touch"),"",touch){touch=it};if(overlay){Text("Width · ${width.toInt()}");Slider(width,{width=it},valueRange=120f..420f);Text("Height · ${height.toInt()}");Slider(height,{height=it},valueRange=120f..420f);TextButton(onClick={call("livewidget.permission")}){Text(tr("Разрешение оверлея","Overlay permission"))};TextButton(onClick={call("livewidget.close")}){Text(tr("Закрыть окно","Close overlay"))}}else SettingSwitch(tr("Сетевые ресурсы HTML","HTML network resources"),"",network){network=it};fun params(mode:String)=obj("mode" to mode,"fps" to fps.toInt(),"color" to fg,"background" to bg,"speed" to speed.toDouble(),"density" to density.toInt(),"touch" to touch,"width" to width.toInt(),"height" to height.toInt(),"network" to network,"title" to mode)
        val action=if(overlay)"livewidget.show"else "wallpaper.preview";Button(onClick={call(action,params(preset))},enabled=fg.matches(Regex("#[a-fA-F0-9]{6}"))&&bg.matches(Regex("#[a-fA-F0-9]{6}")),modifier=Modifier.fillMaxWidth()){Text(tr("Предпросмотр","Preview"))};if(!overlay)Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){FilledTonalButton(onClick={call("wallpaper.video",params("video"))}){Text("MP4")};FilledTonalButton(onClick={call("wallpaper.gif",params("gif"))}){Text("GIF")}};scripts.filter{htmlSource(it.optString("code"))!=null}.forEach{s->Tile(s.optString("name"),"HTML",Icons.Rounded.Html){call(action,params("html").put("html",htmlSource(s.optString("code"))))}}}
    @Composable private fun ScriptAlert(data:JSONObject){val fields=data.optJSONArray("textFields").objects();val values=remember{mutableStateListOf<String>().apply{addAll(fields.map{it.optString("value")})}};val actions=data.optJSONArray("actions").objects();AlertDialog(onDismissRequest={answer(-1,values.toList())},title={Text(data.optString("title"))},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(data.optString("message"));fields.forEachIndexed{i,f->OutlinedTextField(values[i],{values[i]=it},label={Text(f.optString("placeholder"))},singleLine=true,visualTransformation=if(f.optBoolean("secure"))PasswordVisualTransformation()else VisualTransformation.None,keyboardOptions=KeyboardOptions(keyboardType=when(f.optString("keyboardType")){"numberPad"->KeyboardType.Number;"decimalPad"->KeyboardType.Decimal;"phonePad"->KeyboardType.Phone;"emailAddress"->KeyboardType.Email;"url"->KeyboardType.Uri;else->KeyboardType.Text}))};actions.forEachIndexed{i,a->FilledTonalButton(onClick={answer(i,values.toList())},modifier=Modifier.fillMaxWidth()){Text(a.optString("title","OK"),color=if(a.optBoolean("destructive"))MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSecondaryContainer)}}}},confirmButton={TextButton(onClick={answer(-1,values.toList())}){Text(data.optString("cancel").ifBlank{tr("Закрыть","Close")})}})}
}
