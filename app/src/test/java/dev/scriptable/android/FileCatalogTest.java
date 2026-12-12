package dev.scriptable.android;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=28)
public class FileCatalogTest {
    private ScriptRepository repo() throws Exception { return new ScriptRepository(RuntimeEnvironment.getApplication()); }
    @Test public void createsListsReadsRenamesAndDeletesRealFiles() throws Exception {
        ScriptRepository r=repo(); String dir="/documents/catalog-test";
        r.catalogMkdir(dir);
        byte[] data="Привет".getBytes(StandardCharsets.UTF_8);
        r.catalogWrite(dir+"/test.txt", data,false);
        JSONObject entry=r.catalogList(dir).getJSONObject(0);
        assertEquals("test.txt",entry.getString("name"));assertEquals(data.length,entry.getLong("size"));
        assertFalse(entry.has("base64"));assertArrayEquals(data,r.catalogRead(dir+"/test.txt",1024));
        r.catalogMutation(new JSONObject().put("op","move").put("path",dir+"/test.txt").put("destination",dir+"/new.txt"));
        assertEquals("new.txt",r.catalogList(dir).getJSONObject(0).getString("name"));
        r.catalogMutation(new JSONObject().put("op","remove").put("path",dir));
    }
    @Test public void streamsLargeFilesAndListsMetadataWithoutLoadingContents() throws Exception {
        ScriptRepository r=repo();
        byte[] bytes=new byte[17*1024*1024]; bytes[0]=42; bytes[bytes.length-1]=99;
        String path="/documents/large.bin";
        try(java.io.ByteArrayInputStream in=new java.io.ByteArrayInputStream(bytes)){r.catalogImport(path,in);}
        JSONObject entry=r.fileSnapshot().getJSONObject(path);
        assertEquals(bytes.length,entry.getLong("size")); assertTrue(entry.getBoolean("nativeFile")); assertFalse(entry.has("base64"));
        java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();r.catalogExport(path,out);
        assertArrayEquals(bytes,out.toByteArray());
    }
    @Test public void unlinkedCloudRemainsLocal() throws Exception {
        ScriptRepository r=repo();
        r.catalogWrite("/cloud/local.txt",new byte[]{5},false);
        assertArrayEquals(new byte[]{5},r.catalogRead("/cloud/local.txt",100));
        assertEquals(0,NativeCloudFolder.status(RuntimeEnvironment.getApplication()).getInt("pending"));
    }
    @Test public void rejectsOverwriteAndTraversal() throws Exception {
        ScriptRepository r=repo();r.catalogWrite("/documents/existing.txt",new byte[]{1},false);
        try {r.catalogWrite("/documents/existing.txt",new byte[]{2},false);fail("overwrite allowed");}catch(Exception expected){}
        assertArrayEquals(new byte[]{1},r.catalogRead("/documents/existing.txt",10));
        try {r.catalogRead("/documents/../../scripts.json",1000);fail("traversal allowed");}catch(Exception expected){}
        try {r.catalogMkdir("/documents/../library/escaped");fail("cross-root traversal allowed");}catch(Exception expected){}
    }
}
