package com.uas.jastipgo.utils;

import android.content.Context;
import android.net.Uri;
import android.webkit.MimeTypeMap;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

public final class LocalImageStorage {
    private LocalImageStorage() {}

    public static String copy(Context context, Uri uri, String directoryName) throws IOException {
        if (uri == null) throw new IOException("URI gambar kosong");
        String mime = context.getContentResolver().getType(uri);
        String extension = mime == null ? null : MimeTypeMap.getSingleton().getExtensionFromMimeType(mime);
        if (mime == null || !mime.startsWith("image/") || extension == null) {
            throw new IOException("Format gambar tidak didukung");
        }
        File directory = new File(context.getFilesDir(), directoryName);
        if (!directory.exists() && !directory.mkdirs()) throw new IOException("Folder gambar tidak dapat dibuat");
        File destination = new File(directory, UUID.randomUUID() + "." + extension);
        try (InputStream input = context.getContentResolver().openInputStream(uri);
             FileOutputStream output = new FileOutputStream(destination)) {
            if (input == null) throw new IOException("Gambar tidak dapat dibuka");
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            output.flush();
            return directoryName + "/" + destination.getName();
        } catch (IOException | RuntimeException exception) {
            destination.delete();
            if (exception instanceof IOException) throw (IOException) exception;
            throw new IOException("Gambar tidak dapat disalin", exception);
        }
    }

    public static File file(Context context, String relativePath) {
        return relativePath == null ? null : new File(context.getFilesDir(), relativePath);
    }

    public static void delete(Context context, String relativePath) {
        File file = file(context, relativePath);
        if (file != null) file.delete();
    }
}
