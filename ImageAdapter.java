package com.ift310.imagegallery;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.VH> {

    public interface OnImageClick { void onClick(int position); }

    private final Context context;
    private final List<Uri> images;
    private final OnImageClick listener;

    public ImageAdapter(Context context, List<Uri> images, OnImageClick listener) {
        this.context  = context;
        this.images   = images;
        this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_image, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Glide.with(context).load(images.get(pos)).centerCrop().into(h.iv);
        h.iv.setOnClickListener(v -> listener.onClick(pos));
    }

    @Override public int getItemCount() { return images.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView iv;
        VH(View v) { super(v); iv = v.findViewById(R.id.ivImage); }
    }
}
