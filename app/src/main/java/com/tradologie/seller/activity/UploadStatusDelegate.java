package com.tradologie.supplier.activity;

import android.content.Context;

import net.gotev.uploadservice.data.UploadInfo;
import net.gotev.uploadservice.network.ServerResponse;

public abstract class UploadStatusDelegate {
    public abstract void onProgress(Context context, UploadInfo uploadInfo);

    public abstract void onError(Context context, UploadInfo uploadInfo, ServerResponse serverResponse, Exception exception);

    public abstract void onCompleted(Context context, UploadInfo uploadInfo, ServerResponse serverResponse);

    public abstract void onCancelled(Context context, UploadInfo uploadInfo);
}
