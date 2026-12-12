package dev.scriptable.android;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.KeyStore;
import java.util.UUID;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** The app's private durable store. No script can address arbitrary Android paths. */
public final class ScriptRepository {
    static final Object STORAGE_LOCK = new Object();
    // Zero means no application byte quota; the VM and filesystem still have limits.
    static final int MAX_BYTES = 0;
    static final int MAX_SCRIPT_BYTES = 0;
    private static final String KEY_ALIAS = "scriptable.private.keychain.v1";
    private final Context context;
    private final File root;
    private JSONArray scripts;

    ScriptRepository(Context context) throws Exception {
        this.context = context.getApplicationContext();
        root = new File(context.getFilesDir(), "script-files");
        synchronized (STORAGE_LOCK) {
            for (String name : new String[]{"documents", "cache", "temporary", "library", "cloud", "bookmarks"}) {
                File dir = new File(root, name);
                if (!dir.isDirectory() && !dir.mkdirs()) throw new Exception("Cannot create private storage");
            }
        }
        File scriptFile = new File(context.getFilesDir(), "scripts.json");
        if (scriptFile.isFile()) scripts = new JSONArray(new String(readFile(scriptFile, MAX_BYTES), StandardCharsets.UTF_8));
        else {
            try (InputStream stream = context.getAssets().open("examples.json")) {
                JSONArray examples = new JSONArray(new String(readStream(stream, MAX_BYTES), StandardCharsets.UTF_8));
                scripts = new JSONArray();
                for (int i = 0; i < Math.min(4, examples.length()); i++) scripts.put(examples.getJSONObject(i));
            } catch (Exception ignored) { scripts = new JSONArray(); }
            for (int i = 0; i < scripts.length(); i++) {
                JSONObject script = scripts.getJSONObject(i);
                if (!script.has("id")) script.put("id", UUID.randomUUID().toString());
                if (!script.has("updatedAt")) script.put("updatedAt", System.currentTimeMillis());
                if (!script.has("color")) script.put("color", "#4C7CF3");
                if (!script.has("icon")) script.put("icon", "code");
            }
            persistScripts();
        }
    }

    JSONArray list() throws Exception { synchronized(STORAGE_LOCK){reloadScripts();return new JSONArray(scripts.toString());} }
    private void reloadScripts() throws Exception {File file=new File(context.getFilesDir(),"scripts.json");if(file.isFile())scripts=new JSONArray(new String(readFile(file,MAX_BYTES),StandardCharsets.UTF_8));}

    JSONObject find(String id) throws Exception { synchronized(STORAGE_LOCK){reloadScripts();return findLocked(id);} }
    private JSONObject findLocked(String id) throws Exception {
        for (int i = 0; i < scripts.length(); i++) {
            JSONObject script = scripts.getJSONObject(i);
            if (id.equals(script.optString("id"))) return new JSONObject(script.toString());
        }
        throw new Exception("Script was not found");
    }

    JSONObject save(JSONObject payload) throws Exception { synchronized(STORAGE_LOCK){reloadScripts();return saveLocked(payload);} }
    private JSONObject saveLocked(JSONObject payload) throws Exception {
        String name = payload.optString("name", "Untitled").trim();
        String code = payload.optString("code", "");
        if (name.length() == 0 || name.length() > 120) throw new Exception("Script name must contain 1–120 characters");

        String id = payload.optString("id", "");
        if (id.isEmpty()) id = UUID.randomUUID().toString();
        if (!id.matches("[A-Za-z0-9_-]{1,80}")) throw new Exception("Invalid script ID");
        JSONObject script = new JSONObject().put("id", id).put("name", name).put("code", code)
                .put("color", payload.optString("color", "#4C7CF3")).put("icon", payload.optString("icon", "code"))
                .put("updatedAt", System.currentTimeMillis());
        JSONArray next = new JSONArray();
        boolean replaced = false;
        for (int i = 0; i < scripts.length(); i++) {
            JSONObject current = scripts.getJSONObject(i);
            if (id.equals(current.optString("id"))) { next.put(script); replaced = true; }
            else next.put(current);
        }
        if (!replaced) next.put(script);

        atomicWrite(new File(context.getFilesDir(), "scripts.json"), next.toString().getBytes(StandardCharsets.UTF_8));
        scripts = next;
        return new JSONObject(script.toString());
    }

    boolean delete(String id) throws Exception { synchronized(STORAGE_LOCK){reloadScripts();return deleteLocked(id);} }
    private boolean deleteLocked(String id) throws Exception {
        JSONArray next = new JSONArray();
        boolean deleted = false;
        for (int i = 0; i < scripts.length(); i++) {
            JSONObject script = scripts.getJSONObject(i);
            if (id.equals(script.optString("id"))) deleted = true;
            else next.put(script);
        }
        atomicWrite(new File(context.getFilesDir(), "scripts.json"), next.toString().getBytes(StandardCharsets.UTF_8));
        scripts = next;
        return deleted;
    }

    private void persistScripts() throws Exception {
        atomicWrite(new File(context.getFilesDir(), "scripts.json"), scripts.toString().getBytes(StandardCharsets.UTF_8));
    }

    synchronized JSONObject settings() throws Exception {
        JSONObject result = new JSONObject(context.getSharedPreferences("settings", Context.MODE_PRIVATE).getString("json", "{}"));
        result.remove("compact");
        return result;
    }

    synchronized JSONObject setSettings(JSONObject payload) throws Exception {
        JSONObject result = settings();
        for (java.util.Iterator<String> iterator = payload.keys(); iterator.hasNext();) {
            String key = iterator.next();
            if (!"compact".equals(key)) result.put(key, payload.get(key));
        }

        if (!context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putString("json", result.toString()).commit())
            throw new Exception("Settings could not be saved");
        return result;
    }

    private File resolve(String path) throws Exception {
        if (path == null || !path.matches("^/(documents|cache|temporary|library|cloud|bookmarks)(/.*)?$") || path.indexOf('\0') >= 0)
            throw new Exception("Paths must be inside /documents, /cache, /temporary or /library");
        File candidate = new File(root, path.substring(1)).getCanonicalFile();
        File allowedRoot = new File(root, path.split("/", 3)[1]).getCanonicalFile();
        if (!candidate.equals(allowedRoot) && !candidate.getPath().startsWith(allowedRoot.getPath() + File.separator))
            throw new Exception("Path escapes its private storage directory");
        return candidate;
    }

    /** UI-only listing: no base64 snapshot, no access outside the FileManager roots. */
    JSONArray catalogList(String path) throws Exception { synchronized (STORAGE_LOCK) {
        JSONArray entries = new JSONArray();
        File directory = resolve(path);
        if (!directory.isDirectory()) throw new Exception("Directory does not exist");
        File[] children = directory.listFiles();
        if (children == null) throw new Exception("Directory cannot be read");

        for (File child : children) {
            String childPath = path + "/" + child.getName();
            File safe = resolve(childPath);
            if (!safe.equals(child.getAbsoluteFile()) || (!safe.isDirectory() && !safe.isFile())) continue;
            entries.put(new JSONObject().put("name", child.getName()).put("path", childPath)
                .put("directory", safe.isDirectory()).put("size", safe.isFile() ? safe.length() : 0)
                .put("modified", safe.lastModified()));
        }
        return entries;
    }}
    byte[] catalogRead(String path, int limit) throws Exception { synchronized (STORAGE_LOCK) {
        File file = resolve(path);
        if (!file.isFile()) throw new Exception("File does not exist");
        return readFile(file, limit);
    }}
    JSONObject runtimeRead(String path) throws Exception {
        byte[] bytes = catalogRead(path, 0);
        return new JSONObject().put("base64", Base64.encodeToString(bytes, Base64.NO_WRAP));
    }
    void catalogImport(String path, InputStream input) throws Exception {
        synchronized(STORAGE_LOCK) {
            File file=resolve(path);
            if(file.exists())throw new Exception("File already exists");
            File parent=file.getParentFile();
            if(!parent.isDirectory()&&!parent.mkdirs())throw new Exception("Cannot create parent directory");
            File temporary=File.createTempFile(".import-",".tmp",parent);
            try {
                try(FileOutputStream output=new FileOutputStream(temporary)){
                    byte[] buffer=new byte[65536]; int n;
                    while((n=input.read(buffer))!=-1)output.write(buffer,0,n);
                    output.getFD().sync();
                }
                Files.move(temporary.toPath(),file.toPath(),StandardCopyOption.ATOMIC_MOVE);
            } finally {if(temporary.exists())temporary.delete();}
        }
        catalogCloudMutation(new JSONObject().put("op","write").put("path",path));
    }
    void catalogExport(String path, java.io.OutputStream output) throws Exception {
        synchronized(STORAGE_LOCK) {
            File file=resolve(path);
            if(!file.isFile())throw new Exception("File does not exist");
            try(InputStream input=new FileInputStream(file)){
                byte[] buffer=new byte[65536];int n;
                while((n=input.read(buffer))!=-1)output.write(buffer,0,n);
            }
        }
    }
    void catalogWrite(String path, byte[] data, boolean replace) throws Exception {
        JSONObject payload = new JSONObject().put("op", "write").put("path", path)
            .put("base64", Base64.encodeToString(data, Base64.NO_WRAP));
        synchronized (STORAGE_LOCK) {
            File file = resolve(path);
            if (!replace && file.exists()) throw new Exception("File already exists");
            if (replace && !file.isFile()) throw new Exception("File does not exist");

            fileOperationLocked(payload);
        }
        catalogCloudMutation(payload);
    }
    void catalogMkdir(String path) throws Exception {
        JSONObject payload = new JSONObject().put("op", "createDirectory").put("path", path);
        synchronized (STORAGE_LOCK) {
            if (resolve(path).exists()) throw new Exception("Name already exists");
            fileOperationLocked(payload);
        }
        catalogCloudMutation(payload);
    }
    void catalogMutation(JSONObject payload) throws Exception {
        fileOperation(payload);
        catalogCloudMutation(payload);
    }
    private void catalogCloudMutation(JSONObject payload) throws Exception {
        String path = payload.getString("path");
        JSONObject links = NativeCloudFolder.folders(context);
        String alias = path.startsWith("/cloud/") ? "Cloud" : path.startsWith("/bookmarks/") ? path.substring(11).split("/",2)[0] : "";
        if (!alias.isEmpty() && links.has(alias)) NativeCloudFolder.mutation(context,payload);
    }

    JSONObject fileSnapshot() throws Exception { synchronized (STORAGE_LOCK) { return fileSnapshotLocked(); } }

    private JSONObject fileSnapshotLocked() throws Exception {
        JSONObject snapshot = new JSONObject();
        JSONObject metadata = metadata();
        for (String dir : new String[]{"documents", "cache", "temporary", "library", "cloud", "bookmarks"}) snapshotDirectory(new File(root, dir), "/" + dir, snapshot, metadata);

        return snapshot;
    }

    private void snapshotDirectory(File directory, String path, JSONObject result, JSONObject metadata) throws Exception {
        result.put(path, new JSONObject().put("type", "directory").put("modifiedAt", directory.lastModified()).put("createdAt", creationTime(directory, path, metadata)));
        File[] children = directory.listFiles();
        if(children==null)return;
        for(File child:children){
            String childPath=path+"/"+child.getName();
            if(!resolve(childPath).equals(child.getAbsoluteFile())||Files.isSymbolicLink(child.toPath()))continue;
            if(child.isDirectory())snapshotDirectory(child,childPath,result,metadata);
            else if(child.isFile())result.put(childPath,new JSONObject().put("type","file").put("size",child.length()).put("nativeFile",true).put("modifiedAt",child.lastModified()).put("createdAt",creationTime(child,childPath,metadata)));
        }
    }

    Object fileOperation(JSONObject payload) throws Exception { synchronized (STORAGE_LOCK) { return fileOperationLocked(payload); } }

    private Object fileOperationLocked(JSONObject payload) throws Exception {
        String operation = payload.getString("op");
        File source = resolve(payload.getString("path"));
        boolean isRoot = source.getParentFile().getCanonicalFile().equals(root.getCanonicalFile());
        switch (operation) {
            case "writeString": case "write": {
                if (isRoot) throw new Exception("Cannot overwrite a storage directory");
                if (source.isDirectory()) throw new Exception("Cannot overwrite a directory with a file");
                byte[] data = operation.equals("writeString") ? payload.optString("text", "").getBytes(StandardCharsets.UTF_8)
                        : Base64.decode(payload.optString("base64", ""), Base64.DEFAULT);

                long createdAt = source.exists() ? creationTime(source, virtualPath(source), metadata()) : System.currentTimeMillis();
                atomicWrite(source, data);
                JSONObject metadata = metadata(); JSONObject item = metadata.getJSONObject("files").optJSONObject(virtualPath(source));
                if (item == null) item = new JSONObject().put("tags", new JSONArray()).put("attributes", new JSONObject());
                item.put("createdAt", createdAt); metadata.getJSONObject("files").put(virtualPath(source), item); persistMetadata(metadata);
                return new JSONObject().put("modifiedAt", source.lastModified());
            }
            case "createDirectory":
                if (source.exists() && !source.isDirectory()) throw new Exception("A file already exists at this path");

                if (!source.isDirectory() && !source.mkdirs()) throw new Exception("Directory could not be created");
                return true;
            case "remove":
                if (isRoot) throw new Exception("Cannot remove a storage directory");
                removeTree(source);
                return true;
            case "move": case "copy": {
                File destination = resolve(payload.getString("destination"));
                if (isRoot || destination.getParentFile().getCanonicalFile().equals(root.getCanonicalFile())) throw new Exception("Cannot replace a storage directory");
                if (!source.exists()) throw new Exception("Source does not exist");
                if (destination.exists()) throw new Exception("Destination already exists");
                if (source.equals(destination) || destination.getPath().startsWith(source.getPath() + File.separator)) throw new Exception("Destination must be outside the source");

                if (operation.equals("copy")) {

                    copyTree(source, destination);
                } else {
                    File parent = destination.getParentFile();
                    if (!parent.isDirectory() && !parent.mkdirs()) throw new Exception("Cannot create destination directory");
                    Files.move(source.toPath(), destination.toPath());
                }
                return true;
            }
            default: throw new Exception("Unsupported file operation: " + operation);
        }
    }

    private boolean isScriptMirror(String path) throws Exception {
        if(!path.startsWith("/documents/")||path.substring(11).contains("/")||!path.endsWith(".js"))return false;
        reloadScripts();String name=path.substring(11,path.length()-3);for(int i=0;i<scripts.length();i++)if(name.equals(scripts.getJSONObject(i).optString("name")))return true;return false;
    }
    private String virtualPath(File file) throws Exception {
        return "/" + root.getCanonicalFile().toPath().relativize(file.getCanonicalFile().toPath()).toString().replace(File.separatorChar, '/');
    }

    JSONObject metadata() throws Exception { synchronized (STORAGE_LOCK) { return metadataLocked(); } }

    private JSONObject metadataLocked() throws Exception {
        JSONObject value = new JSONObject(context.getSharedPreferences("file-metadata", Context.MODE_PRIVATE).getString("json", "{}"));
        if (value.optJSONObject("files") == null) value.put("files", new JSONObject());
        if (value.optJSONObject("bookmarks") == null) value.put("bookmarks", new JSONObject());
        return value;
    }

    private void persistMetadata(JSONObject value) throws Exception {
        String json = value.toString();

        if (!context.getSharedPreferences("file-metadata", Context.MODE_PRIVATE).edit().putString("json", json).commit()) throw new Exception("File metadata could not be saved");
    }

    Object metadataOperation(JSONObject payload) throws Exception { synchronized (STORAGE_LOCK) { return metadataOperationLocked(payload); } }

    private Object metadataOperationLocked(JSONObject payload) throws Exception {
        JSONObject value = metadata(); String op = payload.getString("op");
        if ("removeBookmark".equals(op)) { value.getJSONObject("bookmarks").remove(payload.getString("name")); persistMetadata(value); return true; }
        File file = resolve(payload.getString("path")); if (!file.exists() && !isScriptMirror(payload.getString("path"))) throw new Exception("File does not exist"); String path = virtualPath(file);
        if ("bookmark".equals(op)) {
            String name = payload.getString("name"); if (name.isEmpty() || name.length() > 80 || name.contains("/") || name.contains("\\") || name.equals(".") || name.equals("..")) throw new Exception("Invalid bookmark name");
            value.getJSONObject("bookmarks").put(name, path);
        } else {
            JSONObject item = value.getJSONObject("files").optJSONObject(path); if (item == null) item = new JSONObject().put("tags", new JSONArray()).put("attributes", new JSONObject()).put("createdAt", creationTime(file, path, value));
            JSONArray tags = item.optJSONArray("tags"); if (tags == null) tags = new JSONArray(); JSONObject attributes = item.optJSONObject("attributes"); if (attributes == null) attributes = new JSONObject();
            switch (op) {
                case "addTag": case "removeTag": {
                    String tag = payload.getString("tag");  JSONArray next = new JSONArray(); boolean exists = false;
                    for (int i = 0; i < tags.length(); i++) { String current = tags.getString(i); if (current.equals(tag)) exists = true; if (!"removeTag".equals(op) || !current.equals(tag)) next.put(current); }
                    if ("addTag".equals(op) && !exists) next.put(tag); item.put("tags", next); break;
                }
                case "writeAttribute": case "removeAttribute": {
                    String name = payload.getString("name"); if (name.isEmpty() || name.length() > 200) throw new Exception("Invalid attribute name");
                    if ("removeAttribute".equals(op)) attributes.remove(name); else { String content = payload.getString("value");  attributes.put(name, content); }
                    item.put("attributes", attributes); break;
                }
                default: throw new Exception("Unsupported file metadata operation: " + op);
            }
            value.getJSONObject("files").put(path, item);
        }
        persistMetadata(value); return true;
    }

    private long creationTime(File file, String path, JSONObject metadata) {
        JSONObject item = metadata.optJSONObject("files") == null ? null : metadata.optJSONObject("files").optJSONObject(path);
        long persisted = item == null ? 0 : item.optLong("createdAt", 0); if (persisted > 0) return persisted;
        try { long created = Files.readAttributes(file.toPath(), java.nio.file.attribute.BasicFileAttributes.class).creationTime().toMillis(); if (created > 0) return created; } catch (Exception ignored) { }
        return Math.max(0, file.lastModified());
    }

    /** Validate the staged tree before an atomic replacement of a linked folder. */
    void replaceFolderFromStaging(File stage, String virtualPath) throws Exception {
        synchronized (STORAGE_LOCK) {
            if (virtualPath == null || !(virtualPath.equals("/cloud") || virtualPath.matches("/bookmarks/[^/\\\\]{1,80}"))) throw new Exception("Only a linked cloud or bookmark folder can be replaced");
            String alias = virtualPath.substring(virtualPath.lastIndexOf('/') + 1);
            if (alias.equals(".") || alias.equals("..") || virtualPath.indexOf('\0') >= 0) throw new Exception("Invalid cloud folder path");
            File cacheRoot = context.getCacheDir().getCanonicalFile(), staged = stage.getCanonicalFile(), target = resolve(virtualPath);
            if (!target.getPath().startsWith(root.getCanonicalPath() + File.separator) || Files.isSymbolicLink(new File(root, virtualPath.substring(1)).toPath())) throw new Exception("Linked folder target must remain inside private file storage");
            if (!staged.isDirectory() || !staged.getPath().startsWith(cacheRoot.getPath() + File.separator) || Files.isSymbolicLink(stage.toPath())) throw new Exception("Staging must be a private cache directory");
            verifyStagedTree(staged, staged, new int[]{0}, 0);
            File parent = target.getParentFile(); if (!parent.isDirectory() && !parent.mkdirs()) throw new Exception("Cannot create linked folder parent");
            File backup = new File(cacheRoot, "scriptable-folder-backup-" + UUID.randomUUID());
            boolean backedUp = false;
            try {
                if (target.exists()) { Files.move(target.toPath(), backup.toPath(), StandardCopyOption.ATOMIC_MOVE); backedUp = true; }
                Files.move(staged.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE);
            } catch (Exception failure) {
                if (backedUp) {
                    try { if (target.exists()) removeBoundedTree(target, target.getCanonicalFile()); Files.move(backup.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE); }
                    catch (Exception restore) { failure.addSuppressed(restore); throw new Exception("Cloud folder replacement failed; the original is retained in private cache at " + backup.getName(), failure); }
                }
                throw failure;
            }
            if (backedUp) { try { removeBoundedTree(backup, backup.getCanonicalFile()); } catch (Exception ignored) { /* The validated private-cache backup can be reclaimed by Android. */ } }
        }
    }

    private void verifyStagedTree(File current, File allowed, int[] count, int depth) throws Exception {
        if (depth > 256 || Files.isSymbolicLink(current.toPath())) throw new Exception("Staged folder contains excessive depth or a symbolic link");
        File resolved = current.getCanonicalFile(); if (!resolved.equals(allowed) && !resolved.getPath().startsWith(allowed.getPath() + File.separator)) throw new Exception("Staged entry escapes its private cache directory");
        if (current.isDirectory()) { File[] children = current.listFiles(); if (children == null) throw new Exception("Staged folder cannot be read"); for (File child : children) verifyStagedTree(child, allowed, count, depth + 1); }
        else if (!current.isFile()) throw new Exception("Unsupported staged file type");
    }

    private void removeBoundedTree(File current, File allowed) throws Exception {
        if (Files.isSymbolicLink(current.toPath())) { Files.deleteIfExists(current.toPath()); return; }
        File resolved = current.getCanonicalFile(); if (!resolved.equals(allowed) && !resolved.getPath().startsWith(allowed.getPath() + File.separator)) throw new Exception("Cleanup target escapes its verified private directory");
        File[] children = current.isDirectory() ? current.listFiles() : null; if (children != null) for (File child : children) removeBoundedTree(child, allowed);
        Files.deleteIfExists(current.toPath());
    }

    private void copyTree(File source, File destination) throws Exception {
        if (source.isDirectory()) {
            if (!destination.mkdirs()) throw new Exception("Cannot create directory");
            File[] children = source.listFiles();
            if (children != null) for (File child : children) copyTree(child, new File(destination, child.getName()));
        } else { Files.copy(source.toPath(), destination.toPath()); }
    }

    private void removeTree(File file) throws Exception {
        File[] children = file.isDirectory() ? file.listFiles() : null;
        if (children != null) for (File child : children) removeTree(child);
        if (file.exists() && !file.delete()) throw new Exception("Could not remove file");
    }

    JSONObject keychainSnapshot() throws Exception { synchronized (STORAGE_LOCK) { return keychainSnapshotLocked(); } }

    private JSONObject keychainSnapshotLocked() throws Exception {
        JSONObject result = new JSONObject();
        java.util.Map<String, ?> values = context.getSharedPreferences("keychain", Context.MODE_PRIVATE).getAll();
        for (String key : values.keySet()) {
            Object encrypted = values.get(key);
            if (encrypted instanceof String) result.put(key, decrypt((String) encrypted));
        }
        return result;
    }

    Object keychainOperation(JSONObject payload) throws Exception { synchronized (STORAGE_LOCK) { return keychainOperationLocked(payload); } }

    private Object keychainOperationLocked(JSONObject payload) throws Exception {
        String key = payload.getString("key");
        if (key.isEmpty() || key.length() > 200) throw new Exception("Key must contain 1–200 characters");
        android.content.SharedPreferences preferences = context.getSharedPreferences("keychain", Context.MODE_PRIVATE);
        if ("remove".equals(payload.getString("op"))) {
            if (!preferences.edit().remove(key).commit()) throw new Exception("Key could not be removed");
        } else if ("set".equals(payload.getString("op"))) {
            String value = payload.getString("value");

            if (!preferences.edit().putString(key, encrypt(value)).commit()) throw new Exception("Key could not be saved");
        } else throw new Exception("Unsupported keychain operation");
        return true;
    }

    private SecretKey secretKey() throws Exception {
        synchronized (STORAGE_LOCK) { return secretKeyLocked(); }
    }

    private SecretKey secretKeyLocked() throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        if (store.containsAlias(KEY_ALIAS)) return (SecretKey) store.getKey(KEY_ALIAS, null);
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return generator.generateKey();
    }

    private String encrypt(String value) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey());
        byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
        return Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP) + ":" + Base64.encodeToString(encrypted, Base64.NO_WRAP);
    }

    private String decrypt(String encrypted) throws Exception {
        String[] parts = encrypted.split(":", 2);
        if (parts.length != 2) throw new Exception("Keychain value is corrupt");
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), new GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP)));
        return new String(cipher.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)), StandardCharsets.UTF_8);
    }

    static byte[] readStream(InputStream stream, int limit) throws Exception {
        if (limit < 0) throw new Exception("Storage limit exceeded");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int count;
        while ((count = stream.read(buffer)) != -1) {
            if (limit > 0 && (long)output.size() + count > limit) throw new Exception("Data exceeds the " + (limit / 1024) + " KB limit");
            output.write(buffer, 0, count);
        }
        return output.toByteArray();
    }

    private static byte[] readFile(File file, int limit) throws Exception {
        try (InputStream stream = new FileInputStream(file)) { return readStream(stream, limit); }
    }

    static void atomicWrite(File destination, byte[] bytes) throws Exception {
        File parent = destination.getParentFile();
        if (!parent.isDirectory() && !parent.mkdirs()) throw new Exception("Could not create parent directory");
        File temporary = File.createTempFile(".write-", ".tmp", parent);
        try {
            try (FileOutputStream output = new FileOutputStream(temporary)) { output.write(bytes); output.getFD().sync(); }
            Files.move(temporary.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } finally { if (temporary.exists()) temporary.delete(); }
    }
}
