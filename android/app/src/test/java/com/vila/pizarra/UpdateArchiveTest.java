package com.vila.pizarra;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;
import java.io.*;
import java.util.zip.*;
public class UpdateArchiveTest {
 @Rule public TemporaryFolder temp=new TemporaryFolder();
 private File archive(String... names)throws Exception{File f=temp.newFile();try(ZipOutputStream zip=new ZipOutputStream(new FileOutputStream(f))){for(String name:names){zip.putNextEntry(new ZipEntry(name));zip.write("test".getBytes("UTF-8"));zip.closeEntry();}}return f;}
 @Test public void sha256MatchesKnownContent()throws Exception{File f=temp.newFile();try(OutputStream out=new FileOutputStream(f)){out.write("abc".getBytes("UTF-8"));}assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",UpdateArchive.sha256(f));}
 @Test public void rejectsTraversalBeforeWritingOutsideStaging()throws Exception{File dir=new File(temp.getRoot(),"stage");try{UpdateArchive.extract(archive("../escape.js"),dir);fail();}catch(IOException expected){}assertFalse(new File(temp.getRoot(),"escape.js").exists());}
 @Test public void rejectsUnexpectedNativeCode()throws Exception{try{UpdateArchive.extract(archive("classes.dex"),new File(temp.getRoot(),"stage"));fail();}catch(IOException expected){assertTrue(expected.getMessage().contains("Unexpected"));}}
 @Test public void rejectsPartialBundle()throws Exception{try{UpdateArchive.extract(archive("index.html","app.js"),new File(temp.getRoot(),"stage"));fail();}catch(IOException expected){assertTrue(expected.getMessage().contains("Incomplete"));}}
 @Test public void extractsCompleteBundle()throws Exception{String[] names={"index.html","app.js","core.js","import-core.js","import-ui.js","update-ui.js","manifest.json","sw.js","icon.svg","icon-192.png","icon-512.png","web-version.json","vendor/pdf.min.mjs","vendor/pdf.worker.min.mjs","vendor/PDFJS-LICENSE.txt"};File dir=new File(temp.getRoot(),"stage");UpdateArchive.extract(archive(names),dir);assertEquals("test",UpdateArchive.read(new File(dir,"app.js")));assertTrue(new File(dir,"vendor/pdf.min.mjs").isFile());}
}
