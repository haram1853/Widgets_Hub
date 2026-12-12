package com.widgetshub
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.*
enum class HubStyle(val title:String,val bg:Int,val fg:Int) {
 ONE_UI("One UI",0xFF20242B.toInt(),-1), HYPER_OS("HyperOS",0xFF25364A.toInt(),-1),
 NOTHING_OS("Nothing OS",0xFF171717.toInt(),-1), IOS("Liquid Glass",0xAA333B4A.toInt(),-1),
 PIXEL_UI("Pixel UI",0xFFE8EAF6.toInt(),0xFF202124.toInt())
}
object HubPrefs {
 fun get(c:Activity)=HubStyle.values().firstOrNull{it.name==c.getPreferences(0).getString("style","ONE_UI")}?:HubStyle.ONE_UI
 fun set(c:Activity,s:HubStyle){c.getPreferences(0).edit().putString("style",s.name).apply()}
}
class MainActivity:Activity(){
 lateinit var box:LinearLayout
 override fun onCreate(b:Bundle?){super.onCreate(b);val sc=ScrollView(this);box=LinearLayout(this).apply{orientation=1;setPadding(24,28,24,24);setBackgroundColor(0xFF101216.toInt())};sc.addView(box);setContentView(sc);draw()}
 fun draw(){box.removeAllViews();box.addView(TextView(this).apply{text="Widgets Hub";textSize=30f;setTextColor(Color.WHITE)});box.addView(label("Выбери стиль виджетов"))
 HubStyle.values().forEach{s->box.addView(Button(this).apply{text=(if(HubPrefs.get(this@MainActivity)==s)"✓ " else "")+s.title;setOnClickListener{HubPrefs.set(this@MainActivity,s);draw()}})}
 box.addView(label("Добавление на главный экран"));add("Часы",ClockWidgetProvider::class.java);add("Погода",WeatherWidgetProvider::class.java);add("Батарея",BatteryWidgetProvider::class.java)}
 fun label(t:String)=TextView(this).apply{text=t;textSize=16f;setTextColor(Color.LTGRAY);setPadding(0,16,0,10)}
 fun add(t:String,k:Class<*>){box.addView(Button(this).apply{text="Добавить: $t";setOnClickListener{val m=AppWidgetManager.getInstance(this@MainActivity);if(android.os.Build.VERSION.SDK_INT>=26&&m.isRequestPinAppWidgetSupported){m.requestPinAppWidget(ComponentName(this@MainActivity,k),null,null);Toast.makeText(this@MainActivity,"Подтверди добавление",Toast.LENGTH_SHORT).show()}else Toast.makeText(this@MainActivity,"Добавь через меню виджетов",Toast.LENGTH_LONG).show()}})}
}
abstract class HubWidget:android.appwidget.AppWidgetProvider(){
 abstract fun kind():String
 override fun onUpdate(c:android.content.Context,m:AppWidgetManager,ids:IntArray){val s=HubPrefs.get(c as? Activity ?: return); val v=android.widget.RemoteViews(c.packageName,R.layout.hub_widget)
 v.setInt(R.id.root,"setBackgroundColor",s.bg);v.setTextColor(R.id.title,s.fg);v.setTextColor(R.id.body,s.fg)
 when(kind()){
 "clock"->{v.setTextViewText(R.id.title,java.text.SimpleDateFormat("HH:mm",java.util.Locale.getDefault()).format(java.util.Date()));v.setTextViewText(R.id.body,java.text.SimpleDateFormat("EEEE, d MMMM",java.util.Locale("ru")).format(java.util.Date()))}
 "weather"->{v.setTextViewText(R.id.title,"Погода");v.setTextViewText(R.id.body,"Погода не настроена")}
 else->{val i=c.registerReceiver(null,android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED));val l=i?.getIntExtra("level",0)?:0;val z=i?.getIntExtra("scale",100)?:100;val p=if(z>0)l*100/z else 0;v.setTextViewText(R.id.title,"Батарея");v.setTextViewText(R.id.body,"$p%")}
 };ids.forEach{m.updateAppWidget(it,v)}}
}
class ClockWidgetProvider:HubWidget(){override fun kind()="clock"}
class WeatherWidgetProvider:HubWidget(){override fun kind()="weather"}
class BatteryWidgetProvider:HubWidget(){override fun kind()="battery"}
