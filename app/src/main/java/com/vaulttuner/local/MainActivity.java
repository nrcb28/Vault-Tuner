package com.vaulttuner.local;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.widget.Toast;
import android.util.Base64;
import android.graphics.Color;
import java.io.*;
import java.util.ArrayDeque;
import java.util.Collections;

public final class MainActivity extends Activity {
    private static final String PAGE = "https://vault-tuner.invalid/index.html";
    private static final int OPEN = 10, SAVE = 11;
    private WebView web;
    private ValueCallback<Uri[]> chooser;
    private final ArrayDeque<Export> queue = new ArrayDeque<>();
    private Export pending;
    private static final class Export { final String name; final byte[] bytes; Export(String n, byte[] b){name=n;bytes=b;} }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(16,29,24));
        web.setFitsSystemWindows(true);
        setContentView(web);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.addJavascriptInterface(new LocalBridge(), "VaultNative");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest r){ return !PAGE.equals(r.getUrl().toString()); }
            @Override public WebResourceResponse shouldInterceptRequest(WebView w, WebResourceRequest r){
                if(PAGE.equals(r.getUrl().toString())) {
                    try { return new WebResourceResponse("text/html","UTF-8",200,"OK",Collections.singletonMap("Cache-Control","no-store"),getAssets().open("index.html")); }
                    catch(IOException e){return denied();}
                }
                return denied();
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> cb,FileChooserParams p){
                if(chooser!=null)chooser.onReceiveValue(null);
                chooser=cb;
                Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE);
                try{startActivityForResult(i,OPEN);}catch(Exception e){chooser.onReceiveValue(null);chooser=null;}
                return true;
            }
        });
        web.loadUrl(PAGE);
    }
    private WebResourceResponse denied(){return new WebResourceResponse("text/plain","UTF-8",403,"Blocked",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
    private final class LocalBridge {
        @JavascriptInterface public void save(String name,String encoded){
            if(name==null||encoded==null||encoded.length()>64*1024*1024||!name.matches("[^/\\\\]{1,200}"))return;
            try{byte[] bytes=Base64.decode(encoded,Base64.DEFAULT);runOnUiThread(()->{if(queue.size()<4){queue.add(new Export(name,bytes));nextSave();}});}catch(IllegalArgumentException ignored){}
        }
    }
    private void nextSave(){
        if(pending!=null||queue.isEmpty()||isFinishing())return;
        pending=queue.remove();
        Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/octet-stream").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,pending.name);
        try{startActivityForResult(i,SAVE);}catch(Exception e){pending=null;Toast.makeText(this,"No se pudo abrir el selector",Toast.LENGTH_LONG).show();nextSave();}
    }
    @Override protected void onActivityResult(int request,int result,Intent intent){
        super.onActivityResult(request,result,intent);
        if(request==OPEN&&chooser!=null){chooser.onReceiveValue(result==RESULT_OK&&intent!=null&&intent.getData()!=null?new Uri[]{intent.getData()}:null);chooser=null;}
        if(request==SAVE&&pending!=null){
            if(result==RESULT_OK&&intent!=null&&intent.getData()!=null){
                try(OutputStream out=getContentResolver().openOutputStream(intent.getData(),"wt")){
                    if(out==null)throw new IOException("Sin acceso");out.write(pending.bytes);Toast.makeText(this,"Archivo guardado",Toast.LENGTH_SHORT).show();
                }catch(Exception e){Toast.makeText(this,"No se pudo guardar el archivo",Toast.LENGTH_LONG).show();}
            }
            pending=null;nextSave();
        }
    }
    @Override protected void onDestroy(){ if(chooser!=null)chooser.onReceiveValue(null);web.removeJavascriptInterface("VaultNative");web.destroy();super.onDestroy(); }
}
