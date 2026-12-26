package com.mohamedgomaa.rafiq;
import android.app.*;import android.content.*;import android.graphics.*;import android.net.Uri;import android.os.*;import android.speech.RecognizerIntent;import android.text.*;import android.view.*;import android.widget.*;
import java.io.*;import java.net.*;import java.util.*;
public class MainActivity extends Activity{
 SharedPreferences p; List<String[]> surahs=new ArrayList<>(),ayahs=new ArrayList<>();
 int GREEN=0xFF145B49,CREAM=0xFFF7F3E8,GOLD=0xFFC9A227;
 protected void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("rafiq",0);load();home();checkUpdate();}
 void load(){try{BufferedReader r=new BufferedReader(new InputStreamReader(getAssets().open("surahs.txt"),"UTF-8"));String l;while((l=r.readLine())!=null)surahs.add(l.split("\\|"));r=new BufferedReader(new InputStreamReader(getAssets().open("quran.txt"),"UTF-8"));while((l=r.readLine())!=null)ayahs.add(l.split("\\|",4));}catch(Exception e){}}
 ScrollView scroll(View v){ScrollView s=new ScrollView(this);s.setBackgroundColor(CREAM);s.addView(v);return s;}
 LinearLayout col(int pad){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(pad,pad,pad,pad);l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);return l;}
 TextView tv(String t,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setLineSpacing(0,1.5f);if(bold)v.setTypeface(Typeface.DEFAULT_BOLD);return v;}
 Button btn(String t,Runnable r){Button b=new Button(this);b.setText(t);b.setTextSize(17);b.setTextColor(Color.WHITE);b.setBackgroundColor(GREEN);b.setPadding(20,24,20,24);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,10,0,10);b.setLayoutParams(lp);b.setOnClickListener(v->r.run());return b;}
 void home(){LinearLayout l=col(48);l.addView(tv("رفيق القرآن",30,GREEN,true));l.addView(tv("رحلتك اليومية مع كتاب الله\n﴿ وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا ﴾",18,0xFF444444,false));
  int done=Math.max(0,Math.min(604,p.getInt("done",0)));l.addView(tv("إنجاز الختمة: "+done+" من 604 صفحة ("+(done*100/604)+"٪)",16,GREEN,true));
  l.addView(btn("المصحف الشريف — 114 سورة",()->quran("")));
  l.addView(btn("الختمة والورد اليومي",this::khatma));
  l.addView(btn("الحفظ والمراجعة",this::memorize));
  l.addView(btn("التسميع الصوتي",this::tasmee));
  l.addView(btn("الإعدادات والمصدر",this::settings));
  l.addView(tv("\nصنع بواسطة محمد جمعة — صدقة جارية\nالنص العثماني الكامل 6236 آية دون إنترنت",14,0xFF666666,false));
  setContentView(scroll(l));}
 String norm(String v){return v.trim().replaceAll("[\\u064B-\\u065F\\u0670]","").replace('\u0623','\u0627').replace('\u0625','\u0627').replace('\u0622','\u0627').replace('\u0671','\u0627').replace('\u0649','\u064A').replace('\u0629','\u0647').replaceAll("\\s+"," ");}
 void quran(String q){LinearLayout l=col(36);l.addView(tv("المصحف الشريف",26,GREEN,true));
  EditText e=new EditText(this);e.setHint("ابحث عن سورة...");e.setText(q);l.addView(e);
  l.addView(btn("بحث",()->quran(e.getText().toString().trim())));
  String nq=norm(q);boolean found=false;for(String[] s:surahs){if(!nq.isEmpty()&&!norm(s[1]).contains(nq)&&!s[0].equals(nq))continue;found=true;
   l.addView(btn(s[0]+". سورة "+s[1]+" — "+s[3]+" • "+s[2]+" آية",()->reader(Integer.parseInt(s[0]),s[1])));}
  if(!found)l.addView(tv("لا توجد سورة مطابقة لبحثك",18,0xFF884444,true));l.addView(btn("رجوع",this::home));setContentView(scroll(l));}
 void reader(int num,String name){LinearLayout l=col(42);l.addView(tv("سورة "+name,28,GREEN,true));
  StringBuilder sb=new StringBuilder();
  for(String[] a:ayahs)if(Integer.parseInt(a[0])==num)sb.append(a[3]).append(" ﴿").append(a[1]).append("﴾ ");
  TextView t=tv(sb.toString(),24,0xFF222222,false);t.setLineSpacing(0,1.9f);l.addView(t);
  l.addView(btn("حفظ موضع القراءة",()->{p.edit().putInt("last",num).apply();Toast.makeText(this,"تم حفظ موضعك في سورة "+name,1).show();}));
  l.addView(btn("رجوع للفهرس",()->quran("")));setContentView(scroll(l));}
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
  l.addView(btn("تسجيل جلسة مراجعة",()->{try{int n=Integer.parseInt(sn.getText().toString().trim()),a=Integer.parseInt(from.getText().toString().trim()),b=Integer.parseInt(to.getText().toString().trim());if(n<1||n>114)throw new Exception();String[] surah=surahs.get(n-1);int verses=Integer.parseInt(surah[2]);if(a<1||b<a||b>verses){Toast.makeText(this,"أدخل نطاق آيات صحيحاً من 1 إلى "+verses,1).show();return;}p.edit().putInt("sessions",p.getInt("sessions",0)+1).apply();Toast.makeText(this,"تم تسجيل مراجعة سورة "+surah[1]+" من الآية "+a+" إلى "+b,1).show();memorize();}catch(Exception ex){Toast.makeText(this,"أدخل رقم سورة صحيحاً من 1 إلى 114 ونطاق آيات صحيحاً",1).show();}}));
  l.addView(btn("فتح المصحف",()->quran("")));
  l.addView(btn("رجوع",this::home));setContentView(scroll(l));}
 void tasmee(){LinearLayout l=col(42);l.addView(tv("التسميع الصوتي",26,GREEN,true));
  l.addView(tv("اضغط وسمّع، وسيظهر النص الذي تعرّف عليه هاتفك لمراجعته بنفسك. لا يحكم التطبيق على التجويد.",17,0xFF444444,false));
  TextView out=tv(p.getString("tasmee",""),20,0xFF222222,false);out.setId(99);l.addView(out);
  l.addView(btn("ابدأ التسميع",()->{try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ar-EG");i.putExtra(RecognizerIntent.EXTRA_PROMPT,"سمّع الآن");startActivityForResult(i,7);}catch(Exception ex){Toast.makeText(this,"خدمة التعرف على الكلام غير متاحة على هذا الجهاز",1).show();}}));
  l.addView(btn("رجوع",this::home));setContentView(scroll(l));}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==7&&res==RESULT_OK&&data!=null){ArrayList<String> r=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(r!=null&&!r.isEmpty()){p.edit().putString("tasmee",r.get(0)).apply();tasmee();}}}
 void settings(){LinearLayout l=col(42);l.addView(tv("الإعدادات والمصدر",26,GREEN,true));
  l.addView(tv("الرواية: حفص عن عاصم — الرسم العثماني\nالمصدر: نص Quran Uthmani عبر AlQuran Cloud، 114 سورة و6236 آية، محفوظ داخل التطبيق ويعمل دون إنترنت.\nالخصوصية: لا تتبع ولا إعلانات ولا رفع بيانات؛ التقدم محلي على هاتفك. التسميع يعتمد على خدمة هاتفك.\nالإصدار 1.1\nصنع بواسطة محمد جمعة — صدقة جارية",17,0xFF333333,false));
  l.addView(btn("التحقق من التحديثات",()->{checkUpdate();Toast.makeText(this,"جارٍ التحقق...",0).show();}));
  l.addView(btn("رجوع",this::home));setContentView(scroll(l));}
 void checkUpdate(){new Thread(()->{try{HttpURLConnection c=(HttpURLConnection)new URL("https://moalkabo.github.io/rafiq-alquran/version.json").openConnection();c.setConnectTimeout(6000);BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream()));String s="",l;while((l=r.readLine())!=null)s+=l;
  if(s.contains("\"version\":\"1.1\""))return;
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("\"url\"\\s*:\\s*\"([^\"]+)\"").matcher(s);String url=m.find()?m.group(1):"https://github.com/moalkabo/rafiq-alquran/releases/latest";
  runOnUiThread(()->new AlertDialog.Builder(this).setTitle("تحديث جديد").setMessage("يتوفر إصدار أحدث من رفيق القرآن.").setPositiveButton("تحميل وتثبيت",(d,w)->downloadUpdate(url)).setNegativeButton("لاحقاً",null).show());
 }catch(Exception ignored){}}).start();}
 void downloadUpdate(String url){ProgressDialog pd=new ProgressDialog(this);pd.setTitle("تحميل التحديث");pd.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);pd.setMax(100);pd.setCancelable(false);pd.show();
  new Thread(()->{try{HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setInstanceFollowRedirects(true);int total=c.getContentLength();InputStream in=c.getInputStream();File f=new File(getCacheDir(),"rafiq-update.apk");FileOutputStream out=new FileOutputStream(f);byte[] buf=new byte[8192];long got=0;int n;while((n=in.read(buf))>0){out.write(buf,0,n);got+=n;long g=got;runOnUiThread(()->{int pct=total>0?(int)(g*100/total):0;pd.setProgress(pct);pd.setMessage(pct+"٪ — "+String.format("%.2f",g/1048576.0)+" من "+String.format("%.2f",total/1048576.0)+" ميجا");});}out.close();in.close();runOnUiThread(()->{pd.dismiss();Toast.makeText(this,"اكتمل التحميل، افتح الملف من التنزيلات للتثبيت",1).show();startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));});}catch(Exception e){runOnUiThread(()->{pd.dismiss();Toast.makeText(this,"تعذر تحميل التحديث، تحقق من الإنترنت",1).show();});}}).start();}
 public void onBackPressed(){home();}
}
