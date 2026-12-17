package local.eyepause;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class Home extends Activity {
 static int bg=0xff0a1018,card=0xff151e29,fg=0xfff1f6fa,sub=0xffa4b4c6,mint=0xff74e7d1,edge=0xff273440;
 final Handler h=new Handler(Looper.getMainLooper());
 final String[] modes={"Smart Auto","Reels only","Media buttons"};
 final String[] desc={"Switch between enabled players and short videos. Choose apps and delays in Smart controls. Other apps release the camera.","Use portrait, full-screen Instagram Reels with sound. EyePause checks for a Reel before tapping.","Use headset-style commands without Accessibility. Android chooses the player. Background music can activate detection."};
 SharedPreferences prefs;
 TextView heading,detail,start,modeName,access;
 TextView[] steps=new TextView[6];
 Artwork art;
 int last=-1;
 int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
 GradientDrawable round(int color,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;
 }
 void touch(View v,int color,int radius){
  v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33ffffff),round(color,radius),round(fg,radius)));
 }
 void pad(View v,int x,int y){v.setPadding(dp(x),dp(y),dp(x),dp(y));}
 <T extends View>T put(LinearLayout l,T v,int width,int height,int gap){
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(width<=0?width:dp(width),height<=0?height:dp(height));
  if(width==0)p.weight=1;
  if(l.getOrientation()==LinearLayout.HORIZONTAL)p.setMarginStart(dp(gap));else p.topMargin=dp(gap);
  l.addView(v,p);return v;
 }
 LinearLayout box(boolean row){
  LinearLayout l=new LinearLayout(this);l.setOrientation(row?0:1);if(row)l.setGravity(Gravity.CENTER_VERTICAL);return l;
 }
 TextView text(String s,int size,int color,boolean bold){
  TextView t=new TextView(this);t.setText(tr(s));t.setTextSize(size);t.setTextColor(color);t.setIncludeFontPadding(lang==1||s.equals("हिन्दी"));
  t.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",0));
  t.setLineSpacing(dp(2),1);return t;
 }
 TextView center(LinearLayout l,String s,int n,int color,int gap){
  TextView t=put(l,text(s,n,color,true),-1,-2,gap);t.setGravity(Gravity.CENTER);return t;
 }
 LinearLayout panel(LinearLayout l,int gap){
  LinearLayout p=put(l,box(false),-1,-2,gap);p.setBackground(round(card,23));pad(p,16,2);return p;
 }
 LinearLayout row(LinearLayout p,String icon,String title,int size){
  LinearLayout r=put(p,box(true),-1,-2,0);r.setMinimumHeight(dp(size));
  put(r,new Artwork(this,icon),23,23,0);put(r,text(title,16,fg,true),0,-2,12);return r;
 }
 void rule(LinearLayout p){View line=put(p,new View(this),-1,1,0);line.setBackgroundColor(edge);}
 TextView option(LinearLayout parent,String icon,String title,String summary,String key,boolean def){
  LinearLayout row=put(parent,box(true),-1,-2,0);pad(row,0,14);
  put(row,new Artwork(this,icon),23,23,0);
  LinearLayout lines=put(row,box(false),0,-2,12);
  put(lines,text(title,16,fg,true),-1,-2,0);
  TextView caption=put(lines,text(summary,13,sub,false),-1,-2,4);
  Switch sw=put(row,new Switch(this),-2,-2,8);sw.setChecked(prefs.getBoolean(key,def));
  int[][] states={{android.R.attr.state_checked},{}};
  sw.setThumbTintList(new ColorStateList(states,new int[]{mint,0xffadb8c6}));
  sw.setTrackTintList(new ColorStateList(states,new int[]{theme==1?0xff8edacf:0xff2a756d,theme==1?0xffcbd5df:0xff425063}));
  sw.setContentDescription(tr(title)+". "+tr(summary));
  sw.setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean(key,on).apply());
  row.setOnClickListener(v->sw.toggle());row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);return caption;
 }
 void delays(int val){
  for(int i=0;i<6;i++){
   TextView t=steps[i];boolean on=val==i;t.setSelected(on);t.setTextColor(on?buttonInk:sub);
   touch(t,on?mint:fill,14);
  }
 }
 int mode(){return prefs.getInt("mode",Modes.AUTO);}
 boolean needsAccess(){return mode()!=Modes.MEDIA&&Reels.service==null;}
 public void onCreate(Bundle saved){
  super.onCreate(saved);prefs=getSharedPreferences("settings",0);
  palette();
  boolean tutorial=(!prefs.contains("mode")&&!prefs.getBoolean("welcomed",false))||prefs.getBoolean("guideAgain",false);
  ScrollView root=new ScrollView(this);root.setBackgroundColor(bg);root.setVerticalScrollBarEnabled(false);
  root.setOnApplyWindowInsetsListener((v,w)->{Insets i=w.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   int margin=Math.max(0,(v.getResources().getDisplayMetrics().widthPixels-dp(570))/2);
   v.setPadding(i.left+margin,i.top,i.right+margin,i.bottom);return w;});
  LinearLayout main=box(false);main.setPadding(dp(20),dp(10),dp(20),dp(20));root.addView(main);setContentView(root);
  LinearLayout bar=put(main,box(true),-1,-2,0);
  put(bar,new Artwork(this,"logo"),31,31,0);
  put(bar,text("EyePause",23,fg,true),0,-2,9);
  FrameLayout gear=put(bar,new FrameLayout(this),48,48,0);touch(gear,card,24);
  gear.addView(new Artwork(this,"settings"),new FrameLayout.LayoutParams(dp(23),dp(23),Gravity.CENTER));
  gear.setContentDescription(tr("Settings"));gear.setOnClickListener(v->settings());
  LinearLayout hero=panel(main,14);GradientDrawable surface=new GradientDrawable(GradientDrawable.Orientation.TL_BR,theme==1?new int[]{0xffd6f4eb,0xffe0f4f6,0xffebedff}:theme==2?new int[]{0xff000000,0xff000000}:new int[]{0xff173235,0xff11232e,0xff171f30});
  surface.setCornerRadius(dp(26));surface.setStroke(dp(1),theme==1?0xffc3e0de:0xff284248);hero.setBackground(surface);
  hero.setPadding(dp(17),dp(15),dp(17),dp(17));
  art=put(hero,new Artwork(this,"hero"),-1,116,0);
  heading=center(hero,"Detection off",26,fg,8);
  detail=center(hero,"",14,sub,4);detail.setTypeface(Typeface.DEFAULT);
  start=center(hero,"",17,buttonInk,17);start.setMinHeight(dp(53));pad(start,8,10);
  start.setOnClickListener(v->toggle());
  LinearLayout controls=panel(main,16);
  LinearLayout modeRow=row(controls,"mode","Playback mode",64);touch(modeRow,Color.TRANSPARENT,12);
  modeName=put(modeRow,text(modes[mode()],15,mint,true),-2,-2,6);
  put(modeRow,new Artwork(this,"arrow"),18,18,6);modeRow.setOnClickListener(v->choose());
  rule(controls);
  row(controls,"time","Pause delay",54);
  LinearLayout values=put(controls,box(true),-1,-2,0);
  for(int i=0;i<6;i++){
   final int index=i;
   TextView t=steps[i]=put(values,text(i==0?"Instant":i+"s",14,fg,true),0,46,i==0?0:5);
   if(i==0)((LinearLayout.LayoutParams)t.getLayoutParams()).weight=1.6f;
   t.setGravity(Gravity.CENTER);t.setMaxLines(1);t.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   t.setContentDescription(i==0?"Instant pause":"Pause after "+i+" seconds");
   t.setOnClickListener(v->{prefs.edit().putInt("delay",index).apply();delays(index);});
  }
  delays(prefs.getInt("delay",2));controls.setPadding(dp(16),0,dp(16),dp(17));
  LinearLayout preferences=panel(main,14);
  resumeSummary=option(preferences,"resume","Fast auto-resume","Look back within "+duration()+" seconds","window",false);
  rule(preferences);
  option(preferences,"battery","Battery saver","Adapt camera and tracking speed","saver",true);
  rule(preferences);
  LinearLayout eyeRow=row(preferences,"logo","Eye tracking",60);
  gazeLabel=put(eyeRow,text("",14,mint,true),-2,-2,2);put(eyeRow,new Artwork(this,"arrow"),18,18,4);
  eyeRow.setOnClickListener(v->gazeSettings());
  rule(preferences);
  LinearLayout smart=row(preferences,"settings","Smart controls",58);
  overview=put(smart,text("",14,mint,true),-2,-2,2);put(smart,new Artwork(this,"arrow"),18,18,4);
  smart.setOnClickListener(v->rules());summary();
  TextView foot=center(main,"On-device processing    •    v1.0",12,sub,19);foot.setTypeface(Typeface.DEFAULT);
  if(tutorial){
   prefs.edit().putBoolean("welcomed",true).remove("guideAgain").apply();
   root.post(()->{if(!isFinishing()&&!isDestroyed())guide(0);});
  }
 }
 TextView gazeLabel;
 void updateGaze(){
  String level=new String[]{"Low","Balanced","High"}[prefs.getInt("sense",1)];
  gazeLabel.setText(tr((prefs.getBoolean("gaze",false)?"On":"Set up")+"  ·  "+level));
 }
 void startCalibration(){
  if(Watch.active){Toast.makeText(this,"Stop detection first, then calibrate.",Toast.LENGTH_LONG).show();return;}
  if(checkSelfPermission(Manifest.permission.CAMERA)!=0){requestPermissions(new String[]{Manifest.permission.CAMERA},31);return;}
  startActivity(new Intent(this,Calibrate.class));
 }
 void gazeSettings(){
  LinearLayout l=sheet("Eye tracking");
  put(l,text("Sensitivity",17,fg,true),-1,-2,12);
  put(l,text("Higher sensitivity reacts to smaller eye and head movements.",14,sub,false),-1,-2,6);
  LinearLayout levels=put(l,box(true),-1,-2,14);
  TextView[] opts=new TextView[3];
  for(int i=0;i<3;i++){
   int k=i;
   TextView t=opts[i]=put(levels,text(new String[]{"Low","Balanced","High"}[i],14,fg,true),0,-2,i==0?0:5);
   t.setGravity(Gravity.CENTER);t.setMinHeight(dp(48));
   t.setOnClickListener(v->{prefs.edit().putInt("sense",k).apply();highlight(opts,k);updateGaze();});
  }
  highlight(opts,prefs.getInt("sense",1));
  boolean calibrated=prefs.getBoolean("calibrated",false);
  if(calibrated)option(l,"logo","Eye gaze tracking","Use your saved profile","gaze",true);
  put(l,text("Personal calibration",17,fg,true),-1,-2,22);
  put(l,text("Hold the phone upright at your usual distance. Follow five dots without moving your head. Only calibration numbers are saved on this phone.",14,sub,false),-1,-2,7);
  put(l,text("Gaze is an estimate. Low light, glasses and changes in posture can affect it. Head detection stays available when the eyes are unclear.",14,sub,false),-1,-2,10);
  TextView go=button(l,Watch.active?"Stop detection & calibrate":calibrated?"Recalibrate":"Calibrate & enable gaze");
  go.setOnClickListener(v->{
   dialog.dismiss();
   if(Watch.paused){startService(new Intent(this,Watch.class).setAction("continue"));return;}
  if(Watch.active){stopService(new Intent(this,Watch.class));Watch.status="Detection off";h.postDelayed(()->{if(!isFinishing()&&hasWindowFocus())startCalibration();},500);}
   else startCalibration();
  });
  if(calibrated)button(l,"Remove saved profile").setOnClickListener(v->new AlertDialog.Builder(this).setMessage(tr("Remove calibration and return to head detection?")).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Remove"),(d,i)->{
   prefs.edit().remove("gx").remove("gy").remove("gw").remove("gh").remove("calibrated").remove("gaze").apply();dialog.dismiss();
  }).show());
  dialog.setOnDismissListener(v->updateGaze());dialog.show();
 }
 void highlight(TextView[] opts,int k){
  for(int i=0;i<opts.length;i++){opts[i].setSelected(i==k);opts[i].setTextColor(i==k?buttonInk:sub);touch(opts[i],i==k?mint:fill,14);}
 }
 void toggle(){
  if(Watch.active){stopService(new Intent(this,Watch.class));Watch.status="Detection off";return;}
  if(needsAccess()){settings();return;}
  if(checkSelfPermission(Manifest.permission.CAMERA)!=0){requestPermissions(new String[]{Manifest.permission.CAMERA},1);return;}
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=0&&!prefs.getBoolean("asked",false)){
   prefs.edit().putBoolean("asked",true).apply();requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},2);return;
  }
  startForegroundService(new Intent(this,Watch.class));
 }
 public void onRequestPermissionsResult(int code,String[] p,int[] r){
  super.onRequestPermissionsResult(code,p,r);
  if(code==31){if(r.length>0&&r[0]==0)startCalibration();else Watch.status="Allow camera in App info → Permissions";return;}
  if(!Watch.active&&(code==2||r.length>0&&r[0]==0))toggle();
  else if(!Watch.active)Watch.status="Allow camera in App info → Permissions";
 }
 Dialog dialog;
 LinearLayout sheet(String title){
  dialog=new Dialog(this,android.R.style.Theme_Material_Dialog_NoActionBar);
  Window w=dialog.getWindow();w.setGravity(Gravity.BOTTOM);w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
  ScrollView sc=new ScrollView(this);LinearLayout l=box(false);pad(l,20,20);l.setBackground(round(card,26));sc.addView(l);dialog.setContentView(sc);
  w.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(16),dp(530)),-2);
  LinearLayout bar=put(l,box(true),-1,-2,0);put(bar,text(title,22,fg,true),0,-2,0);
  TextView done=put(bar,text(title.equals("Welcome to EyePause")?"Skip":"Done",16,mint,true),-2,48,8);pad(done,10,0);done.setGravity(Gravity.CENTER);done.setOnClickListener(v->dialog.dismiss());
  return l;
 }
 void choose(){
  LinearLayout l=sheet("Playback mode");
  for(int i=0;i<3;i++){
   int k=i;boolean selected=mode()==i;
   LinearLayout item=put(l,box(false),-1,-2,9);pad(item,15,14);
   touch(item,selected?this.selected:fill,16);
   put(item,text(modes[i]+(selected?"    ✓":""),17,selected?mint:fg,true),-1,-2,0);
   put(item,text(desc[i],14,sub,false),-1,-2,6);
   item.setSelected(selected);
   item.setOnClickListener(v->{prefs.edit().putInt("mode",k).apply();modeName.setText(tr(modes[k]));dialog.dismiss();render();});
  }
  dialog.show();
 }
 TextView button(LinearLayout l,String s){
  TextView t=center(l,s,16,mint,14);touch(t,fill,15);pad(t,8,14);t.setMinHeight(dp(50));return t;
 }
 TextView overview, resumeSummary;
 int duration(){return Rules.seconds(prefs.getInt("duration",15));}
 void summary(){
  if(overview==null)return;
  int count=0;
  for(String pkg:players())if(prefs.getBoolean("use."+pkg,true))count++;
  overview.setText(tr(count+" apps  ·  "+duration()+"s"));
  resumeSummary.setText(tr("Look back within "+duration()+" seconds"));
 }
 java.util.List<String> players(){
  java.util.List<String> list=new java.util.ArrayList<>(java.util.Arrays.asList(Rules.packages));
  for(String key:prefs.getAll().keySet())if(key.startsWith("extra.")&&prefs.getBoolean(key,false)&&!list.contains(key.substring(6)))list.add(key.substring(6));
  return list;
 }
 String delayName(int n){return n<0?"Default":n==0?"Instant":n+" sec";}
 void appRow(LinearLayout l,String pkg){
  LinearLayout line=put(l,box(true),-1,-2,4);line.setMinimumHeight(dp(56));
  CheckBox check=put(line,new CheckBox(this),0,-2,0);check.setText(Rules.name(pkg));check.setTextSize(15);check.setTextColor(fg);
  check.setButtonTintList(ColorStateList.valueOf(mint));check.setMinHeight(dp(48));check.setChecked(prefs.getBoolean("use."+pkg,true));
  TextView delayBtn=put(line,text(delayName(prefs.getInt("delay."+pkg,-1)),14,mint,true),84,46,5);
  touch(delayBtn,fill,13);delayBtn.setGravity(Gravity.CENTER);
  delayBtn.setEnabled(check.isChecked());delayBtn.setAlpha(check.isChecked()?1:.4f);
  check.setOnCheckedChangeListener((b,on)->{
   prefs.edit().putBoolean("use."+pkg,on).apply();delayBtn.setEnabled(on);delayBtn.setAlpha(on?1:.4f);summary();
  });
  delayBtn.setOnClickListener(v->{
   String[] names={"Use default","Instant","1 second","2 seconds","3 seconds","4 seconds","5 seconds"};
   for(int n=0;n<names.length;n++)names[n]=tr(names[n]);new AlertDialog.Builder(this).setTitle(tr(Rules.name(pkg)+" • Pause delay")).setSingleChoiceItems(names,prefs.getInt("delay."+pkg,-1)+1,(d,i)->{
    prefs.edit().putInt("delay."+pkg,i-1).apply();delayBtn.setText(tr(delayName(i-1)));d.dismiss();
   }).setNegativeButton(tr("Cancel"),null).show();
  });
  if(prefs.getBoolean("extra."+pkg,false)){
   TextView remove=put(line,text("×",21,sub,true),39,48,1);remove.setGravity(Gravity.CENTER);remove.setContentDescription("Remove "+pkg);
   remove.setOnClickListener(v->{prefs.edit().remove("extra."+pkg).remove("use."+pkg).remove("delay."+pkg).apply();l.removeView(line);summary();});
  }
 }
 void addPackage(String pkg){
  if(pkg==null||!pkg.matches("[a-zA-Z0-9_]+(\\.[a-zA-Z0-9_]+)+")||pkg.equals(getPackageName())){
   Toast.makeText(this,"Choose a valid player app",Toast.LENGTH_LONG).show();return;
  }
  SharedPreferences.Editor edit=prefs.edit().putBoolean("use."+pkg,true);
  if(!players().contains(pkg))edit.putBoolean("extra."+pkg,true);
  edit.apply();summary();
 }
 void manualPackage(){
  EditText entry=new EditText(this);entry.setSingleLine();entry.setHint("com.example.player");
  new AlertDialog.Builder(this).setTitle(tr("Media player package")).setView(entry).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Add"),(d,i)->{
   addPackage(entry.getText().toString().trim());dialog.dismiss();rules();
  }).show();
 }
 protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);
  if(code!=93)return;
  if(result==RESULT_OK&&data!=null&&data.getComponent()!=null)addPackage(data.getComponent().getPackageName());
  rules();
 }
 void rules(){
  LinearLayout l=sheet("Smart controls");
  put(l,text("Auto-resume window",17,fg,true),-1,-2,14);
  put(l,text("With Fast auto-resume on, the camera stays active for up to this long after EyePause pauses a video.",14,sub,false),-1,-2,6);
  LinearLayout times=put(l,box(true),-1,-2,12);
  TextView[] opts=new TextView[Rules.times.length];int current=2;
  for(int i=0;i<opts.length;i++){
   final int k=i;
   if(duration()==Rules.times[i])current=i;
   TextView t=opts[i]=put(times,text(Rules.times[i]+"s",14,fg,true),0,48,i==0?0:5);
   t.setGravity(Gravity.CENTER);
   t.setOnClickListener(v->{prefs.edit().putInt("duration",Rules.times[k]).apply();highlight(opts,k);summary();});
  }
  highlight(opts,current);
  option(l,"battery","Bluetooth audio only","Wait for connected Bluetooth headphones or a speaker","btOnly",false);
  rule(l);
  put(l,text("Smart Auto players",17,fg,true),-1,-2,15);
  put(l,text("Check the apps you want to use. Tap a delay to override the home setting. Manual modes ignore this list.",14,sub,false),-1,-2,6);
  for(String pkg:players())appRow(l,pkg);
  button(l,"Add a media player").setOnClickListener(v->{
   Intent main=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
   try{startActivityForResult(new Intent(Intent.ACTION_PICK_ACTIVITY).putExtra(Intent.EXTRA_INTENT,main),93);dialog.dismiss();}
   catch(ActivityNotFoundException|SecurityException ex){manualPackage();}
  });
  button(l,"Add by package name").setOnClickListener(v->manualPackage());
  put(l,text("Added players use media buttons. Android chooses the receiver. Keep one player active.",14,sub,false),-1,-2,12);
  put(l,text("Manual pause protection",16,fg,true),-1,-2,18);
  put(l,text("Only pauses initiated by EyePause qualify for resume. A detected click in YouTube or Instagram, or a Bluetooth audio connection change, cancels a pending resume. Some controls may not report clicks.",14,sub,false),-1,-2,6);
  dialog.setOnDismissListener(v->summary());dialog.show();
 }
 int theme,lang,fill,selected,buttonInk;
 String tr(String s){return Words.tr(lang,s);}
 void palette(){
  theme=prefs.getInt("theme",0);lang=Words.lang(this);
  bg=theme==1?0xfff1f5f7:theme==2?0xff000000:0xff0a1018;
  card=theme==1?0xffffffff:theme==2?0xff0c0c0e:0xff151e29;
  fg=theme==1?0xff11232d:0xfff1f6fa;
  sub=theme==1?0xff465a6e:0xffa4b4c6;
  mint=theme==1?0xff006c60:0xff74e7d1;
  edge=theme==1?0xffd5e3e9:theme==2?0xff262628:0xff273440;
  fill=theme==1?0xffe5eff2:theme==2?0xff1c1c20:0xff21323f;
  selected=theme==1?0xffd0f3ec:theme==2?0xff102826:0xff1d3c40;
  buttonInk=theme==1?0xffffffff:0xff071118;
  getWindow().getDecorView().setSystemUiVisibility(theme==1?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
 }
 void appearance(){
  LinearLayout l=sheet("Appearance");
  put(l,text("Theme",17,fg,true),-1,-2,10);
  select(l,new String[]{"Dark","Light","AMOLED"},theme,"theme");
  put(l,text("Language",17,fg,true),-1,-2,21);
  select(l,new String[]{"English","हिन्दी","Hinglish"},lang,"language");
  dialog.show();
 }
 void select(LinearLayout l,String[] names,int chosen,String key){
  LinearLayout r=put(l,box(true),-1,-2,12);
  TextView[] options=new TextView[3];
  for(int i=0;i<3;i++){
   int index=i;
   TextView t=options[i]=put(r,text(names[i],15,fg,true),0,-2,i==0?0:6);
   t.setGravity(Gravity.CENTER);t.setMinHeight(dp(52));
   t.setOnClickListener(v->{
    if(index==chosen)return;
    prefs.edit().putInt(key,index).apply();
    dialog.dismiss();Watch.appearance(this);recreate();
   });
  }
  highlight(options,chosen);
 }
 void guide(int step){
  String[] headings={"Look away to pause","Choose your players","Make it yours"};
  String[] messages={"Face the camera for a second, then look away. Turn on Fast auto-resume to play when you look back. Camera frames stay on your phone.","Smart Auto uses Accessibility to check the active app and tap Reels or Shorts. These permissions allow screen access and taps. Choose Media buttons to use EyePause without Accessibility.","Choose a pause delay. For eye-only control, follow five dots in Eye tracking. Add the widget or tile from Settings for quick access."};
  LinearLayout l=sheet("Welcome to EyePause");
  Artwork illustration=put(l,new Artwork(this,"hero"),-1,104,8);
  illustration.active=step!=0;illustration.animateEye(true);
  center(l,(step+1)+"  /  3",13,mint,12);
  center(l,headings[step],23,fg,9);
  TextView body=center(l,messages[step],16,sub,12);body.setTypeface(Typeface.DEFAULT);
  TextView next=button(l,step==2?"Get started":"Next");touch(next,mint,15);next.setTextColor(buttonInk);
  next.setOnClickListener(v->{dialog.dismiss();if(step<2)guide(step+1);});
  if(step>0)button(l,"Back").setOnClickListener(v->{dialog.dismiss();guide(step-1);});
  else button(l,"Language").setOnClickListener(v->{dialog.dismiss();prefs.edit().putBoolean("guideAgain",true).apply();appearance();});
  dialog.show();
 }
 void pin(){
  android.appwidget.AppWidgetManager m=getSystemService(android.appwidget.AppWidgetManager.class);
  if(m==null||!m.isRequestPinAppWidgetSupported()||!m.requestPinAppWidget(new ComponentName(this,Panel.class),null,null))
   Toast.makeText(this,tr("Add EyePause from your launcher’s Widgets menu."),Toast.LENGTH_LONG).show();
 }
 void settings(){
  LinearLayout l=sheet("Settings");
  button(l,tr("Appearance")+"  ·  "+new String[]{"English","हिन्दी","Hinglish"}[lang]).setOnClickListener(v->{dialog.dismiss();appearance();});
  button(l,"Setup guide").setOnClickListener(v->{dialog.dismiss();guide(0);});
  button(l,"Add home screen widget").setOnClickListener(v->{dialog.dismiss();pin();});
  option(l,"mode","YouTube Shorts","Smart Auto can tap full-screen Shorts","shorts",true);
  rule(l);
  option(l,"logo","Low-light assist","Adjust exposure in dim scenes","light",true);
  rule(l);
  put(l,text("Heat control",17,fg,true),-1,-2,16);
  put(l,text("EyePause slows tracking as the phone warms up. Severe thermal throttling switches the camera off until the system stays below severe for 30 seconds.",14,sub,false),-1,-2,5);
  put(l,text("Quick Settings",17,fg,true),-1,-2,16);
  put(l,text("Switch detection on or off without leaving your video. Locking the phone stops detection.",14,sub,false),-1,-2,5);
  button(l,"Add EyePause tile").setOnClickListener(v->{dialog.dismiss();quick();});
  put(l,text("Accessibility",17,fg,true),-1,-2,21);
  put(l,text("Smart Auto checks the active app. EyePause Reels can read Instagram and YouTube controls and tap a Reel or Short. A layout change can cause a wrong tap. Use full-screen Reels and Shorts in portrait with sound.",14,sub,false),-1,-2,5);
  button(l,Reels.service==null?"Open Accessibility settings":"Enabled  •  Manage access").setOnClickListener(v->{dialog.dismiss();startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));});
  put(l,text("Camera & privacy",17,fg,true),-1,-2,21);
  put(l,text("Face detection runs on your phone. Media audio, including music, can activate the camera. Fast auto-resume keeps it on for your chosen time after an automatic pause. The player receiving Play can change.",14,sub,false),-1,-2,5);
  button(l,"App permissions").setOnClickListener(v->{dialog.dismiss();startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName())));});
  dialog.show();
 }
 void quick(){
  String hint="Edit your Quick panel and drag EyePause into the active tiles.";
  if(Build.VERSION.SDK_INT<33){Toast.makeText(this,hint,Toast.LENGTH_LONG).show();return;}
  try{
   getSystemService(StatusBarManager.class).requestAddTileService(new ComponentName(this,Quick.class),"EyePause",android.graphics.drawable.Icon.createWithResource(this,R.drawable.eye),getMainExecutor(),code->{
    String msg=code==StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED?"EyePause added":code==StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED?"Already in Quick Settings":hint;
    Toast.makeText(this,msg,Toast.LENGTH_LONG).show();
   });
  }catch(RuntimeException e){Toast.makeText(this,hint,Toast.LENGTH_LONG).show();}
 }
 void render(){
  boolean on=Watch.active;int state=Watch.paused?3:on?1:needsAccess()?2:0;
  if(last!=state){
   heading.setText(tr(state==3?"Detection paused":on?"Detection on":state==2?"Setup needed":"Detection off"));
   start.setText(tr(state==3?"Resume detection":on?"Stop detection":state==2?"Review access":"Start detection"));
   touch(start,state==1?(theme==1?0xffa34122:0xffffbb9e):mint,17);
   art.active=state==1;art.invalidate();last=state;
  }
  String message=Watch.status;
  if(state==2)message="Enable Accessibility or use Media buttons.";
  else if(!on&&(message.equals("Ready for setup")||message.equals("Detection off")||message.startsWith("Enable EyePause")))message="Look away to pause your video.";
  message=tr(message);if(!message.contentEquals(detail.getText()))detail.setText(message);
 }
 Runnable tick=new Runnable(){public void run(){render();h.postDelayed(this,600);}};
 protected void onResume(){super.onResume();updateGaze();Panel.sync(this);art.animateEye(true);tick.run();}
 protected void onPause(){art.animateEye(false);h.removeCallbacks(tick);super.onPause();}
 protected void onDestroy(){if(dialog!=null)dialog.dismiss();super.onDestroy();}
}








