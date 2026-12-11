package com.ift310.imagegallery;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Home screen — shows all image albums/folders on the device as a 2-column grid.
 * Tap an album to open it.
 */
public class MainActivity extends AppCompatActivity {

    private RecyclerView rvAlbums;

    private final ActivityResultLauncher<String> permissionLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) loadAlbums();
            else Toast.makeText(this, "Permission denied. Cannot load albums.", Toast.LENGTH_LONG).show();
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvAlbums = findViewById(R.id.rvAlbums);
        rvAlbums.setLayoutManager(new GridLayoutManager(this, 2));

        requestPermission();
    }

    private void requestPermission() {
        String perm = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED)
            loadAlbums();
        else
            permissionLauncher.launch(perm);
    }

    /** Reads all image folders from MediaStore and groups them into albums */
    private void loadAlbums() {
        String[] projection = {
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.BUCKET_ID,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME
        };
        String sortOrder = MediaStore.Images.Media.DATE_ADDED + " DESC";

        // Use LinkedHashMap to preserve insertion order (newest album first)
        Map<String, List<Uri>> bucketMap   = new LinkedHashMap<>();
        Map<String, String>    bucketNames = new LinkedHashMap<>();

        try (Cursor c = getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, projection, null, null, sortOrder)) {

            if (c == null) return;
            int idCol     = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
            int bucketId  = c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID);
            int bucketName= c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);

            while (c.moveToNext()) {
                long   id   = c.getLong(idCol);
                String bid  = c.getString(bucketId);
                String name = c.getString(bucketName);
                Uri    uri  = Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(id));

                if (!bucketMap.containsKey(bid)) {
                    bucketMap.put(bid, new ArrayList<>());
                    bucketNames.put(bid, name != null ? name : "Unknown");
                }
                bucketMap.get(bid).add(uri);
            }
        }

        // Build album list
        List<Album> albums = new ArrayList<>();
        for (Map.Entry<String, List<Uri>> entry : bucketMap.entrySet()) {
            String bid   = entry.getKey();
            List<Uri> uris = entry.getValue();
            albums.add(new Album(bucketNames.get(bid), bid, uris.get(0), uris.size()));
        }

        if (albums.isEmpty()) {
            Toast.makeText(this, "No image folders found.", Toast.LENGTH_SHORT).show();
            return;
        }

        rvAlbums.setAdapter(new AlbumAdapter(this, albums, album -> {
            // Open the album — pass bucket ID and name to AlbumActivity
            Intent intent = new Intent(this, AlbumActivity.class);
            intent.putExtra("bucket_id", album.bucketId);
            intent.putExtra("album_name", album.name);
            startActivity(intent);
        }));
    }
}
