package com.vila.pizarra;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.MotionEvent;
import android.view.KeyEvent;
import android.view.InputDevice;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.webkit.WebViewAssetLoader;
import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final int IMPORT_FILE = 20, EXPORT_FILE = 21;
    private static final String ORIGIN = "appassets.androidplatform.net";
    private WebView web;
    private WebUpdates updates;
    private ValueCallback<Uri[]> fileCallback;
    private String pendingExport;
    private final StylusButtonState stylusButton=new StylusButtonState();
    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        immersive();
        updates = new WebUpdates(this);
        web = new WebView(this);
        setContentView(web);
        web.setBackgroundColor(0xff101d22);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(true);
        web.getSettings().setSupportZoom(false);
        web.addJavascriptInterface(new NativeBridge(), "AndroidApp");
        final WebViewAssetLoader.PathHandler handler=updates.activeRoot()==null?new WebViewAssetLoader.AssetsPathHandler(this):new WebViewAssetLoader.InternalStoragePathHandler(this,updates.activeRoot());
        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder().addPathHandler("/assets/", handler).build();
        updates.setListener(()->runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())web.evaluateJavascript("window.onPizarraUpdate&&window.onPizarraUpdate("+updates.info()+")",null);}));
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view,String url){
                if(updates.isTrial())view.postDelayed(()->{if(!isDestroyed()&&updates.isTrial()){updates.rollback();Toast.makeText(MainActivity.this,"Se ha recuperado la pizarra anterior",Toast.LENGTH_LONG).show();recreate();}},12000);
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri uri=request.getUrl();
                WebResourceResponse response=loader.shouldInterceptRequest(uri);
                if(response!=null){if(uri.getPath()!=null&&uri.getPath().endsWith(".mjs"))response.setMimeType("application/javascript");return response;}
                return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", null, new ByteArrayInputStream(new byte[0]));
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri=request.getUrl();
                if("https".equals(uri.getScheme())&&ORIGIN.equals(uri.getHost())&&uri.getPath()!=null&&uri.getPath().startsWith("/assets/"))return false;
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if(fileCallback!=null)fileCallback.onReceiveValue(null);
                fileCallback=callback;
                Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/json","text/csv","text/comma-separated-values","application/pdf","text/plain","application/octet-stream"});
                try { startActivityForResult(intent,IMPORT_FILE); } catch(Exception e) { fileCallback.onReceiveValue(null);fileCallback=null; }
                return true;
            }
        });
        if(saved!=null)pendingExport=saved.getString("pendingExport");
        web.loadUrl("https://appassets.androidplatform.net/assets/index.html");
        updates.check();
    }
    private void penCommand(String command){if(web!=null&&!isDestroyed())web.evaluateJavascript("window.pizarraStylus&&window.pizarraStylus('"+command+"')",null);}
    private void penButtonChanged(boolean pressed){boolean wasDown=stylusButton.isDown();boolean rising=stylusButton.update(pressed);if(rising)penCommand("down");else if(wasDown&&!pressed)penCommand("up");}
    private boolean processStylus(MotionEvent event){
        if(event.getPointerCount()==0)return false;int type=event.getToolType(0);
        if(type!=MotionEvent.TOOL_TYPE_STYLUS&&type!=MotionEvent.TOOL_TYPE_ERASER&&!event.isFromSource(InputDevice.SOURCE_STYLUS))return false;
        int action=event.getActionMasked();boolean pressed=(event.getButtonState()&(MotionEvent.BUTTON_STYLUS_PRIMARY|MotionEvent.BUTTON_STYLUS_SECONDARY|MotionEvent.BUTTON_SECONDARY))!=0;
        if(action==MotionEvent.ACTION_BUTTON_PRESS)pressed=true;
        if(action==MotionEvent.ACTION_BUTTON_RELEASE||action==MotionEvent.ACTION_CANCEL)pressed=false;
        penButtonChanged(pressed);
        return action==MotionEvent.ACTION_BUTTON_PRESS||action==MotionEvent.ACTION_BUTTON_RELEASE;
    }
    @Override public boolean dispatchGenericMotionEvent(MotionEvent event){if(processStylus(event))return true;return super.dispatchGenericMotionEvent(event);}
    @Override public boolean dispatchTouchEvent(MotionEvent event){processStylus(event);return super.dispatchTouchEvent(event);}
    @Override public boolean dispatchKeyEvent(KeyEvent event){
        int code=event.getKeyCode();
        if(code==KeyEvent.KEYCODE_PAGE_DOWN||code==KeyEvent.KEYCODE_PAGE_UP){if(event.getAction()==KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0)penCommand(code==KeyEvent.KEYCODE_PAGE_DOWN?"single":"double");return true;}
        if(code==KeyEvent.KEYCODE_STYLUS_BUTTON_PRIMARY||code==KeyEvent.KEYCODE_STYLUS_BUTTON_SECONDARY||(code==KeyEvent.KEYCODE_BACK&&event.isFromSource(InputDevice.SOURCE_STYLUS))){if(event.getAction()==KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0)penButtonChanged(true);else if(event.getAction()==KeyEvent.ACTION_UP)penButtonChanged(false);return true;}
        return super.dispatchKeyEvent(event);
    }
    private class NativeBridge {
        @JavascriptInterface public boolean hasStylusButtons(){return true;}
        @JavascriptInterface public String updateInfo(){return updates.info();}
        @JavascriptInterface public void checkUpdates(){updates.check();}
        @JavascriptInterface public void markReady(){updates.ready();}
        @JavascriptInterface public void applyUpdate(){runOnUiThread(()->recreate());}
        @JavascriptInterface public void downloadAndroidUpdate(){runOnUiThread(()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/vilakovich-stack/ESCRITURA-PIZARRA/releases/latest")));}catch(Exception ignored){}});}
        @JavascriptInterface public void exportTeams(String json) {
            if(json==null||json.length()>2000000)return;
            runOnUiThread(()->{
                pendingExport=json;
                Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/json");
                intent.putExtra(Intent.EXTRA_TITLE,"vila-equipos.json");
                try { startActivityForResult(intent,EXPORT_FILE); }catch(Exception e){Toast.makeText(MainActivity.this,"No se pudo abrir el selector de archivos",Toast.LENGTH_LONG).show();}
            });
        }
    }
    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out);out.putString("pendingExport",pendingExport); }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==IMPORT_FILE&&fileCallback!=null){fileCallback.onReceiveValue(resultCode==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);fileCallback=null;}
        if(requestCode==EXPORT_FILE){
            if(resultCode==RESULT_OK&&data!=null&&data.getData()!=null&&pendingExport!=null){
                try(OutputStream stream=getContentResolver().openOutputStream(data.getData())){if(stream==null)throw new Exception();stream.write(pendingExport.getBytes(StandardCharsets.UTF_8));Toast.makeText(this,"Equipos exportados",Toast.LENGTH_SHORT).show();}
                catch(Exception e){Toast.makeText(this,"No se pudieron guardar los equipos",Toast.LENGTH_LONG).show();}
            }
            pendingExport=null;
        }
        immersive();
    }
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)immersive();else{stylusButton.update(false);penCommand("cancel");}}
    @Override public void onBackPressed(){web.evaluateJavascript("(function(){var d=document.querySelector('dialog[open]');if(d){d.close();return true}if(document.querySelector('#app.focus')){document.querySelector('#app').classList.remove('focus');return true}return false})()",handled->{if(!"true".equals(handled))new android.app.AlertDialog.Builder(this).setMessage("¿Cerrar la pizarra? Tus equipos quedan guardados.").setPositiveButton("Cerrar",(dialog,which)->finish()).setNegativeButton("Seguir",null).show();});}
    @Override protected void onDestroy(){if(updates!=null)updates.close();if(web!=null){web.removeJavascriptInterface("AndroidApp");web.destroy();}super.onDestroy();}
}
