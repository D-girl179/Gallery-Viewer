package com.ift310.imagegallery;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.VH> {

    public interface OnAlbumClick { void onClick(Album album); }

    private final Context context;
    private final List<Album> albums;
    private final OnAlbumClick listener;

    public AlbumAdapter(Context context, List<Album> albums, OnAlbumClick listener) {
        this.context  = context;
        this.albums   = albums;
        this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_album, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Album album = albums.get(pos);
        h.tvName.setText(album.name);
        h.tvCount.setText(album.imageCount + " photos");
        Glide.with(context).load(album.thumbnail).centerCrop().into(h.ivThumb);
        h.itemView.setOnClickListener(v -> listener.onClick(album));
    }

    @Override public int getItemCount() { return albums.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvName, tvCount;
        VH(View v) {
            super(v);
            ivThumb = v.findViewById(R.id.ivThumbnail);
            tvName  = v.findViewById(R.id.tvAlbumName);
            tvCount = v.findViewById(R.id.tvImageCount);
        }
    }
}
