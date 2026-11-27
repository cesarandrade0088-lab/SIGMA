package br.com.rumoibge.treino;
import android.app.*; import android.os.*; import android.content.*; import android.net.Uri; import android.webkit.*; import java.io.*; import java.nio.charset.StandardCharsets;
public class MainActivity extends Activity {
 WebView web; ValueCallback<Uri[]> picker; String pending;
 @Override public void onCreate(Bundle b){super.onCreate(b); web=new WebView(this); setContentView(web); WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); 
 web.addJavascriptInterface(new Bridge(),"AndroidBackup");
 web.setWebViewClient(new WebViewClient(){ @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r){ if(r.getUrl().toString().equals("https://appassets.androidplatform.net/index.html")){try{return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));}catch(IOException e){}} return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0])); }
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
 @Override public void onPageFinished(WebView v,String url){v.evaluateJavascript("window.backup=function(){AndroidBackup.save(JSON.stringify({version:24,data:data}));};",null);}
 });
 web.setWebChromeClient(new WebChromeClient(){ @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams params){if(picker!=null)picker.onReceiveValue(null);picker=cb; Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);try{startActivityForResult(i,11);return true;}catch(Exception e){picker=null;cb.onReceiveValue(null);return false;}} });
 web.loadUrl("https://appassets.androidplatform.net/index.html"); }
 class Bridge { @JavascriptInterface public void save(String json){runOnUiThread(()->{pending=json;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,"rumo-ibge-backup.json");startActivityForResult(i,12);});} }
 @Override protected void onActivityResult(int req,int result,Intent intent){super.onActivityResult(req,result,intent);Uri u=result==RESULT_OK&&intent!=null?intent.getData():null;if(req==11&&picker!=null){picker.onReceiveValue(u==null?null:new Uri[]{u});picker=null;}if(req==12&&u!=null&&pending!=null){try(OutputStream o=getContentResolver().openOutputStream(u)){o.write(pending.getBytes(StandardCharsets.UTF_8));android.widget.Toast.makeText(this,"Backup salvo",0).show();}catch(Exception e){android.widget.Toast.makeText(this,"Falha ao salvar backup",1).show();}pending=null;}}
 @Override public void onBackPressed(){web.evaluateJavascript("tab(0)",null);}
}
