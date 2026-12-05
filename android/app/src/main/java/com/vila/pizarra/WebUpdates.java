package com.vila.pizarra;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Stages HTTPS updates; never replaces files used by a running board. */
public final class WebUpdates {
    public interface Listener { void changed(); }
    private static final String BASE="https://github.com/vilakovich-stack/ESCRITURA-PIZARRA/releases/download/android-latest/";
    private final Context context;private final SharedPreferences prefs;private final File root;private final int bundled;
    private final ExecutorService executor=Executors.newSingleThreadExecutor();private Listener listener;
    private volatile String status="idle",message="Lista para buscar mejoras al abrir la app.";private volatile boolean checking=false;private int activeVersion;private File activeRoot;
    public WebUpdates(Context context) {
        this.context=context.getApplicationContext();prefs=context.getSharedPreferences("web-updates",Context.MODE_PRIVATE);root=new File(context.getFilesDir(),"web-updates");root.mkdirs();
        int version=1;try(InputStream in=context.getAssets().open("web-version.json")){ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] b=new byte[1024];int n;while((n=in.read(b))!=-1)bytes.write(b,0,n);version=new JSONObject(bytes.toString("UTF-8")).getInt("version");}catch(Exception ignored){}bundled=version;selectAtStartup();
    }
    public void setListener(Listener l){listener=l;}
    private File directory(int version){return new File(root,"v"+version);}
    private void selectAtStartup(){
        UpdateStartup.Choice choice=UpdateStartup.choose(bundled,prefs.getInt("active",0),prefs.getInt("pending",0),prefs.getInt("previous",0),prefs.getInt("blocked",0),prefs.getBoolean("trial",false),version->directory(version).isDirectory());
        prefs.edit().putInt("active",choice.active).putInt("pending",choice.pending).putInt("previous",choice.previous).putInt("blocked",choice.blocked).putBoolean("trial",choice.trial).commit();
        activeVersion=choice.active>0?choice.active:bundled;activeRoot=choice.active>0?directory(choice.active):null;
        if(choice.restored){status="restored";message="Se ha recuperado la versión anterior de la pizarra.";}
    }
    public File activeRoot(){return activeRoot;}
    public synchronized boolean isTrial(){return prefs.getBoolean("trial",false);}
    public synchronized void ready(){if(isTrial()){prefs.edit().putBoolean("trial",false).commit();message="Mejoras aplicadas. Versión "+activeVersion+".";status="current";notifyChanged();}}
    public synchronized void rollback(){int broken=prefs.getInt("active",0),previous=prefs.getInt("previous",0);prefs.edit().putInt("active",previous).putInt("blocked",broken).putBoolean("trial",false).remove("pending").commit();status="restored";message="Se ha recuperado la versión anterior de la pizarra.";}
    public String info(){try{JSONObject obj=new JSONObject();obj.put("status",status);obj.put("message",message);obj.put("version",activeVersion);obj.put("pending",prefs.getInt("pending",0));obj.put("lastCheck",prefs.getLong("lastCheck",0));return obj.toString();}catch(Exception e){return "{}";}}
    private void notifyChanged(){Listener l=listener;if(l!=null)l.changed();}
    private void update(String s,String text){status=s;message=text;notifyChanged();}
    public synchronized void check(){if(checking)return;checking=true;executor.execute(()->{synchronized(WebUpdates.class){try{
        update("checking","Buscando mejoras…");File manifestFile=new File(root,"manifest.tmp");download(BASE+"web-update.json",manifestFile,65536);JSONObject manifest=new JSONObject(UpdateArchive.read(manifestFile));manifestFile.delete();
        if(manifest.getInt("schema")!=1)throw new IOException("Unsupported update format");int version=manifest.getInt("version");prefs.edit().putLong("lastCheck",System.currentTimeMillis()).apply();
        if(manifest.getInt("minNative")>BuildConfig.UPDATE_API){update("native","Esta mejora necesita una nueva versión Android. Puedes seguir utilizando la pizarra actual.");return;}
        if(version<=activeVersion){update("current","Tu pizarra está actualizada. Versión "+activeVersion+".");return;}
        if(version==prefs.getInt("blocked",0)){update("restored","Se mantiene la versión anterior porque la última mejora no pudo iniciarse.");return;}
        if(version==prefs.getInt("pending",0)&&directory(version).isDirectory()){update("ready","Mejoras descargadas. Se aplicarán en el próximo inicio.");return;}
        String name=manifest.getString("file"),hash=manifest.getString("sha256");long size=manifest.getLong("size");if(!name.equals("pizarra-web-"+version+".zip")||!hash.matches("[0-9a-f]{64}")||size<1||size>15*1024*1024)throw new IOException("Invalid manifest");
        update("downloading","Descargando mejoras. Puedes seguir usando la pizarra.");File archive=new File(root,"download.tmp"),stage=new File(root,"staging");UpdateArchive.delete(stage);
        download(BASE+name,archive,15*1024*1024);if(archive.length()!=size||!hash.equals(UpdateArchive.sha256(archive)))throw new IOException("Invalid download");
        try{UpdateArchive.extract(archive,stage);JSONObject metadata=new JSONObject(UpdateArchive.read(new File(stage,"web-version.json")));if(metadata.getInt("version")!=version||metadata.getInt("updateApi")>BuildConfig.UPDATE_API)throw new IOException("Invalid version");File dest=directory(version);UpdateArchive.delete(dest);if(!stage.renameTo(dest))throw new IOException("Cannot stage update");prefs.edit().putInt("pending",version).commit();}finally{archive.delete();UpdateArchive.delete(stage);}
        update("ready","Mejoras descargadas. Se aplicarán en el próximo inicio.");
    }catch(Exception e){if(prefs.getInt("pending",0)>activeVersion)update("ready","Hay mejoras listas para el próximo inicio.");else update("offline","No se pudo comprobar ahora. La pizarra sigue funcionando sin conexión.");}finally{checking=false;}}});}
    public void close(){listener=null;executor.shutdown();}
    private static void download(String location,File destination,long max) throws Exception {
        HttpURLConnection connection=null;try{for(int i=0;i<6;i++){
            URL url=new URL(location);if(!"https".equals(url.getProtocol()))throw new IOException("HTTPS required");String host=url.getHost();if(!(host.equals("github.com")||host.equals("release-assets.githubusercontent.com")||host.equals("objects.githubusercontent.com")))throw new IOException("Unexpected update host");
            connection=(HttpURLConnection)url.openConnection();connection.setConnectTimeout(12000);connection.setReadTimeout(20000);connection.setInstanceFollowRedirects(false);connection.setRequestProperty("User-Agent","PizarraVila/1");connection.setRequestProperty("Cache-Control","no-cache");int code=connection.getResponseCode();if(code==301||code==302||code==303||code==307||code==308){String next=connection.getHeaderField("Location");connection.disconnect();connection=null;location=new URL(url,next).toString();continue;}if(code!=200)throw new IOException("Download failed");if(connection.getContentLengthLong()>max)throw new IOException("Download too large");try(InputStream in=connection.getInputStream();OutputStream out=new FileOutputStream(destination)){byte[] buf=new byte[16384];int n;long total=0;while((n=in.read(buf))!=-1){total+=n;if(total>max)throw new IOException("Download too large");out.write(buf,0,n);}}return;}throw new IOException("Too many redirects");}finally{if(connection!=null)connection.disconnect();}
    }
}
