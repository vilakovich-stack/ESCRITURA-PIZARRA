package com.vila.pizarra;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;

/** Validates the downloaded archive before making it available to the WebView. */
public final class UpdateArchive {
    private static final Set<String> ALLOWED=new HashSet<>(Arrays.asList("index.html","app.js","core.js","import-core.js","import-ui.js","update-ui.js","manifest.json","sw.js","icon.svg","icon-192.png","icon-512.png","web-version.json","vendor/pdf.min.mjs","vendor/pdf.worker.min.mjs","vendor/PDFJS-LICENSE.txt"));
    public static String sha256(File file) throws Exception {
        MessageDigest digest=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(file)){byte[] buf=new byte[16384];int n;while((n=in.read(buf))!=-1)digest.update(buf,0,n);}StringBuilder out=new StringBuilder();for(byte b:digest.digest())out.append(String.format(Locale.ROOT,"%02x",b&255));return out.toString();
    }
    public static void extract(File archive,File destination) throws Exception {
        if(!destination.mkdirs())throw new IOException("Destination already exists");
        Set<String> seen=new HashSet<>();long total=0;
        try(ZipInputStream zip=new ZipInputStream(new FileInputStream(archive))){ZipEntry entry;byte[] buf=new byte[16384];while((entry=zip.getNextEntry())!=null){String name=entry.getName();if(!ALLOWED.contains(name)||!seen.add(name)||entry.isDirectory())throw new IOException("Unexpected archive entry");File target=new File(destination,name);if(!target.getCanonicalPath().startsWith(destination.getCanonicalPath()+File.separator))throw new IOException("Invalid path");File parent=target.getParentFile();if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException("Cannot create folder");try(OutputStream out=new FileOutputStream(target)){int n;long size=0;while((n=zip.read(buf))!=-1){total+=n;size+=n;if(total>30*1024*1024||size>12*1024*1024)throw new IOException("Archive too large");out.write(buf,0,n);}}}}
        if(!seen.containsAll(ALLOWED))throw new IOException("Incomplete update");
    }
    public static String read(File file) throws Exception {try(InputStream in=new FileInputStream(file);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>1000000)throw new IOException("File too large");out.write(b,0,n);}return out.toString(StandardCharsets.UTF_8.name());}}
    public static void delete(File file){if(file==null||!file.exists())return;if(file.isDirectory()){File[] children=file.listFiles();if(children!=null)for(File child:children)delete(child);}file.delete();}
}
