package com.tradologie.supplier.utils;

import android.app.DownloadManager;
import android.app.Service;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.os.IBinder;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.webkit.MimeTypeMap;
import android.widget.Toast;

import com.tradologie.supplier.R;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class Document_Download_Service extends Service {


    private String documentURL;
    private String documentExtension;
    private String documentNamewithoutspace;
    private DownloadManager mgr;

    private String SrcPath;
    private String directoryPath;
    private String filepath;
    long id;

    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);


        documentURL = SessionManager.getDocumentUrl(getApplicationContext());

        Calendar cal = Calendar.getInstance();
        Date dateTime = cal.getTime();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
        String fulldateTime = sdf.format(dateTime);

        documentNamewithoutspace = SessionManager.getDocumentName(getApplicationContext());

        mgr = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);

        filepath = "Android/data" + File.separator + getPackageName() + File.separator + "files";


        SrcPath = Environment.getExternalStorageDirectory() + File.separator + "Android/data" + File.separator + getPackageName() + File.separator + "files/Documents"
                + File.separator + documentNamewithoutspace;

        File file = new File(SrcPath);
        if (file.exists()) {
            showpdffile();
        } else {
            callDownloadFile();
        }

        return Service.START_STICKY;
    }

    private void CheckDwnloadStatus() {
        // TODO Auto-generated method stub
        DownloadManager.Query query = new DownloadManager.Query();
        Cursor cursor = mgr.query(query);
        if (cursor.moveToFirst()) {
            int columnIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS);
            int status = cursor.getInt(columnIndex);
            int columnReason = cursor.getColumnIndex(DownloadManager.COLUMN_REASON);
            int reason = cursor.getInt(columnReason);
            // int fileNameIndex = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_FILENAME);
            // String savedFilePath = cursor.getString(fileNameIndex);

            switch (status) {
                case DownloadManager.STATUS_FAILED:
                    String failedReason = "";
                    switch (reason) {
                        case DownloadManager.ERROR_FILE_ERROR:
                            failedReason = "ERROR_FILE_ERROR";
                            break;

                        case DownloadManager.ERROR_HTTP_DATA_ERROR:
                            failedReason = "ERROR_HTTP_DATA_ERROR";
                            break;

                        case DownloadManager.ERROR_INSUFFICIENT_SPACE:
                            failedReason = "ERROR_INSUFFICIENT_SPACE";
                            break;
                    }

                    Toast.makeText(Document_Download_Service.this, "FAILED: " + failedReason, Toast.LENGTH_SHORT).show();
                    stopSelf();
                    break;

                case DownloadManager.STATUS_RUNNING:
                    Toast.makeText(Document_Download_Service.this, getResources().getString(R.string.downloaddocumentrequest), Toast.LENGTH_LONG).show();
                    break;

                case DownloadManager.STATUS_SUCCESSFUL:

                    try {
                        if (downloadReceiver != null)
                            unregisterReceiver(downloadReceiver);
                    } catch (Exception e) {

                    }

                    showpdffile();
                    break;
            }
        }

    }

   /* private void showpdffile() {

        Intent bIntent = new Intent();
        bIntent.setAction("DOWNLOAD_COMPLETE");
        sendBroadcast(bIntent);

        File pdfFile = new File(SrcPath);
        MimeTypeMap myMime = MimeTypeMap.getSingleton();
        Intent newIntent = new Intent(Intent.ACTION_VIEW);
        String mimeType = myMime.getMimeTypeFromExtension(fileExt(SrcPath));
        newIntent.setDataAndType(Uri.fromFile(pdfFile), mimeType);
        newIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(newIntent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(Document_Download_Service.this, "No handler for this type of file.", Toast.LENGTH_LONG).show();
        }

        stopSelf();
    }*/

    private void showpdffile() {

        Intent bIntent = new Intent();
        bIntent.setAction("DOWNLOAD_COMPLETE");
        sendBroadcast(bIntent);

        File pdfFile = new File(SrcPath);
        MimeTypeMap myMime = MimeTypeMap.getSingleton();
        Intent newIntent = new Intent(Intent.ACTION_VIEW);
        String mimeType = myMime.getMimeTypeFromExtension(fileExt(SrcPath));


        Uri outputFileUri = FileProvider.getUriForFile(this, getApplicationContext().getPackageName() + ".provider", pdfFile);
        newIntent.setDataAndType(outputFileUri, mimeType);
        newIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        newIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(newIntent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(Document_Download_Service.this, "No handler for this type of file.", Toast.LENGTH_LONG).show();
        }
        stopSelf();
    }


    public void openFile(Context context, File url) throws IOException {
        // Create URI
        File file = url;
        Uri uri = Uri.fromFile(file);

        Intent intent = new Intent(Intent.ACTION_VIEW);
        // Check what kind of file you are trying to open, by comparing the url with extensions.
        // When the if condition is matched, plugin sets the correct intent (mime) type,
        // so Android knew what application to use to open the file
        if (url.toString().contains(".doc") || url.toString().contains(".docx")) {
            // Word document
            intent.setDataAndType(uri, "application/msword");
        } else if (url.toString().contains(".pdf")) {
            // PDF file
            intent.setDataAndType(uri, "application/pdf");
        } else if (url.toString().contains(".ppt") || url.toString().contains(".pptx")) {
            // Powerpoint file
            intent.setDataAndType(uri, "application/vnd.ms-powerpoint");
        } else if (url.toString().contains(".xls") || url.toString().contains(".xlsx")) {
            // Excel file
            intent.setDataAndType(uri, "application/vnd.ms-excel");
        } else if (url.toString().contains(".zip") || url.toString().contains(".rar")) {
            // WAV audio file
            intent.setDataAndType(uri, "application/zip");
        } else if (url.toString().contains(".rtf")) {
            // RTF file
            intent.setDataAndType(uri, "application/rtf");
        } else if (url.toString().contains(".wav") || url.toString().contains(".mp3")) {
            // WAV audio file
            intent.setDataAndType(uri, "audio/x-wav");
        } else if (url.toString().contains(".gif")) {
            // GIF file
            intent.setDataAndType(uri, "image/gif");
        } else if (url.toString().contains(".jpg") || url.toString().contains(".jpeg") || url.toString().contains(".png")) {
            // JPG file
            intent.setDataAndType(uri, "image/jpeg");
        } else if (url.toString().contains(".txt")) {
            // Text file
            intent.setDataAndType(uri, "text/plain");
        } else if (url.toString().contains(".3gp") || url.toString().contains(".mpg") || url.toString().contains(".mpeg") || url.toString().contains(".mpe") || url.toString().contains(".mp4") || url.toString().contains(".avi")) {
            // Video files
            intent.setDataAndType(uri, "video/*");
        } else {
            //if you want you can also define the intent type for any other file

            //additionally use else clause below, to manage other unknown extensions
            //in this case, Android will show all applications installed on the device
            //so you can choose which application to use
            intent.setDataAndType(uri, "*/*");
        }

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    private String fileExt(String url) {
        if (url.indexOf("?") > -1) {
            url = url.substring(0, url.indexOf("?"));
        }
        if (url.lastIndexOf(".") == -1) {
            return null;
        } else {
            String ext = url.substring(url.lastIndexOf(".") + 1);
            if (ext.indexOf("%") > -1) {
                ext = ext.substring(0, ext.indexOf("%"));
            }
            if (ext.indexOf("/") > -1) {
                ext = ext.substring(0, ext.indexOf("/"));
            }
            return ext.toLowerCase();

        }
    }

    private void callDownloadFile() {
        directoryPath = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) + File.separator + "Documents";
        File direct = new File(directoryPath);
        if (!direct.exists()) {
            direct.mkdirs();
        }

        int state = this.getPackageManager().getApplicationEnabledSetting("com.android.providers.downloads");

        if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
                || state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED) {
            Intent dialogIntent = new Intent(this, Document_Download_Manager_Alert.class);
            dialogIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(dialogIntent);
        } else {
            Uri downloadUri = Uri.parse(documentURL);
            DownloadManager.Request request = new DownloadManager.Request(downloadUri);

            request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI | DownloadManager.Request.NETWORK_MOBILE)
                    .setAllowedOverRoaming(false)
                    .setTitle("Documents")
                    .setDescription(getResources().getString(R.string.fileDescription))
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_HIDDEN)
                    .setDestinationInExternalFilesDir(this, "Documents", documentNamewithoutspace)
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);

            id = mgr.enqueue(request);

            IntentFilter intentFilter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
            ContextCompat.registerReceiver(getApplicationContext(), downloadReceiver, intentFilter, null, null, ContextCompat.RECEIVER_NOT_EXPORTED);
        }
    }

    private BroadcastReceiver downloadReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (DownloadManager.ACTION_DOWNLOAD_COMPLETE.equals(intent.getAction())) {
                // Handle the download completion
                long downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
                if (downloadId == id) {
                    // Perform actions when download is complete
                    Toast.makeText(context, "Download completed", Toast.LENGTH_SHORT).show();
                }
            }
        }
    };



    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            if (downloadReceiver != null)
                unregisterReceiver(downloadReceiver);
        } catch (Exception e) {

        }
        stopSelf();

    }




}