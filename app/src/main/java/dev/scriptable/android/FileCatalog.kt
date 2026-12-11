@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package dev.scriptable.android

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.util.Locale

private val fileRoots=listOf("documents","library","cache","temporary","cloud","bookmarks")
private fun safeName(s:String):String { val n=s.trim(); require(n.isNotEmpty()&&n.length<=180&&n!="."&&n!=".."&&n.none{it=='/'||it=='\\'||it.isISOControl()}){"Invalid file name"};return n }
private fun textFile(name:String)=name.substringAfterLast('.',"").lowercase(Locale.ROOT) in setOf("js","mjs","html","htm","css","json","txt","md","svg","xml","csv","log","yaml","yml","ini","py","sh","ts")
private fun fileIcon(name:String,folder:Boolean):ImageVector=if(folder)Icons.Rounded.Folder else when(name.substringAfterLast('.',"").lowercase(Locale.ROOT)){"js","mjs","html","htm","css","json","py","ts","sh"->Icons.Rounded.Code;"png","jpg","jpeg","webp","gif","svg"->Icons.Rounded.Image;"mp4","webm","mkv"->Icons.Rounded.Videocam;"mp3","wav","ogg"->Icons.Rounded.MusicNote;"zip","gz","apk"->Icons.Rounded.FolderZip;else->Icons.Rounded.Description}
private fun sizeLabel(n:Long)=when{n>=1048576->String.format(Locale.ROOT,"%.1f MB",n/1048576.0);n>=1024->String.format(Locale.ROOT,"%.1f KB",n/1024.0);else->"$n B"}
private fun decodeText(bytes:ByteArray)=Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString()

@Composable internal fun FileCatalog(repo:ScriptRepository,refreshToken:Int,en:Boolean,motion:Boolean,initialPath:String,picker:Boolean,onPhone:()->Unit,onManage:()->Unit,onDirty:(Boolean)->Unit,onScript:(String,String,Boolean)->Unit){
    fun tr(ru:String,english:String)=if(en)english else ru
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    val colors=MaterialTheme.colorScheme
    var path by rememberSaveable{mutableStateOf(initialPath)}
    var query by rememberSaveable{mutableStateOf("")}
    var entries by remember{mutableStateOf<List<JSONObject>>(emptyList())}
    var loading by remember{mutableStateOf(false)}
    var busy by remember{mutableStateOf(false)}
    var epoch by remember{mutableIntStateOf(0)}
    var error by remember{mutableStateOf<String?>(null)}
    var info by remember{mutableStateOf<String?>(null)}
    var selected by remember{mutableStateOf<JSONObject?>(null)}
    var dialog by remember{mutableStateOf("")}
    var name by remember{mutableStateOf("")}
    var target by remember{mutableStateOf("")}
    var editing by remember{mutableStateOf("")}
    var original by remember{mutableStateOf("")}
    var editor by remember{mutableStateOf(false)}
    var discard by remember{mutableStateOf(false)}
    var sort by rememberSaveable{mutableStateOf("name")}
    var importPath by rememberSaveable{mutableStateOf("")}
    var exportPath by rememberSaveable{mutableStateOf("")}
    SideEffect { onDirty(editor && editing!=original) }
    DisposableEffect(Unit){onDispose{onDirty(false)}}
    fun fail(e:Throwable){error=e.message?:e.toString()}
    fun refresh(){epoch++}
    fun go(next:String){path=next;query="";selected=null;entries=emptyList()}
    fun back(){if(editor){if(editing!=original)discard=true else editor=false}else if(path.isNotEmpty())go(path.substringBeforeLast('/'))}
    fun work(block: suspend ()->Unit){if(busy)return;busy=true;scope.launch{try{block()}catch(e:kotlinx.coroutines.CancellationException){throw e}catch(e:Exception){fail(e);refresh()}finally{busy=false}}}
    LaunchedEffect(path,epoch,refreshToken){
        if(path.isEmpty()){entries=emptyList();return@LaunchedEffect}
        loading=true
        try{entries=withContext(Dispatchers.IO){repo.catalogList(path).objects()}}catch(e:kotlinx.coroutines.CancellationException){throw e}catch(e:Exception){entries=emptyList();fail(e)}finally{loading=false}
    }
    BackHandler(path.isNotEmpty()||editor){back()}
    val importer=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri:Uri?->
        if(uri!=null&&importPath.isNotEmpty()){val destination=importPath;work{
            val imported=withContext(Dispatchers.IO){
                val display=context.contentResolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)?.use{if(it.moveToFirst())it.getString(0) else null}?:"imported-file"
                val filename=safeName(display)
                val data=context.contentResolver.openInputStream(uri)?.use{ScriptRepository.readStream(it,ScriptRepository.MAX_BYTES)}?:kotlin.error("Cannot open file")
                repo.catalogWrite("$destination/$filename",data,false);filename
            };info=tr("Импортирован: ","Imported: ")+imported;refresh()
        }}
    }
    val exporter=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")){uri:Uri?->
        if(uri!=null&&exportPath.isNotEmpty()){val source=exportPath;work{withContext(Dispatchers.IO){val data=repo.catalogRead(source,ScriptRepository.MAX_BYTES);context.contentResolver.openOutputStream(uri,"wt")?.use{it.write(data)}?:kotlin.error("Cannot export file")};info=tr("Файл экспортирован","File exported")}}
    }
    fun openText(item:JSONObject){val source=item.optString("path");selected=null;work{val value=withContext(Dispatchers.IO){decodeText(repo.catalogRead(source,ScriptRepository.MAX_SCRIPT_BYTES))};target=source;editing=value;original=value;editor=true}}
    fun label(root:String)=when(root){"documents"->tr("Документы","Documents");"library"->tr("Библиотека","Library");"cache"->tr("Кэш","Cache");"temporary"->tr("Временные файлы","Temporary");"cloud"->tr("Облачные файлы","Cloud");else->tr("Закладки","Bookmarks")}
    if(editor){
        Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
            Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick={back()}){Icon(Icons.Rounded.ArrowBack,tr("Назад","Back"))};Text(target.substringAfterLast('/'),Modifier.weight(1f),style=MaterialTheme.typography.titleLarge,maxLines=1,overflow=TextOverflow.Ellipsis);IconButton(enabled=!busy&&editing!=original,onClick={val value=editing;val file=target;work{withContext(Dispatchers.IO){repo.catalogWrite(file,value.toByteArray(Charsets.UTF_8),true)};original=value;refresh();info=tr("Сохранено","Saved")}}){Icon(Icons.Rounded.Save,tr("Сохранить","Save"))}}
            Text(target,style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant)
            OutlinedTextField(editing,{editing=it},Modifier.weight(1f).fillMaxWidth(),textStyle=MaterialTheme.typography.bodyMedium.copy(fontFamily=FontFamily.Monospace),shape=RoundedCornerShape(24.dp))
            if(target.endsWith(".js",true)||target.endsWith(".html",true)||target.endsWith(".htm",true))FilledTonalButton(enabled=editing==original&&!busy,onClick={onScript(target.substringAfterLast('/').substringBeforeLast('.'),editing,!target.endsWith(".js",true))},modifier=Modifier.fillMaxWidth()){Icon(Icons.Rounded.Code,null);Spacer(Modifier.width(8.dp));Text(tr("Копировать в скрипты","Copy to scripts"))}
        }
    }else{
        val visible=entries.filter{it.optString("name").contains(query,true)&&(!picker||it.optBoolean("directory")||it.optString("name").substringAfterLast('.',"").lowercase(Locale.ROOT) in setOf("js","html","htm"))}.sortedWith(compareBy<JSONObject>{!it.optBoolean("directory")}.thenComparator{a,b->if(sort=="size")b.optLong("size").compareTo(a.optLong("size"))else if(sort=="date")b.optLong("modified").compareTo(a.optLong("modified"))else a.optString("name").compareTo(b.optString("name"),true)})
        LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp,12.dp,20.dp,24.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
            item{Text(if(picker)tr("Загрузить скрипт","Load script")else tr("Файлы Scriptable","Scriptable files"),style=MaterialTheme.typography.headlineLarge);Text(if(path.isEmpty())tr("Хранилище Scriptable","Scriptable storage")else path,color=colors.onSurfaceVariant,style=MaterialTheme.typography.bodyMedium)}
            if(path.isEmpty()){
                item{if(picker){Button(onClick=onPhone,modifier=Modifier.fillMaxWidth()){Icon(Icons.Rounded.FileDownload,null);Spacer(Modifier.width(8.dp));Text(tr("Выбрать файл на телефоне","Choose file on phone"))};OutlinedButton(onClick=onManage,modifier=Modifier.fillMaxWidth()){Icon(Icons.Rounded.FolderOpen,null);Spacer(Modifier.width(8.dp));Text(tr("Управление файлами","Manage files"))}}else{Button(onClick={importPath="/documents";importer.launch(arrayOf("*/*"))},enabled=!busy,modifier=Modifier.fillMaxWidth()){Icon(Icons.Rounded.FileDownload,null);Spacer(Modifier.width(8.dp));Text(tr("Импорт в Документы","Import into Documents"))}}}
                items(fileRoots){root->FileRow(label(root),"/$root",Icons.Rounded.Folder,motion,{go("/$root")},null)}
            }else{
                item{Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){IconButton(onClick={back()}){Icon(Icons.Rounded.ArrowBack,tr("Вверх","Up"))};TextButton(onClick={go("")}){Text(tr("Хранилище","Storage"))};Spacer(Modifier.weight(1f));IconButton(onClick={refresh()}){Icon(Icons.Rounded.Refresh,tr("Обновить","Refresh"))};if(!picker)IconButton(enabled=!busy,onClick={name="";dialog="folder"}){Icon(Icons.Rounded.CreateNewFolder,tr("Новая папка","New folder"))}}}
                if(!picker)item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick={importPath=path;importer.launch(arrayOf("*/*"))},enabled=!busy,modifier=Modifier.weight(1f)){Icon(Icons.Rounded.Download,null);Spacer(Modifier.width(6.dp));Text(tr("Импорт","Import"))};FilledTonalButton(onClick={name="";dialog="new"},enabled=!busy,modifier=Modifier.weight(1f)){Icon(Icons.Rounded.Add,null);Spacer(Modifier.width(6.dp));Text(tr("Файл","File"))}}}
                item{OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(28.dp),leadingIcon={Icon(Icons.Rounded.Search,null)},placeholder={Text(tr("Поиск файлов","Search files"))});Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("name" to tr("Имя","Name"),"date" to tr("Дата","Date"),"size" to tr("Размер","Size")).forEach{(id,title)->FilterChip(selected=sort==id,onClick={sort=id},label={Text(title)})}}}
                if(loading)item{LinearProgressIndicator(Modifier.fillMaxWidth())}else if(visible.isEmpty())item{Text(tr("Нет файлов","No files"),Modifier.padding(12.dp),color=colors.onSurfaceVariant)}
                items(visible,key={it.optString("path")}){item->val folder=item.optBoolean("directory");val filename=item.optString("name");FileRow(filename,if(folder)tr("Папка","Folder")else sizeLabel(item.optLong("size")),fileIcon(filename,folder),motion,{if(folder)go(item.optString("path"))else if(picker){val source=item.optString("path");work{val value=withContext(Dispatchers.IO){decodeText(repo.catalogRead(source,ScriptRepository.MAX_SCRIPT_BYTES))};onScript(filename.substringBeforeLast('.'),value,!filename.endsWith(".js",true))}}else selected=item},if(picker)null else ({selected=item}))}
            }
        }
    }
    if(busy)AlertDialog(onDismissRequest={},confirmButton={},title={Text(tr("Обработка файла","Working with file"))},text={LinearProgressIndicator(Modifier.fillMaxWidth())})
    selected?.let{item->ModalBottomSheet(onDismissRequest={selected=null}){Column(Modifier.fillMaxWidth().padding(24.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
        val folder=item.optBoolean("directory");val file=item.optString("path");val filename=item.optString("name")
        Text(filename,style=MaterialTheme.typography.headlineSmall);Text(file,color=colors.onSurfaceVariant)
        if(!folder&&textFile(filename))Button(onClick={openText(item)},modifier=Modifier.fillMaxWidth()){Icon(Icons.Rounded.Edit,null);Spacer(Modifier.width(8.dp));Text(tr("Открыть текст","Open text"))}
        if(!folder)FilledTonalButton(onClick={selected=null;exportPath=file;exporter.launch(filename)},modifier=Modifier.fillMaxWidth()){Icon(Icons.Rounded.Share,null);Spacer(Modifier.width(8.dp));Text(tr("Экспортировать","Export"))}
        FilledTonalButton(onClick={target=file;name=filename;selected=null;dialog="rename"},modifier=Modifier.fillMaxWidth()){Icon(Icons.Rounded.Edit,null);Spacer(Modifier.width(8.dp));Text(tr("Переименовать","Rename"))}
        TextButton(onClick={target=file;selected=null;dialog="delete"},modifier=Modifier.fillMaxWidth()){Icon(Icons.Rounded.Delete,null,tint=colors.error);Spacer(Modifier.width(8.dp));Text(tr("Удалить","Delete"),color=colors.error)}
    }}}
    if(dialog.isNotEmpty())AlertDialog(onDismissRequest={dialog=""},title={Text(when(dialog){"folder"->tr("Новая папка","New folder");"new"->tr("Новый файл","New file");"rename"->tr("Переименовать","Rename");else->tr("Удалить?","Delete?")})},text={if(dialog=="delete")Text(target+"\n"+tr("Файл или папка со всем содержимым будет удалена.","The file or folder and all its contents will be deleted."))else OutlinedTextField(name,{name=it},singleLine=true,label={Text(tr("Имя","Name"))})},confirmButton={TextButton(onClick={val action=dialog;val input=name;val source=target;val dir=path;dialog="";work{withContext(Dispatchers.IO){when(action){"folder"->repo.catalogMkdir("$dir/${safeName(input)}");"new"->repo.catalogWrite("$dir/${safeName(input)}",byteArrayOf(),false);"rename"->{val dest=source.substringBeforeLast('/')+"/"+safeName(input);if(dest!=source)repo.catalogMutation(obj("op" to "move","path" to source,"destination" to dest))};"delete"->repo.catalogMutation(obj("op" to "remove","path" to source))}};refresh()}}){Text(tr("Подтвердить","Confirm"))}},dismissButton={TextButton(onClick={dialog=""}){Text(tr("Отмена","Cancel"))}})
    if(discard)AlertDialog(onDismissRequest={discard=false},title={Text(tr("Отменить изменения?","Discard changes?"))},confirmButton={TextButton(onClick={discard=false;editor=false}){Text(tr("Не сохранять","Discard"))}},dismissButton={TextButton(onClick={discard=false}){Text(tr("Продолжить","Keep editing"))}})
    (error?:info)?.let{value->AlertDialog(onDismissRequest={error=null;info=null},title={Text(if(error!=null)tr("Ошибка","Error")else tr("Готово","Done"))},text={Text(value)},confirmButton={TextButton(onClick={error=null;info=null}){Text("OK")}})}
}
@Composable private fun FileRow(name:String,subtitle:String,icon:ImageVector,motion:Boolean,onOpen:()->Unit,onMenu:(()->Unit)?){
    val interaction=remember{MutableInteractionSource()};val pressed by interaction.collectIsPressedAsState();val colors=MaterialTheme.colorScheme
    val radius by animateDpAsState(if(pressed&&motion)14.dp else 24.dp,animationSpec=if(motion)MotionScheme.expressive().fastSpatialSpec()else snap(),label="file shape")
    val tone by animateColorAsState(if(pressed)colors.secondaryContainer else colors.surfaceContainerLow,animationSpec=if(motion)MotionScheme.expressive().fastEffectsSpec()else snap(),label="file tone")
    Surface(onClick=onOpen,interactionSource=interaction,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(radius),color=tone){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){
        Surface(shape=RoundedCornerShape(18.dp),color=colors.secondaryContainer){Box(Modifier.size(48.dp),contentAlignment=Alignment.Center){Icon(icon,null,tint=colors.onSecondaryContainer)}}
        Column(Modifier.weight(1f)){Text(name,style=MaterialTheme.typography.titleMedium,maxLines=1,overflow=TextOverflow.Ellipsis);Text(subtitle,color=colors.onSurfaceVariant,style=MaterialTheme.typography.bodyMedium)}
        if(onMenu!=null)IconButton(onClick=onMenu){Icon(Icons.Rounded.MoreVert,"More")}else Icon(Icons.Rounded.ChevronRight,null)
    }}
}
