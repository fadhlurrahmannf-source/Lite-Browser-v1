package id.lite.browser;
import android.app.*;import android.content.*;import android.graphics.*;import android.net.*;import android.os.*;import android.view.*;import android.view.inputmethod.*;import android.webkit.*;import android.widget.*;
import java.io.*;import java.util.*;
public class Main extends Activity{
 static class Tab{WebView w;Bitmap thumb;int blocked;}
 final ArrayList<Tab> tabs=new ArrayList<>();Tab cur;
 FrameLayout box;EditText u;ProgressBar pb;TextView sh,tc;SharedPreferences sp;Dialog sw;
 static long[] ADS=new long[0];static volatile boolean ready=false;static final String HOME="https://duckduckgo.com/";
 static long h64(String s){long h=0xcbf29ce484222325L;for(int i=0;i<s.length();i++){h^=s.charAt(i);h*=0x100000001b3L;}return h;}
 void loadAds(){try{BufferedReader r=new BufferedReader(new InputStreamReader(getAssets().open("hosts.txt")),1<<16);long[] a=new long[1<<20];int n=0;String l;while((l=r.readLine())!=null){l=l.trim();if(l.isEmpty()||l.charAt(0)=='#')continue;if(n==a.length)a=Arrays.copyOf(a,n*2);a[n++]=h64(l);}r.close();a=Arrays.copyOf(a,n);Arrays.sort(a);ADS=a;}catch(Exception e){}ready=true;}
 static final String[] PATH={"/ads/","/ad/","/adserver","/adview","/adframe","/adsense","/pagead","/doubleclick","/prebid","/banner/ad","/advert","/sponsor","/popunder","/popads","/pop.js","/ads.js","/adsbygoogle","/googleads","/ad_","/ad-","/adx/","/vast/","/vpaid","/ima3","/analytics.js","/gtag/js","/gtm.js","/pixel","/track/","/tracking","/beacon","/collect?","/clicktrack","/affiliate"};
 static final String[] HOSTW={"ad.","ads.","adserver","adservice","adsystem","advert","doubleclick","googlesyndication","googleadservices","popads","popcash","propeller","adsterra","exoclick","juicyads","trafficjunky","taboola","outbrain","mgid","revcontent","criteo","pubmatic","rubicon","openx","adnxs","smartadserver","yieldmo","adform","teads","onclick","clickadu","hilltopads","monetag","a-ads","coinzilla","bidvertiser","adcash","admaven","richpush","pushground","tracker","telemetry","metrics.","analytics."};
 static boolean pathAd(String url){String u=url.toLowerCase();for(String p:PATH)if(u.contains(p))return true;return false;}
 static boolean isAd(String h){if(h==null)return false;h=h.toLowerCase();for(String k:HOSTW)if(h.startsWith(k)||h.contains("."+k)||(k.indexOf('.')<0&&h.contains(k)))return true;long[] a=ADS;while(true){if(Arrays.binarySearch(a,h64(h))>=0)return true;int i=h.indexOf('.');if(i<0)return false;h=h.substring(i+1);}}
 static final String HIDE="(function(){if(window.__lb)return;window.__lb=1;var c='[id^=\\'ad-\\'],[id^=\\'ad_\\'],[id*=\\'-ad-\\'],[class^=\\'ad-\\'],[class*=\\' ad-\\'],[class^=\\'ads\\'],[class*=\\' ads\\'],[class*=\\'advert\\'],[id*=\\'advert\\'],[class*=\\'sponsor\\'],[id*=\\'sponsor\\'],[class*=\\'banner-ad\\'],[class*=\\'adsbygoogle\\'],ins.adsbygoogle,[id^=\\'google_ads\\'],[id^=\\'div-gpt-ad\\'],[data-ad],[data-ad-slot],[data-ad-client],[aria-label=\\'Advertisement\\'],[class*=\\'taboola\\'],[id*=\\'taboola\\'],[class*=\\'outbrain\\'],[class*=\\'popup-ad\\'],[class*=\\'sticky-ad\\'],[class*=\\'ad-container\\'],[class*=\\'ad-wrapper\\'],[class*=\\'ad-slot\\'],[class*=\\'ad-banner\\'],iframe[src*=\\'ads\\'],iframe[src*=\\'doubleclick\\'],a[href*=\\'doubleclick\\'],a[href*=\\'/aclk?\\'],amp-ad,amp-embed';var s=document.createElement('style');s.textContent=c+'{display:none!important;height:0!important;min-height:0!important;visibility:hidden!important}';(document.head||document.documentElement).appendChild(s);window.open=function(){return null};})();";
 static void hide(WebView v){try{v.evaluateJavascript(HIDE,null);}catch(Exception e){}}
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.main);sp=getSharedPreferences("p",0);if(ADS.isEmpty())new Thread(this::loadAds).start();
  box=findViewById(R.id.web);u=findViewById(R.id.url);pb=findViewById(R.id.prog);sh=findViewById(R.id.shield);tc=findViewById(R.id.tabs);
  u.setOnEditorActionListener((v,a,e)->{go(u.getText().toString());((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(u.getWindowToken(),0);cur.w.requestFocus();return true;});
  u.setOnFocusChangeListener((v,f)->{if(f)u.selectAll();});
  findViewById(R.id.menu).setOnClickListener(this::menu);tc.setOnClickListener(v->switcher());
  sh.setOnClickListener(v->Toast.makeText(this,cur.blocked+" iklan/pelacak diblokir",Toast.LENGTH_SHORT).show());
  Intent i=getIntent();newTab(i!=null&&i.getData()!=null?i.getDataString():HOME);}
 WebView make(Tab t){WebView w=new WebView(this);WebSettings s=w.getSettings();
  s.setJavaScriptEnabled(sp.getBoolean("js",true));s.setDomStorageEnabled(true);s.setLoadWithOverviewMode(true);s.setUseWideViewPort(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);
  s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setGeolocationEnabled(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setSafeBrowsingEnabled(true);s.setSaveFormData(false);s.setMediaPlaybackRequiresUserGesture(true);
  s.setLoadsImagesAutomatically(!sp.getBoolean("lite",false));s.setSupportMultipleWindows(true);
  CookieManager.getInstance().setAcceptThirdPartyCookies(w,false);
  w.setWebViewClient(new WebViewClient(){
   public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){if(isAd(r.getUrl().getHost())||(!r.isForMainFrame()&&pathAd(r.getUrl().toString()))){t.blocked++;if(t==cur)runOnUiThread(()->sh.setText(""+t.blocked));return new WebResourceResponse("text/plain","utf-8",new ByteArrayInputStream(new byte[0]));}return null;}
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(isAd(r.getUrl().getHost())){t.blocked++;return true;}String sc=r.getUrl().getScheme();if("http".equals(sc)||"https".equals(sc))return false;try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception e){}return true;}
   public void onPageCommitVisible(WebView v,String url){hide(v);}
   public void onPageFinished(WebView v,String url){hide(v);}
   public void onPageStarted(WebView v,String url,Bitmap f){t.blocked=0;if(t==cur){sh.setText("0");if(!u.hasFocus())u.setText(url);}}
   public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())v.loadDataWithBaseURL(null,"<html><body style='font-family:sans-serif;padding:40px;text-align:center'><h2>Gagal memuat</h2><p>"+e.getDescription()+"</p><p>Cek koneksi lalu ⋮ → Muat ulang</p></body></html>","text/html","utf-8",r.getUrl().toString());}
   public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){String url=v.getUrl();int i=tabs.indexOf(t);box.removeView(v);v.destroy();t.w=make(t);if(t==cur)box.addView(t.w);t.w.loadUrl(url!=null?url:HOME);return true;}
  });
  w.setWebChromeClient(new WebChromeClient(){
   public void onProgressChanged(WebView v,int p){if(t==cur){pb.setProgress(p);pb.setVisibility(p<100?View.VISIBLE:View.GONE);}}
   public boolean onCreateWindow(WebView v,boolean dlg,boolean gest,Message m){if(!gest){t.blocked++;return false;}Tab n=newTab(null);((WebView.WebViewTransport)m.obj).setWebView(n.w);m.sendToTarget();return true;}
   public void onCloseWindow(WebView v){closeTab(tabs.indexOf(t));}});
  w.setDownloadListener((url,ua,cd,mt,len)->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){}});
  return w;}
 Tab newTab(String url){Tab t=new Tab();t.w=make(t);tabs.add(t);show(t);if(url!=null)t.w.loadUrl(url);return t;}
 void snap(){if(cur==null||cur.w.getWidth()==0)return;try{int W=cur.w.getWidth(),H=cur.w.getHeight();Bitmap bm=Bitmap.createBitmap(W/3,H/3,Bitmap.Config.RGB_565);Canvas c=new Canvas(bm);c.scale(1/3f,1/3f);cur.w.draw(c);cur.thumb=bm;}catch(Throwable e){}}
 void show(Tab t){if(cur!=null){snap();cur.w.onPause();}box.removeAllViews();cur=t;box.addView(t.w);t.w.onResume();u.setText(t.w.getUrl()==null?"":t.w.getUrl());sh.setText(""+t.blocked);tc.setText(tabs.size()>99?":D":""+tabs.size());}
 void closeTab(int i){if(i<0)return;Tab t=tabs.remove(i);box.removeView(t.w);t.w.destroy();if(tabs.isEmpty()){cur=null;newTab(HOME);return;}if(t==cur){cur=null;show(tabs.get(Math.min(i,tabs.size()-1)));}tc.setText(""+tabs.size());}
 void switcher(){snap();sw=new Dialog(this,android.R.style.Theme_Material_Light_NoActionBar);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(0xFFF1F3F4);
  LinearLayout bar=new LinearLayout(this);bar.setPadding(dp(16),dp(12),dp(16),dp(12));bar.setGravity(Gravity.CENTER_VERTICAL);
  TextView ti=new TextView(this);ti.setText(tabs.size()+" tab");ti.setTextSize(18);ti.setTypeface(null,Typeface.BOLD);ti.setTextColor(0xFF111111);bar.addView(ti,new LinearLayout.LayoutParams(0,-2,1));
  TextView all=new TextView(this);all.setText("Tutup semua");all.setTextColor(0xFF1A73E8);all.setPadding(dp(12),dp(8),dp(12),dp(8));all.setOnClickListener(v->{while(!tabs.isEmpty()){Tab t=tabs.remove(0);t.w.destroy();}cur=null;box.removeAllViews();sw.dismiss();newTab(HOME);});bar.addView(all);
  TextView add=new TextView(this);add.setText("+");add.setTextSize(26);add.setTextColor(0xFF111111);add.setPadding(dp(12),0,dp(4),0);add.setOnClickListener(v->{sw.dismiss();newTab(HOME);});bar.addView(add);root.addView(bar);
  GridLayout g=new GridLayout(this);g.setColumnCount(2);g.setPadding(dp(8),0,dp(8),dp(8));int cw=(getResources().getDisplayMetrics().widthPixels-dp(16))/2;
  for(int i=0;i<tabs.size();i++){final int idx=i;Tab t=tabs.get(i);LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setBackgroundResource(t==cur?R.drawable.cardsel:R.drawable.card);c.setPadding(dp(4),dp(4),dp(4),dp(4));c.setClipToOutline(true);
   LinearLayout h=new LinearLayout(this);h.setGravity(Gravity.CENTER_VERTICAL);TextView tt=new TextView(this);String title=t.w.getTitle();tt.setText(title==null||title.isEmpty()?"Tab baru":title);tt.setSingleLine(true);tt.setEllipsize(android.text.TextUtils.TruncateAt.END);tt.setTextSize(12);tt.setTextColor(0xFF111111);tt.setPadding(dp(6),0,0,0);h.addView(tt,new LinearLayout.LayoutParams(0,-2,1));
   TextView x=new TextView(this);x.setText("✕");x.setPadding(dp(8),dp(4),dp(6),dp(4));x.setOnClickListener(v->{closeTab(idx);sw.dismiss();if(tabs.size()>0)switcher();});h.addView(x);c.addView(h);
   ImageView iv=new ImageView(this);iv.setScaleType(ImageView.ScaleType.CENTER_CROP);iv.setBackgroundColor(0xFFFFFFFF);if(t.thumb!=null)iv.setImageBitmap(t.thumb);c.addView(iv,new LinearLayout.LayoutParams(-1,(int)(cw*1.25)));
   c.setOnClickListener(v->{sw.dismiss();show(t);});
   GridLayout.LayoutParams lp=new GridLayout.LayoutParams();lp.width=cw-dp(12);lp.setMargins(dp(6),dp(6),dp(6),dp(6));g.addView(c,lp);}
  ScrollView scv=new ScrollView(this);scv.addView(g);root.addView(scv,new LinearLayout.LayoutParams(-1,0,1));sw.setContentView(root);sw.show();}
 void go(String q){q=q.trim();if(q.isEmpty())return;String url;if(q.contains(" ")||!q.contains("."))url=HOME+"?q="+Uri.encode(q);else if(q.startsWith("http://"))url="https://"+q.substring(7);else if(!q.startsWith("https://"))url="https://"+q;else url=q;cur.w.loadUrl(url);}
 void menu(View v){PopupMenu m=new PopupMenu(this,v);Menu x=m.getMenu();x.add(0,8,0,"Tab baru");x.add(0,1,0,"Maju");x.add(0,2,0,"Muat ulang");x.add(0,3,0,"Beranda");
  x.add(0,4,0,(sp.getBoolean("lite",false)?"✓ ":"")+"Mode hemat data (tanpa gambar)");x.add(0,5,0,(sp.getBoolean("js",true)?"✓ ":"")+"JavaScript");x.add(0,6,0,"Hapus semua data");x.add(0,7,0,"Bagikan");
  m.setOnMenuItemClickListener(it->{WebView w=cur.w;switch(it.getItemId()){case 8:newTab(HOME);break;case 1:if(w.canGoForward())w.goForward();break;case 2:w.reload();break;case 3:w.loadUrl(HOME);break;
   case 4:{boolean l=!sp.getBoolean("lite",false);sp.edit().putBoolean("lite",l).apply();for(Tab t:tabs)t.w.getSettings().setLoadsImagesAutomatically(!l);w.reload();break;}
   case 5:{boolean j=!sp.getBoolean("js",true);sp.edit().putBoolean("js",j).apply();for(Tab t:tabs)t.w.getSettings().setJavaScriptEnabled(j);w.reload();break;}
   case 6:w.clearCache(true);for(Tab t:tabs)t.w.clearHistory();CookieManager.getInstance().removeAllCookies(null);WebStorage.getInstance().deleteAllData();Toast.makeText(this,"Data dihapus",Toast.LENGTH_SHORT).show();break;
   case 7:startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,w.getUrl()),"Bagikan"));break;}return true;});m.show();}
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);if(i.getData()!=null)newTab(i.getDataString());}
 @Override public void onBackPressed(){if(cur.w.canGoBack())cur.w.goBack();else if(tabs.size()>1)closeTab(tabs.indexOf(cur));else super.onBackPressed();}
 @Override protected void onPause(){super.onPause();if(cur!=null)cur.w.onPause();}
 @Override protected void onResume(){super.onResume();if(cur!=null)cur.w.onResume();}
}
