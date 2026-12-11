@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package dev.scriptable.android

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import org.json.JSONObject

class WidgetConfigureActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        val id=intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,AppWidgetManager.INVALID_APPWIDGET_ID)
        val result=Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id)
        setResult(RESULT_CANCELED,result)
        if(id==AppWidgetManager.INVALID_APPWIDGET_ID){finish();return}
        val repo=runCatching{ScriptRepository(this)}.getOrNull()
        val settings=runCatching{repo?.settings()?:JSONObject()}.getOrDefault(JSONObject())
        val scripts=runCatching{repo?.list().objects()}.getOrDefault(emptyList())
        val pref=getSharedPreferences("widget-preview",MODE_PRIVATE)
        val en=settings.optString("language","ru")=="en"
        fun tr(ru:String,english:String)=if(en)english else ru
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window,false)
        setContent {
            StudioTheme(settings){
                val background=MaterialTheme.colorScheme.background
                SideEffect {
                    window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(background.toArgb()))
                    window.decorView.setBackgroundColor(background.toArgb())
                    window.statusBarColor=android.graphics.Color.TRANSPARENT
                    window.navigationBarColor=android.graphics.Color.TRANSPARENT
                    if(android.os.Build.VERSION.SDK_INT>=29){window.isStatusBarContrastEnforced=false;window.isNavigationBarContrastEnforced=false}
                    val controller=androidx.core.view.WindowCompat.getInsetsController(window,window.decorView)
                    controller.isAppearanceLightStatusBars=background.luminance()>=.5f
                    controller.isAppearanceLightNavigationBars=background.luminance()>=.5f
                }
                var selected by remember { mutableStateOf(scripts.firstOrNull{it.optString("id")==pref.getString("script.$id","")}?.optString("id")?:scripts.firstOrNull()?.optString("id").orEmpty()) }
                var family by remember { mutableStateOf(pref.getString("family.$id","medium")?:"medium") }
                var parameter by remember { mutableStateOf(pref.getString("parameter.$id","").orEmpty()) }
                var error by remember { mutableStateOf("") }
                var expand by remember { mutableStateOf(false) }
                Scaffold(topBar={TopAppBar(title={Text(tr("Настройка виджета","Configure widget"))})}){p->
                    Column(Modifier.fillMaxSize().padding(p).verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
                        Icon(Icons.Rounded.Widgets,null,Modifier.size(64.dp),tint=MaterialTheme.colorScheme.primary)
                        Text(tr("Ваш виджет","Your widget"),style=MaterialTheme.typography.headlineLarge)
                        Text(tr("Выберите скрипт, размер и параметр.","Choose a script, size and parameter."))
                        Box { FilledTonalButton(onClick={expand=true},enabled=scripts.isNotEmpty(),modifier=Modifier.fillMaxWidth().height(56.dp)){Text(scripts.firstOrNull{it.optString("id")==selected}?.optString("name")?:tr("Нет скриптов","No scripts"))};DropdownMenu(expanded=expand,onDismissRequest={expand=false}){scripts.forEach{s->DropdownMenuItem(text={Text(s.optString("name"))},onClick={selected=s.optString("id");expand=false})}} }
                        Text(tr("Размер","Size"),style=MaterialTheme.typography.titleMedium)
                        listOf("small" to tr("Малый","Small"),"medium" to tr("Средний","Medium"),"large" to tr("Большой","Large"),"extraLarge" to "XL","accessoryCircular" to tr("Круг","Circle"),"accessoryRectangular" to tr("Прямоугольник","Rectangle"),"accessoryInline" to tr("Строка","Inline")).chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){row.forEach{(v,label)->FilterChip(selected=family==v,onClick={family=v},label={Text(label)},modifier=Modifier.weight(1f))}}}
                        OutlinedTextField(parameter,{parameter=it},label={Text("args.widgetParameter")},modifier=Modifier.fillMaxWidth())
                        if(error.isNotEmpty())Text(error,color=MaterialTheme.colorScheme.error)
                        Button(onClick={try{ScriptWidgetProvider.configure(this@WidgetConfigureActivity,id,selected,parameter,family);setResult(RESULT_OK,result);finish()}catch(e:Exception){error=e.message.orEmpty()}},enabled=selected.isNotEmpty(),modifier=Modifier.fillMaxWidth().height(56.dp)){Text(tr("Сохранить виджет","Save widget"))}
                        TextButton(onClick={finish()},modifier=Modifier.align(Alignment.CenterHorizontally)){Text(tr("Отмена","Cancel"))}
                    }
                }
            }
        }
    }
}
