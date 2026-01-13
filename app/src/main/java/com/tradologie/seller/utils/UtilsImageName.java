package com.tradologie.supplier.utils;

import android.content.Context;
import android.os.Environment;

import com.tradologie.supplier.database.STradoDB;

import java.io.File;

/**
 * Created by designer3 on 3/18/2017.
 */

public class UtilsImageName {
    Context mContext;
    public static String imageFilePath;
    String directoryPath;
    String customerID;
    STradoDB stradoDB;

    public String getFileName(Context context) {
        this.mContext = context;
        stradoDB = new STradoDB(context);
        customerID = stradoDB.getVenderID();
        directoryPath = Environment.getExternalStorageDirectory() + File.separator + "/Android/data/" + mContext.getPackageName() + "/files/Images";
        File direct = new File(directoryPath);
        if (!direct.exists()) {
            direct.mkdirs();
        }
        String timeStamp = String.valueOf(System.currentTimeMillis());
        String imageName = customerID + "_" + timeStamp + ".jpg";
        imageFilePath = (direct.getAbsolutePath()) + "/" + imageName;
        return imageFilePath;
    }
}
