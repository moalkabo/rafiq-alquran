package com.mohamedgomaa.rafiq;
import android.app.*;import android.content.*;import android.content.pm.PackageInstaller;import android.provider.Settings;import android.graphics.*;import android.net.Uri;import android.media.MediaPlayer;import android.os.*;import android.speech.RecognizerIntent;import android.text.*;import android.view.*;import android.widget.*;
import java.io.*;import java.net.*;import java.util.*;
public class MainActivity extends Activity{
 SharedPreferences p;
  static final java.util.LinkedHashMap<Integer,Bitmap> CACHE=new java.util.LinkedHashMap<Integer,Bitmap>(6,0.75f,true){protected boolean removeEldestEntry(java.util.Map.Entry<Integer,Bitmap> e){return size()>3;}};
 List<String[]> surahs=new ArrayList<>(),ayahs=new ArrayList<>();
 int GREEN=0xFF1D6A56,FOREST=0xFF123F35,CREAM=0xFFF5F1E8,GOLD=0xFFC6A66B,CARD=0xFFFFFDF8,MUTED=0xFF77766E;
 protected void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("rafiq",0);load();home();checkUpdate();}
 void load(){try{BufferedReader r=new BufferedReader(new InputStreamReader(getAssets().open("surahs.txt"),"UTF-8"));String l;while((l=r.readLine())!=null)surahs.add(l.split("\\|"));r=new BufferedReader(new InputStreamReader(getAssets().open("quran.txt"),"UTF-8"));while((l=r.readLine())!=null)ayahs.add(l.split("\\|",4));}catch(Exception e){}}
 ScrollView scroll(View v){ScrollView s=new ScrollView(this);s.setBackgroundColor(CREAM);s.addView(v);return s;}
 LinearLayout col(int pad){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(pad,pad,pad,pad);l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);return l;}
 TextView tv(String t,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setLineSpacing(0,1.5f);if(bold)v.setTypeface(Typeface.DEFAULT_BOLD);return v;}
 android.graphics.drawable.GradientDrawable round(int color,int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
 Button btn(String t,Runnable r){Button b=new Button(this);b.setText(t);b.setTextSize(16);b.setTextColor(Color.WHITE);b.setTypeface(Typeface.DEFAULT_BOLD);b.setBackground(round(GREEN,42));b.setPadding(24,26,24,26);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,9,0,9);b.setLayoutParams(lp);b.setOnClickListener(v->r.run());return b;}
 Button cardBtn(String icon,String title,String sub,Runnable r){Button b=new Button(this);b.setText(icon+"  "+title+"\n"+sub);b.setTextSize(16);b.setTextColor(FOREST);b.setTypeface(Typeface.DEFAULT_BOLD);b.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);b.setBackground(round(CARD,48));b.setPadding(34,30,34,30);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,8,0,8);b.setLayoutParams(lp);b.setOnClickListener(v->r.run());return b;}
 LinearLayout card(int color){LinearLayout l=col(42);l.setBackground(round(color,58));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,14,0,14);l.setLayoutParams(lp);return l;}
 void home(){LinearLayout l=col(44);
  l.addView(tv("📖  رفيق القرآن",27,FOREST,true));
  l.addView(tv("رفيق يومك إلى كتاب الله",14,MUTED,false));
  int done=Math.max(0,Math.min(604,p.getInt("done",0)));int days=p.getInt("days",30);if(days!=7&&days!=15&&days!=30&&days!=60)days=30;
  LinearLayout welcome=card(FOREST);
  welcome.addView(tv("وردك اليومي",13,0xFFE3C991,true));
  TextView verse=tv("﴿ وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا ﴾",23,Color.WHITE,true);verse.setGravity(Gravity.CENTER);welcome.addView(verse);
  welcome.addView(tv("خطوة صغيرة كل يوم… وأثر يبقى في القلب.",13,0xFFD8E2DC,false));
  welcome.addView(tv("تقدم الختمة  "+(done*100/604)+"٪  •  "+done+" من 604 صفحة • خطة "+days+" يوماً",15,0xFFE3C991,true));
  ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(604);bar.setProgress(done);welcome.addView(bar);
  Button open=new Button(this);open.setText("افتح المصحف");open.setTextColor(FOREST);open.setTypeface(Typeface.DEFAULT_BOLD);open.setBackground(round(0xFFE8D7B4,36));open.setPadding(20,24,20,24);open.setOnClickListener(v->mushaf(p.getInt("lastPage",1)));welcome.addView(open);
  l.addView(welcome);
  l.addView(tv("مساحتك مع القرآن",19,FOREST,true));
  l.addView(tv("اختر ما تريد أن تبدأ به اليوم",13,MUTED,false));
  l.addView(cardBtn("🕌","المصحف الشريف","604 صفحة مصورة • تقليب يمين وشمال دون إنترنت",()->mushaf(p.getInt("lastPage",1))));
  l.addView(cardBtn("🏁","الختمة والورد","خطتك اليومية",this::khatma));
  l.addView(cardBtn("🎓","الحفظ والمراجعة","ثبّت حفظك",this::memorize));
  l.addView(cardBtn("🎙","التسميع","راجع تلاوتك",this::tasmee));
  l.addView(cardBtn("🎧","التلاوات","استمع وتدبّر",this::audio));
  l.addView(cardBtn("⚙","الإعدادات والمصدر","التذكير والنسخة الاحتياطية",this::settings));
  LinearLayout trust=card(0xFFECE6D9);trust.addView(tv("✓ نحرص على عرض القرآن من مصدر موثوق دون إعادة صياغة أو تعديل للنص، مع توضيح مصدر البيانات.",13,0xFF555348,false));l.addView(trust);
  l.addView(tv("صنع بواسطة محمد جمعة — صدقة جارية\nالنص العثماني الكامل 6236 آية دون إنترنت",13,MUTED,false));
  setContentView(scroll(l));}
 String norm(String v){return v.trim().replaceAll("[\\u064B-\\u065F\\u0670]","").replace('\u0623','\u0627').replace('\u0625','\u0627').replace('\u0622','\u0627').replace('\u0671','\u0627').replace('\u0649','\u064A').replace('\u0629','\u0647').replaceAll("\\s+"," ");}
 void quran(String q){LinearLayout l=col(36);l.addView(tv("المصحف الشريف",26,GREEN,true));
  EditText e=new EditText(this);e.setHint("ابحث عن سورة...");e.setText(q);l.addView(e);
  l.addView(btn("بحث",()->quran(e.getText().toString().trim())));
  l.addView(btn("آخر موضع قراءة",()->{int ls=p.getInt("lastSurah",p.getInt("last",1)),la=p.getInt("lastAyah",1);reader(ls,surahs.get(ls-1)[1],la);}));
  l.addView(btn("علاماتي المرجعية",this::bookmarks));
  EditText pg=new EditText(this);pg.setHint("رقم الصفحة (1-604)");pg.setInputType(2);l.addView(pg);
  l.addView(btn("فتح الصفحة",()->openCollection("page",pg.getText().toString(),604)));
  EditText jz=new EditText(this);jz.setHint("رقم الجزء (1-30)");jz.setInputType(2);l.addView(jz);
  l.addView(btn("فتح الجزء",()->openCollection("juz",jz.getText().toString(),30)));
  EditText hz=new EditText(this);hz.setHint("رقم الحزب (1-60)");hz.setInputType(2);l.addView(hz);
  l.addView(btn("فتح الحزب",()->openCollection("hizb",hz.getText().toString(),60)));
  String nq=norm(q);boolean found=false;for(String[] s:surahs){if(!nq.isEmpty()&&!norm(s[1]).contains(nq)&&!s[0].equals(nq))continue;found=true;
   l.addView(btn(s[0]+". سورة "+s[1]+" — "+s[3]+" • "+s[2]+" آية",()->mushaf(surahPage(Integer.parseInt(s[0])))));}
  if(!found)l.addView(tv("لا توجد سورة مطابقة لبحثك",18,0xFF884444,true));l.addView(btn("رجوع",this::home));setContentView(scroll(l));}
 void reader(int num,String name){reader(num,name,1);}
 void reader(int num,String name,int startAyah){LinearLayout l=col(42);l.addView(tv("سورة "+name,28,GREEN,true));
  int fs=p.getInt("fontSize",24);
  l.addView(btn("خط أكبر",()->{p.edit().putInt("fontSize",Math.min(34,fs+2)).apply();reader(num,name,startAyah);}));
  l.addView(btn("خط أصغر",()->{p.edit().putInt("fontSize",Math.max(18,fs-2)).apply();reader(num,name,startAyah);}));
  for(String[] a:ayahs)if(Integer.parseInt(a[0])==num)l.addView(ayahTile(a,fs,Integer.parseInt(a[1])==startAyah));
  l.addView(btn("رجوع للفهرس",()->quran("")));setContentView(scroll(l));}
 View ayahTile(String[] a,int fs,boolean highlight){LinearLayout box=col(30);box.setBackground(round(highlight?0xFFFFF3DD:CARD,42));LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(-1,-2);blp.setMargins(0,8,0,8);box.setLayoutParams(blp);
  TextView t=tv(a[3]+" \uFD3F"+a[1]+"\uFD3E",fs,0xFF222222,false);t.setLineSpacing(0,1.9f);box.addView(t);
  int sn=Integer.parseInt(a[0]),an=Integer.parseInt(a[1]);
  box.addView(tv("سورة "+surahs.get(sn-1)[1]+" • آية "+an+" • صفحة "+a[2],13,0xFF777777,false));
  boolean saved=isBookmarked(sn,an);
  box.addView(btn(saved?"إزالة علامة الآية "+an:"حفظ علامة الآية "+an,()->{toggleBookmark(sn,an);saveLast(sn,an);Toast.makeText(this,isBookmarked(sn,an)?"تم حفظ العلامة":"تمت إزالة العلامة",0).show();reader(sn,surahs.get(sn-1)[1],an);}));
  t.setOnClickListener(v->{saveLast(sn,an);Toast.makeText(this,"تم حفظ آخر موضع: "+surahs.get(sn-1)[1]+" آية "+an,0).show();});
  return box;}
 void saveLast(int sn,int an){p.edit().putInt("last",sn).putInt("lastSurah",sn).putInt("lastAyah",an).apply();}
 java.util.Set<String> bookmarkSet(){java.util.Set<String> set=new java.util.HashSet<>();String raw=p.getString("bookmarks","");if(!raw.isEmpty())set.addAll(Arrays.asList(raw.split(",")));return set;}
 boolean isBookmarked(int sn,int an){return bookmarkSet().contains(sn+":"+an);}
 void toggleBookmark(int sn,int an){java.util.Set<String> set=bookmarkSet();String k=sn+":"+an;if(set.contains(k))set.remove(k);else set.add(k);p.edit().putString("bookmarks",String.join(",",set)).apply();}
 void bookmarks(){LinearLayout l=col(42);l.addView(tv("علاماتي المرجعية",26,GREEN,true));
  java.util.Set<String> set=bookmarkSet();int fs=p.getInt("fontSize",24);boolean any=false;
  for(String[] a:ayahs)if(set.contains(a[0]+":"+a[1])){any=true;l.addView(ayahTile(a,fs,false));}
  if(!any)l.addView(tv("لم تحفظ أي آية بعد. افتح سورة واضغط حفظ علامة تحت الآية.",17,0xFF666666,false));
  l.addView(btn("رجوع للمصحف",()->quran("")));setContentView(scroll(l));}
 static final int[][] HIZB={{1,1},{2,75},{2,142},{2,203},{2,253},{3,15},{3,93},{3,171},{4,24},{4,88},{4,148},{5,27},{5,82},{6,36},{6,111},{7,1},{7,88},{7,171},{8,41},{9,34},{9,93},{10,26},{11,6},{11,84},{12,53},{13,19},{15,1},{16,51},{17,1},{17,99},{18,75},{20,1},{21,1},{22,1},{23,1},{24,21},{25,21},{26,111},{27,56},{28,51},{29,46},{31,22},{33,31},{34,24},{36,28},{37,145},{39,32},{40,41},{41,47},{43,24},{46,1},{48,18},{51,31},{55,1},{58,1},{62,1},{67,1},{72,1},{78,1},{87,1}};
 int ayahIndex(int sn,int an){for(int i=0;i<ayahs.size();i++){String[] a=ayahs.get(i);if(Integer.parseInt(a[0])==sn&&Integer.parseInt(a[1])==an)return i;}return 0;}
 void openCollection(String mode,String raw,int max){int v;try{v=Integer.parseInt(raw.trim());}catch(Exception e){Toast.makeText(this,"اكتب رقماً من 1 إلى "+max,0).show();return;}if(v<1||v>max){Toast.makeText(this,"اكتب رقماً من 1 إلى "+max,0).show();return;}if(mode.equals("page"))mushaf(v);else if(mode.equals("juz"))mushaf(pageOfAyah(HIZB[(v-1)*2][0],HIZB[(v-1)*2][1]));else mushaf(pageOfAyah(HIZB[v-1][0],HIZB[v-1][1]));}
 void collection(String mode,int v){LinearLayout l=col(42);String title=mode.equals("page")?"صفحة "+v:mode.equals("juz")?"الجزء "+v:"الحزب "+v;
  l.addView(tv(title,26,GREEN,true));int fs=p.getInt("fontSize",24);
  int from=0,to=ayahs.size();
  if(mode.equals("hizb")){from=ayahIndex(HIZB[v-1][0],HIZB[v-1][1]);to=v<60?ayahIndex(HIZB[v][0],HIZB[v][1]):ayahs.size();}
  if(mode.equals("juz")){int h=(v-1)*2;from=ayahIndex(HIZB[h][0],HIZB[h][1]);to=v<30?ayahIndex(HIZB[h+2][0],HIZB[h+2][1]):ayahs.size();}
  for(int i=from;i<to;i++){String[] a=ayahs.get(i);if(mode.equals("page")&&Integer.parseInt(a[2])!=v)continue;l.addView(ayahTile(a,fs,false));}
  int max=mode.equals("page")?604:mode.equals("juz")?30:60;
  if(v>1)l.addView(btn("السابق",()->collection(mode,v-1)));
  if(v<max)l.addView(btn("التالي",()->collection(mode,v+1)));
  l.addView(btn("رجوع للمصحف",()->quran("")));setContentView(scroll(l));}
 void khatma(){LinearLayout l=col(42);int days=p.getInt("days",30);if(days!=7&&days!=15&&days!=30&&days!=60)days=30;int done=Math.max(0,Math.min(604,p.getInt("done",0)));
  l.addView(tv("الختمة والورد",26,GREEN,true));l.addView(tv("الخطة: "+days+" يوماً\nأنجزت "+done+" من 604 صفحة\nالورد المقترح: "+Math.max(1,(604-done+days-1)/days)+" صفحة يومياً",18,0xFF333333,false));
  for(int d:new int[]{7,15,30,60})l.addView(btn("خطة "+d+" يوم",()->{p.edit().putInt("days",d).apply();khatma();}));
  l.addView(btn("+ صفحة منجزة",()->{p.edit().putInt("done",Math.min(604,done+1)).apply();khatma();}));
  l.addView(btn("+ 5 صفحات",()->{p.edit().putInt("done",Math.min(604,done+5)).apply();khatma();}));
  l.addView(btn("إعادة بدء الختمة",()->new AlertDialog.Builder(this).setTitle("إعادة بدء الختمة؟").setMessage("سيتم تصفير الصفحات المنجزة وبدء الحساب من جديد.").setPositiveButton("إعادة البدء",(d,w)->{p.edit().putInt("done",0).apply();khatma();}).setNegativeButton("إلغاء",null).show()));
  l.addView(btn("رجوع",this::home));setContentView(scroll(l));}
 void memorize(){LinearLayout l=col(42);l.addView(tv("الحفظ والمراجعة",26,GREEN,true));
  l.addView(tv("جلسات مسجلة: "+p.getInt("sessions",0),18,0xFF333333,false));
  EditText sn=new EditText(this);sn.setHint("رقم السورة (1-114)");sn.setInputType(2);l.addView(sn);
  EditText from=new EditText(this);from.setHint("من آية");from.setInputType(2);l.addView(from);
  EditText to=new EditText(this);to.setHint("إلى آية");to.setInputType(2);l.addView(to);
  EditText note=new EditText(this);note.setHint("ملاحظة (اختياري)");l.addView(note);
  l.addView(btn("تسجيل جلسة مراجعة",()->{try{int n=Integer.parseInt(sn.getText().toString().trim()),a=Integer.parseInt(from.getText().toString().trim()),b=Integer.parseInt(to.getText().toString().trim());if(n<1||n>114)throw new Exception();String[] surah=surahs.get(n-1);int verses=Integer.parseInt(surah[2]);if(a<1||b<a||b>verses){Toast.makeText(this,"أدخل نطاق آيات صحيحاً من 1 إلى "+verses,1).show();return;}String log=p.getString("sessionLog","");String entry=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date())+"|"+surah[1]+"|"+a+"|"+b+"|"+note.getText().toString().trim().replace("|","-").replace("\n"," ");p.edit().putInt("sessions",p.getInt("sessions",0)+1).putString("sessionLog",entry+(log.isEmpty()?"":"\n"+log)).apply();Toast.makeText(this,"تم تسجيل مراجعة سورة "+surah[1]+" من الآية "+a+" إلى "+b,1).show();memorize();}catch(Exception ex){Toast.makeText(this,"أدخل رقم سورة صحيحاً من 1 إلى 114 ونطاق آيات صحيحاً",1).show();}}));
  l.addView(tv("\nسجل جلسات الحفظ والمراجعة",20,GREEN,true));
  String log=p.getString("sessionLog","");if(log.isEmpty())l.addView(tv("لا توجد جلسات مسجلة بعد",16,0xFF666666,false));
  else for(String line:log.split("\n")){String[] f=line.split("\\|",5);if(f.length>=4)l.addView(tv("• "+f[0]+" — سورة "+f[1]+" من الآية "+f[2]+" إلى "+f[3]+(f.length>4&&!f[4].isEmpty()?"\nملاحظة: "+f[4]:""),16,0xFF333333,false));}
  if(!log.isEmpty())l.addView(btn("مسح سجل الجلسات",()->new AlertDialog.Builder(this).setTitle("مسح السجل؟").setMessage("سيتم حذف سجل الجلسات من هاتفك.").setPositiveButton("مسح",(d,w)->{p.edit().remove("sessionLog").putInt("sessions",0).apply();memorize();}).setNegativeButton("إلغاء",null).show()));
  l.addView(btn("فتح المصحف",()->quran("")));
  l.addView(btn("رجوع",this::home));setContentView(scroll(l));}
 MediaPlayer player;
 void audio(){LinearLayout l=col(42);l.addView(tv("التلاوات الصوتية",26,GREEN,true));
  l.addView(tv("أدخل رابط ملف صوتي مباشر تملك حق استخدامه أو من مصدر يتيح التشغيل المباشر. لا يضم التطبيق تسجيلات غير متحقق من حقوقها.",17,0xFF444444,false));
  EditText url=new EditText(this);url.setHint("https://...");url.setText(p.getString("audioUrl",""));l.addView(url);
  TextView status=tv("",16,GREEN,true);l.addView(status);
  l.addView(btn("تحميل وتشغيل التلاوة",()->{String u=url.getText().toString().trim();if(!(u.startsWith("https://")||u.startsWith("http://"))){Toast.makeText(this,"أدخل رابط صوت مباشر يبدأ بـ https://",1).show();return;}p.edit().putString("audioUrl",u).apply();status.setText("جارٍ التحميل...");new Thread(()->{try{if(player!=null){player.release();}player=new MediaPlayer();player.setDataSource(u);player.prepare();player.start();runOnUiThread(()->status.setText("يتم التشغيل الآن")); }catch(Exception e){runOnUiThread(()->status.setText("تعذر فتح الملف الصوتي، تحقق من الرابط والاتصال"));}}).start();}));
  l.addView(btn("إيقاف مؤقت / استئناف",()->{try{if(player!=null){if(player.isPlaying())player.pause();else player.start();}}catch(Exception ignored){}}));
  l.addView(btn("إيقاف",()->{try{if(player!=null){player.stop();player.release();player=null;status.setText("توقف التشغيل");}}catch(Exception ignored){}}));
  l.addView(tv("قائمة القراء والتنزيلات ستُفعّل بعد اعتماد مصادر صوتية موثوقة والتحقق من حقوقها.",15,0xFF666666,false));
  l.addView(btn("رجوع",this::home));setContentView(scroll(l));}
 void tasmee(){LinearLayout l=col(42);l.addView(tv("التسميع الصوتي",26,GREEN,true));
  l.addView(tv("اضغط وسمّع، وسيظهر النص الذي تعرّف عليه هاتفك لمراجعته بنفسك. لا يحكم التطبيق على التجويد.",17,0xFF444444,false));
  TextView out=tv(p.getString("tasmee",""),20,0xFF222222,false);out.setId(99);l.addView(out);
  l.addView(tv("\nمقارنة نصية أولية",20,GREEN,true));
  l.addView(tv("اختر السورة ونطاق الآيات، وسيقارن التطبيق النص المتعرف عليه بنص الآيات لعرض الكلمات المختلفة فقط. ليست حكماً على التجويد أو صحة التلاوة.",16,0xFF444444,false));
  EditText cs=new EditText(this);cs.setHint("رقم السورة (1-114)");cs.setInputType(2);l.addView(cs);
  EditText cf=new EditText(this);cf.setHint("من آية");cf.setInputType(2);l.addView(cf);
  EditText ct=new EditText(this);ct.setHint("إلى آية");ct.setInputType(2);l.addView(ct);
  TextView cmp=tv("",17,0xFF333333,false);l.addView(cmp);
  l.addView(btn("قارن بالنص",()->{try{int n=Integer.parseInt(cs.getText().toString().trim()),a=Integer.parseInt(cf.getText().toString().trim()),b=Integer.parseInt(ct.getText().toString().trim());StringBuilder ref=new StringBuilder();for(String[] v:ayahs){int sn=Integer.parseInt(v[0]),an=Integer.parseInt(v[1]);if(sn==n&&an>=a&&an<=b)ref.append(v[3]).append(" ");}if(ref.length()==0){cmp.setText("أدخل سورة ونطاق آيات صحيحين");return;}cmp.setText(compareText(ref.toString(),p.getString("tasmee","")));}catch(Exception e){cmp.setText("أدخل أرقاماً صحيحة");}}));
  l.addView(btn("ابدأ التسميع",()->{try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ar-EG");i.putExtra(RecognizerIntent.EXTRA_PROMPT,"سمّع الآن");startActivityForResult(i,7);}catch(Exception ex){Toast.makeText(this,"خدمة التعرف على الكلام غير متاحة على هذا الجهاز",1).show();}}));
  l.addView(btn("رجوع",this::home));setContentView(scroll(l));}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==7&&res==RESULT_OK&&data!=null){ArrayList<String> r=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(r!=null&&!r.isEmpty()){p.edit().putString("tasmee",r.get(0)).apply();tasmee();}}}
 String normCmp(String v){return norm(v).replaceAll("[^\\u0621-\\u064A\\s]"," ").replaceAll("\\s+"," ").trim();}
 String compareText(String ref,String rec){if(rec.trim().isEmpty())return "سمّع أولاً حتى يظهر النص المتعرف عليه، ثم قارن.";String[] e=normCmp(ref).split(" "),a=normCmp(rec).split(" ");StringBuilder out=new StringBuilder();int count=Math.min(e.length,a.length);for(int i=0;i<count;i++)if(!e[i].equals(a[i]))out.append("الموضع ").append(i+1).append(": المتوقع «").append(e[i]).append("» والمتعرف عليه «").append(a[i]).append("»\n");for(int i=count;i<e.length;i++)out.append("كلمة غير ظاهرة في التفريغ عند الموضع ").append(i+1).append(": «").append(e[i]).append("»\n");for(int i=count;i<a.length;i++)out.append("كلمة زائدة في التفريغ عند الموضع ").append(i+1).append(": «").append(a[i]).append("»\n");return out.length()==0?"لا توجد كلمات مختلفة في المقارنة النصية الأولية.":out.toString();}
 void settings(){LinearLayout l=col(42);l.addView(tv("الإعدادات والمصدر",26,GREEN,true));
  l.addView(tv("الرواية: حفص عن عاصم — الرسم العثماني\nالمصدر: صفحات مصحف المدينة المصورة 604 (KFGQPC V4، مجمع الملك فهد لطباعة المصحف الشريف عبر Quranic Universal Library - QUL، بصور SakinaDevGroup/mushaf-madani-cdn) ونص Quran Uthmani عبر AlQuran Cloud، 114 سورة و6236 آية، محفوظة داخل التطبيق وتعمل دون إنترنت.\nالخصوصية: لا تتبع ولا إعلانات ولا رفع بيانات؛ التقدم محلي على هاتفك. التسميع يعتمد على خدمة هاتفك.\nالإصدار 3.3\nصنع بواسطة محمد جمعة — صدقة جارية",17,0xFF333333,false));
  boolean rem=p.getBoolean("reminder",false);
  l.addView(btn(rem?"إيقاف التذكير اليومي":"تشغيل التذكير اليومي (9 صباحاً)",()->toggleReminder()));
  l.addView(btn("تصدير نسخة احتياطية",this::exportBackup));
  l.addView(btn("استعادة نسخة احتياطية",this::restoreBackup));
  l.addView(btn("التحقق من التحديثات",()->{checkUpdate();Toast.makeText(this,"جارٍ التحقق...",0).show();}));
  l.addView(btn("رجوع",this::home));setContentView(scroll(l));}
 void toggleReminder(){boolean on=!p.getBoolean("reminder",false);p.edit().putBoolean("reminder",on).apply();
  if(on&&Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},5);
  AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);Intent i=new Intent(this,ReminderReceiver.class);PendingIntent pi=PendingIntent.getBroadcast(this,1,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  if(on){Calendar c=Calendar.getInstance();c.set(Calendar.HOUR_OF_DAY,9);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);if(c.getTimeInMillis()<=System.currentTimeMillis())c.add(Calendar.DAY_OF_YEAR,1);am.setInexactRepeating(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),AlarmManager.INTERVAL_DAY,pi);Toast.makeText(this,"تم تشغيل التذكير اليومي 9 صباحاً",1).show();}
  else{am.cancel(pi);Toast.makeText(this,"تم إيقاف التذكير اليومي",1).show();}settings();}
 String esc(String v){return v.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n");}
 void exportBackup(){String json="{\"app\":\"rafiq-alquran\",\"schema\":1,\"done\":"+p.getInt("done",0)+",\"days\":"+p.getInt("days",30)+",\"lastSurah\":"+p.getInt("lastSurah",1)+",\"lastAyah\":"+p.getInt("lastAyah",1)+",\"bookmarks\":\""+esc(p.getString("bookmarks",""))+"\",\"sessions\":"+p.getInt("sessions",0)+",\"sessionLog\":\""+esc(p.getString("sessionLog",""))+"\"}";
  Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_SUBJECT,"نسخة احتياطية — رفيق القرآن");i.putExtra(Intent.EXTRA_TEXT,json);startActivity(Intent.createChooser(i,"تصدير النسخة الاحتياطية"));}
 void restoreBackup(){EditText e=new EditText(this);e.setHint("الصق نص النسخة الاحتياطية هنا");e.setMinLines(4);
  new AlertDialog.Builder(this).setTitle("استعادة نسخة احتياطية").setView(e).setPositiveButton("استعادة",(d,w)->{try{org.json.JSONObject o=new org.json.JSONObject(e.getText().toString().trim());
   if(!"rafiq-alquran".equals(o.getString("app"))||o.getInt("schema")!=1)throw new Exception();
   p.edit().putInt("done",Math.max(0,Math.min(604,o.optInt("done",0)))).putInt("days",o.optInt("days",30)).putInt("lastSurah",Math.max(1,Math.min(114,o.optInt("lastSurah",1)))).putInt("lastAyah",Math.max(1,o.optInt("lastAyah",1))).putString("bookmarks",o.optString("bookmarks","")).putInt("sessions",o.optInt("sessions",0)).putString("sessionLog",o.optString("sessionLog","")).apply();
   Toast.makeText(this,"تمت استعادة النسخة الاحتياطية",1).show();home();}catch(Exception ex){Toast.makeText(this,"النسخة غير صالحة، تأكد أنها من رفيق القرآن",1).show();}}).setNegativeButton("إلغاء",null).show();}
 void checkUpdate(){new Thread(()->{try{HttpURLConnection c=(HttpURLConnection)new URL("https://moalkabo.github.io/rafiq-alquran/version.json").openConnection();c.setConnectTimeout(6000);BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream()));String s="",l;while((l=r.readLine())!=null)s+=l;
  if(s.contains("\"3.3\""))return;
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("\"url\"\\s*:\\s*\"([^\"]+)\"").matcher(s);String url=m.find()?m.group(1):"";if(!url.startsWith("https://github.com/moalkabo/rafiq-alquran/releases/download/")||!url.endsWith(".apk"))return;
  runOnUiThread(()->new AlertDialog.Builder(this).setTitle("تحديث جديد").setMessage("يتوفر إصدار أحدث من رفيق القرآن. هيتحمّل ويتثبّت من جوه التطبيق مباشرة، من غير متصفح.").setPositiveButton("تحميل وتثبيت",(d,w)->downloadUpdate(url)).setNegativeButton("لاحقاً",null).show());
 }catch(Exception ignored){}}).start();}
 boolean awaitingInstall=false;
 protected void onResume(){super.onResume();if(awaitingInstall&&Build.VERSION.SDK_INT>=26&&getPackageManager().canRequestPackageInstalls()){awaitingInstall=false;File f=new File(getCacheDir(),"rafiq-update.apk");if(f.exists()&&f.length()>0)installUpdate(f);}}
 void downloadUpdate(String url){ProgressDialog pd=new ProgressDialog(this);pd.setTitle("تحميل التحديث داخل التطبيق");pd.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);pd.setMax(100);pd.setCancelable(false);pd.setMessage("جارٍ بدء التحميل...");pd.show();
  new Thread(()->{try{HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setInstanceFollowRedirects(true);c.setConnectTimeout(15000);c.setReadTimeout(30000);long total=c.getContentLengthLong();InputStream in=c.getInputStream();File f=new File(getCacheDir(),"rafiq-update.apk");FileOutputStream out=new FileOutputStream(f);byte[] buf=new byte[65536];long got=0,lastUi=0;int n;while((n=in.read(buf))>0){out.write(buf,0,n);got+=n;long now=System.currentTimeMillis();if(now-lastUi>200||got==total){lastUi=now;long g=got;runOnUiThread(()->{int pct=total>0?(int)(g*100/total):0;pd.setProgress(pct);pd.setMessage(total>0?(pct+"٪ — "+String.format("%.2f",g/1048576.0)+" من "+String.format("%.2f",total/1048576.0)+" ميجا"):(String.format("%.2f",g/1048576.0)+" ميجا"));});}}out.flush();out.close();in.close();if(total>0&&got!=total)throw new IOException("incomplete");java.io.RandomAccessFile raf=new java.io.RandomAccessFile(f,"r");int b1=raf.read(),b2=raf.read();raf.close();if(b1!=80||b2!=75||got<1000000)throw new IOException("not apk");runOnUiThread(()->{pd.dismiss();Toast.makeText(this,"اكتمل التحميل داخل التطبيق، جارٍ فتح المثبّت",1).show();installUpdate(f);});}catch(Exception e){runOnUiThread(()->{pd.dismiss();Toast.makeText(this,"تعذر تحميل التحديث، تحقق من الإنترنت وحاول تاني",1).show();});}}).start();}
 void installUpdate(File f){if(Build.VERSION.SDK_INT>=26&&!getPackageManager().canRequestPackageInstalls()){new AlertDialog.Builder(this).setTitle("إذن التثبيت من رفيق القرآن").setMessage("عشان التحديث يتثبّت من جوه التطبيق من غير متصفح، أندرويد محتاج تفعّل مرة واحدة: السماح بتثبيت التطبيقات من رفيق القرآن. بعد ما ترجع هيكمل التثبيت لوحده.").setPositiveButton("فتح الإعدادات",(d,w)->{awaitingInstall=true;try{startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())));}catch(Exception e){Toast.makeText(this,"افتح الإعدادات وفعّل السماح بالتثبيت من رفيق القرآن",1).show();}}).setNegativeButton("لاحقاً",null).show();return;}
  new Thread(()->{try{PackageInstaller pi=getPackageManager().getPackageInstaller();PackageInstaller.SessionParams params=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);params.setAppPackageName(getPackageName());int sid=pi.createSession(params);PackageInstaller.Session session=pi.openSession(sid);OutputStream out=session.openWrite("rafiq-update",0,f.length());InputStream in=new FileInputStream(f);byte[] buf=new byte[65536];int n;while((n=in.read(buf))>0)out.write(buf,0,n);session.fsync(out);out.close();in.close();Intent intent=new Intent(this,InstallReceiver.class);PendingIntent pending=PendingIntent.getBroadcast(this,sid,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_MUTABLE);session.commit(pending.getIntentSender());session.close();}catch(Exception e){runOnUiThread(()->Toast.makeText(this,"تعذر بدء التثبيت: "+e.getMessage(),1).show());}}).start();}

 int surahPage(int sn){for(String[] a:ayahs)if(Integer.parseInt(a[0])==sn)return Integer.parseInt(a[2]);return 1;}
 int pageOfAyah(int sn,int an){for(String[] a:ayahs)if(Integer.parseInt(a[0])==sn&&Integer.parseInt(a[1])==an)return Integer.parseInt(a[2]);return 1;}
 String pageSurah(int pg){String name="";for(String[] a:ayahs){if(Integer.parseInt(a[2])==pg){name=surahs.get(Integer.parseInt(a[0])-1)[1];break;}}return name;}
 java.util.Set<String> pageBookmarkSet(){java.util.Set<String> set=new java.util.HashSet<>();String raw=p.getString("pageBookmarks","");if(!raw.isEmpty())set.addAll(Arrays.asList(raw.split(",")));return set;}
 void mushaf(int pg){try{final int page=Math.max(1,Math.min(604,pg));p.edit().putInt("lastPage",page).apply();
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xFFF8F4E9);root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
  LinearLayout top=new LinearLayout(this);top.setOrientation(0);top.setPadding(18,14,18,8);
  TextView title=tv("صفحة "+page+" • سورة "+pageSurah(page),17,FOREST,true);title.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));top.addView(title);
  Button idx=new Button(this);idx.setText("الفهرس");idx.setOnClickListener(v->quran(""));top.addView(idx);
  Button bm=new Button(this);bm.setText(pageBookmarkSet().contains(""+page)?"★":"☆");bm.setOnClickListener(v->{java.util.Set<String> set=pageBookmarkSet();if(set.contains(""+page))set.remove(""+page);else set.add(""+page);p.edit().putString("pageBookmarks",String.join(",",set)).apply();mushaf(page);});top.addView(bm);
  root.addView(top);
  MushafView mv=new MushafView(this,page);mv.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));root.addView(mv);
  LinearLayout bottom=new LinearLayout(this);bottom.setOrientation(0);bottom.setPadding(18,6,18,16);
  Button prev=new Button(this);prev.setText("السابقة");prev.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));prev.setOnClickListener(v->{if(page>1)mushaf(page-1);});bottom.addView(prev);
  Button homeB=new Button(this);homeB.setText("الرئيسية");homeB.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));homeB.setOnClickListener(v->home());bottom.addView(homeB);
  Button next=new Button(this);next.setText("التالية");next.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));next.setOnClickListener(v->{if(page<604)mushaf(page+1);});bottom.addView(next);
  root.addView(bottom);setContentView(root);}catch(Throwable e){Toast.makeText(this,"تعذر فتح صفحة المصحف، حاول تاني",1).show();home();}}
 class MushafView extends View{
  int page; Bitmap cur,next,prev; float dx=0,startX,startY,lastX,lastY,scale=1,tx=0,ty=0,lastDist=0; long downTime,lastTap=0; boolean dragging=false,zooming=false;
  MushafView(Context c,int pg){super(c);page=pg;setBackgroundColor(0xFFF8F4E9);setLayerType(View.LAYER_TYPE_SOFTWARE,null);
   new Thread(()->{try{Bitmap b=load(pg);post(()->{cur=b;invalidate();
    new Thread(()->{try{Bitmap n=page<604?load(page+1):null;Bitmap v=page>1?load(page-1):null;post(()->{next=n;prev=v;});}catch(Throwable ignored){}}).start();
   });}catch(Throwable ignored){}}).start();}
  Bitmap load(int pg){try{synchronized(CACHE){Bitmap cached=CACHE.get(pg);if(cached!=null&&!cached.isRecycled())return cached;}
   for(int sample=2;sample<=8;sample*=2){try{BitmapFactory.Options o=new BitmapFactory.Options();o.inSampleSize=sample;o.inPreferredConfig=Bitmap.Config.RGB_565;o.inDither=true;InputStream in=getAssets().open("pages/p"+pg+".webp");Bitmap b=BitmapFactory.decodeStream(in,null,o);in.close();if(b!=null){synchronized(CACHE){CACHE.put(pg,b);}return b;}}catch(Throwable e){synchronized(CACHE){CACHE.clear();}System.gc();}}
  }catch(Throwable ignored){}return null;}
  void drawPage(Canvas cv,Bitmap b,float off){if(b==null)return;float w=getWidth(),h=getHeight();float sc=Math.min(w/b.getWidth(),h/b.getHeight())*scale;float dw=b.getWidth()*sc,dh=b.getHeight()*sc;float x=(w-dw)/2+off+tx,y=(h-dh)/2+ty;Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);cv.drawBitmap(b,null,new RectF(x,y,x+dw,y+dh),paint);}
  protected void onDraw(Canvas cv){super.onDraw(cv);try{if(cur==null){Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(FOREST);tp.setTextSize(42);tp.setTextAlign(Paint.Align.CENTER);cv.drawText("جارٍ فتح الصفحة...",getWidth()/2f,getHeight()/2f,tp);return;}if(dx>0&&next!=null)drawPage(cv,next,dx-getWidth());if(dx<0&&prev!=null)drawPage(cv,prev,dx+getWidth());drawPage(cv,cur,dx);}catch(Throwable ignored){}}
  public boolean onTouchEvent(MotionEvent e){
   if(e.getPointerCount()==2){zooming=true;float d=(float)Math.hypot(e.getX(0)-e.getX(1),e.getY(0)-e.getY(1));if(lastDist>0){scale=Math.max(1,Math.min(4,scale*d/lastDist));if(scale==1){tx=0;ty=0;}}lastDist=d;invalidate();return true;}
   switch(e.getActionMasked()){
    case MotionEvent.ACTION_DOWN:startX=lastX=e.getX();startY=lastY=e.getY();downTime=System.currentTimeMillis();dragging=true;zooming=false;lastDist=0;return true;
    case MotionEvent.ACTION_MOVE:if(zooming)return true;if(scale>1){tx+=e.getX()-lastX;ty+=e.getY()-lastY;lastX=e.getX();lastY=e.getY();}else{dx=e.getX()-startX;if((page==604&&dx>0)||(page==1&&dx<0))dx*=0.3f;}invalidate();return true;
    case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:
     long now=System.currentTimeMillis();
     if(scale==1&&Math.abs(e.getX()-startX)<24&&Math.abs(e.getY()-startY)<24&&now-downTime<300){if(now-lastTap<350){scale=2.2f;tx=0;ty=0;lastTap=0;}else lastTap=now;dx=0;invalidate();return true;}
     if(scale>1&&Math.abs(e.getX()-startX)<24&&now-downTime<300){if(now-lastTap<350){scale=1;tx=0;ty=0;lastTap=0;invalidate();}else lastTap=now;return true;}
     if(scale==1){float vel=dx/Math.max(1,now-downTime)*1000;float th=getWidth()/4f;
      if((dx>th||vel>900)&&page<604){mushaf(page+1);return true;}
      if((dx<-th||vel<-900)&&page>1){mushaf(page-1);return true;}
      dx=0;invalidate();}
     return true;}
   return true;}}
 public void onBackPressed(){home();}
}
