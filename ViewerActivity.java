package com.ift310.imagegallery;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

/**
 * Full-screen image viewer.
 * Receives a list of image URIs and the starting position from AlbumActivity.
 * Prev/Next buttons with boundary disabling + navigation click counter.
 */
public class ViewerActivity extends AppCompatActivity {

    private List<Uri> images = new ArrayList<>();
    private int currentIndex = 0;
    private int navClickCount = 0;

    private ImageView imageView;
    private TextView tvIndex, tvNavCount;
    private Button btnPrev, btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viewer);

        imageView  = findViewById(R.id.imageView);
        tvIndex    = findViewById(R.id.tvIndex);
        tvNavCount = findViewById(R.id.tvNavCount);
        btnPrev    = findViewById(R.id.btnPrev);
        btnNext    = findViewById(R.id.btnNext);

        // Receive images and starting position from AlbumActivity
        ArrayList<String> uriStrings = getIntent().getStringArrayListExtra("images");
        currentIndex = getIntent().getIntExtra("position", 0);

        if (uriStrings != null) {
            for (String s : uriStrings) images.add(Uri.parse(s));
        }

        btnPrev.setOnClickListener(v -> { currentIndex--; navClickCount++; updateUI(); });
        btnNext.setOnClickListener(v -> { currentIndex++; navClickCount++; updateUI(); });

        updateUI();
    }

    private void updateUI() {
        if (images.isEmpty()) return;

        Glide.with(this).load(images.get(currentIndex)).into(imageView);

        tvIndex.setText((currentIndex + 1) + " / " + images.size());
        tvNavCount.setText("Clicks: " + navClickCount);

        // Boundary logic
        btnPrev.setEnabled(currentIndex > 0);
        btnNext.setEnabled(currentIndex < images.size() - 1);
    }
}
