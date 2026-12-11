package com.ift310.imagegallery;

import android.net.Uri;

/** Represents one image folder/album on the device */
public class Album {
    public final String name;        // folder name e.g. "Camera"
    public final String bucketId;    // unique ID for this folder
    public final Uri thumbnail;      // first image in folder used as cover
    public final int imageCount;     // how many images are in this folder

    public Album(String name, String bucketId, Uri thumbnail, int imageCount) {
        this.name       = name;
        this.bucketId   = bucketId;
        this.thumbnail  = thumbnail;
        this.imageCount = imageCount;

    }
}
