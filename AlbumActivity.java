package com.ift310.imagegallery;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows all images inside a selected album as a 3-column grid.
 * Tap any image to open the full-screen viewer.
 */
public class AlbumActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_album);

        String bucketId   = getIntent().getStringExtra("bucket_id");
        String albumName  = getIntent().getStringExtra("album_name");

        TextView tvTitle = findViewById(R.id.tvAlbumTitle);
        tvTitle.setText(albumName);

        // Load all images in this specific folder
        List<Uri> images = loadImagesForBucket(bucketId);

        RecyclerView rv = findViewById(R.id.rvImages);
        rv.setLayoutManager(new GridLayoutManager(this, 3));
        rv.setAdapter(new ImageAdapter(this, images, position -> {
            // Open full-screen viewer at the tapped image position
            Intent intent = new Intent(this, ViewerActivity.class);
            intent.putExtra("album_name", albumName);
            intent.putExtra("position", position);
            // Pass all image URIs as strings
            ArrayList<String> uriStrings = new ArrayList<>();
            for (Uri uri : images) uriStrings.add(uri.toString());
            intent.putStringArrayListExtra("images", uriStrings);
            startActivity(intent);
        }));
    }

    /** Query MediaStore for all images in a specific bucket/folder */
    private List<Uri> loadImagesForBucket(String bucketId) {
        List<Uri> images = new ArrayList<>();
        String[] projection = { MediaStore.Images.Media._ID };
        String selection    = MediaStore.Images.Media.BUCKET_ID + " = ?";
        String[] selArgs    = { bucketId };
        String sortOrder    = MediaStore.Images.Media.DATE_ADDED + " DESC";

        try (Cursor c = getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, projection, selection, selArgs, sortOrder)) {
            if (c == null) return images;
            int idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
            while (c.moveToNext()) {
                long id = c.getLong(idCol);
                images.add(Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(id)));
            }
        }
        return images;
    }
}
