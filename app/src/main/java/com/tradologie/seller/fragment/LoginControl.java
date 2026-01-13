package com.tradologie.supplier.fragment;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.util.Patterns;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.tradologie.supplier.R;
import com.tradologie.supplier.activity.My_Accounts;
import com.tradologie.supplier.activity.UploadStatusDelegate;
import com.tradologie.supplier.database.STradoDB;
import com.tradologie.supplier.localstorage.FileUtils;
import com.tradologie.supplier.pojo.ApiClient;
import com.tradologie.supplier.pojo.GetLoginInterface;
import com.tradologie.supplier.pojo.Result;
import com.tradologie.supplier.utils.CommonUtils;
import com.tradologie.supplier.utils.CustomSwipeRefresh;
import com.tradologie.supplier.utils.DialogUtil;
import com.tradologie.supplier.utils.Permission_Utils;
import com.tradologie.supplier.utils.SessionManager;
import com.tradologie.supplier.utils.Utility;
import com.tradologie.supplier.utils.UtilsImageName;

import net.gotev.uploadservice.data.UploadInfo;
import net.gotev.uploadservice.network.ServerResponse;
import net.gotev.uploadservice.protocols.multipart.MultipartUploadRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.List;

import cz.msebera.android.httpclient.Header;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class LoginControl extends Fragment implements View.OnClickListener {

    String TAG_SUCCESS;
    String TAG_DETAIL;
    int success;

    CustomSwipeRefresh mSwipeRefreshLayout;
    private static final int REQUEST_CAMERA = 1002, REQUEST_CODE_GALLERY_IMAGE = 1003, CAMERA_CAPTURE_PERMISSIONS_REQUEST_CODE = 4001, PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE = 123;
    private String userChoosenTask;
    public String pictureImagePath = "";
    String imageMimeTypes = "";

    private TextView txtSelectFile;
    private TextView noFileSelected;
    private ImageView setBitmaps;
    private EditText f_nameText;
    private EditText emailText;
    private EditText input_Mobile;
    private EditText passwordText;
    private EditText conf_passwordText;
    private Button btnSubmit;

    STradoDB sTradoDB;
    String Token;
    String VenderID;

    Activity activity;

    public static LoginControl newInstance() {
        Bundle args = new Bundle();
        LoginControl fragment = new LoginControl();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState); 
        requireActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        Log.d("LC", "ocCreate");
        sTradoDB = new STradoDB(getActivity());
        Token = sTradoDB.getToken();
        VenderID = sTradoDB.getVenderID();
        activity = getActivity();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_login_control, container, false);

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TAG_SUCCESS = getResources().getString(R.string.tagsuccess);
        TAG_DETAIL = getResources().getString(R.string.tagdetails);

        f_nameText = view.findViewById(R.id.edit_fname);
        emailText = view.findViewById(R.id.edit_email);
        input_Mobile = view.findViewById(R.id.edit_fmobile);
        passwordText = view.findViewById(R.id.edit_createpassword);
        conf_passwordText = view.findViewById(R.id.edit_confpassword);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(this);
        setBitmaps = view.findViewById(R.id.profileImage);
        txtSelectFile = view.findViewById(R.id.txtSelectFile);
        txtSelectFile.setOnClickListener(this);
        noFileSelected = view.findViewById(R.id.noFileSelected);

        mSwipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);

        mSwipeRefreshLayout.setColorSchemeColors(Color.RED, Color.GREEN, Color.BLUE);
        mSwipeRefreshLayout.setOnRefreshListener(this::getSupplier);

        getSupplier();

    }

    public void signup() {
        if (!validate()) {
            return;
        }
        String f_Name = f_nameText.getText().toString().trim();
        String eMail = emailText.getText().toString().trim();
        String password = passwordText.getText().toString().trim();
        String mobileNo = input_Mobile.getText().toString().trim();
        submitData(f_Name, eMail, password, mobileNo);
    }

    private void getSupplier() {
        if (activity != null && isAdded()) {
            if (mSwipeRefreshLayout != null) {
                mSwipeRefreshLayout.setRefreshing(true);
            }
            GetLoginInterface apiInterface = ApiClient.getApiClient().create(GetLoginInterface.class);
            Call<Result> call = apiInterface.savePost(Token, VenderID);
            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(@NonNull Call<Result> call, @NonNull Response<Result> response) {
                    if (response.body() != null) {
                        if (activity != null && isAdded()) {
                            Result result = response.body();
                            if (result.getSuccess() == 1) {
                                String RegistrationStatus = result.getRegistrationStatus();
                                sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);

                                f_nameText.setText(result.getDetail().getVendorName());
                                emailText.setText(result.getDetail().getUserID());
                                input_Mobile.setText(result.getDetail().getMobileNo());
                                passwordText.setText(result.getDetail().getPassword());
                                conf_passwordText.setText(result.getDetail().getPassword());
                                showProfileImage(result.getDetail().getVendorImage());
                            }

                            if (mSwipeRefreshLayout != null && mSwipeRefreshLayout.isRefreshing()) {
                                mSwipeRefreshLayout.setRefreshing(false);
                            }
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Result> call, @NonNull Throwable t) {
                    if (activity != null && isAdded()) {
                        if (mSwipeRefreshLayout != null && mSwipeRefreshLayout.isRefreshing()) {
                            mSwipeRefreshLayout.setRefreshing(false);
                        }
                        Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }


    private void showProfileImage(String vendorImage) {
        Glide.with(requireContext().getApplicationContext()).load(vendorImage).apply(new RequestOptions().diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)).into(setBitmaps);
    }

    private void submitData(String f_Name, String eMail, String password, String mobileNo) {
        if (activity != null && isAdded()) {
            var progressDialog =
                    DialogUtil.getProgressDialog(activity);
            progressDialog.show();

            String uploadUrl = SessionManager.TradoAPI + "SaveLoginControl";
            RequestParams params = new RequestParams();
            AsyncHttpClient client = new AsyncHttpClient(true, 80, 443);
            client.setMaxRetriesAndTimeout(15, 1500);
            client.setTimeout(30000);
            params.put("Token", Token);
            params.put("VendorID", VenderID);
            params.put("VendorName", f_Name);
            params.put("UserID", eMail);
            params.put("Password", password);
            params.put("MobileNo", mobileNo);
            client.post(uploadUrl, params, new JsonHttpResponseHandler() {
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    if (activity != null && isAdded()) {
                        try {
                            success = response.getInt("success");
                            String message = response.getString("message");
                            if (success == Integer.parseInt(getResources().getString(R.string.successvalue))) {
                                messageToast("Saved Successfully");
                                String RegistrationStatus = response.getString("RegistrationStatus");
                                sTradoDB.updateRegistrationStatus(VenderID, RegistrationStatus);

                                My_Accounts.interchangedTab.replaceTab(1);
                            } else {
                                messageToast(message);
                            }
                        } catch (JSONException ignored) {

                        }

                        DialogUtil.hideProgressDialog(progressDialog);
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    if (activity != null && isAdded()) {
                        DialogUtil.hideProgressDialog(progressDialog);
                        Toast.makeText(getActivity(), getResources().getString(R.string.noConnectionmessage), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

    }

    public boolean validate() {
        boolean valid = true;
        String f_name = f_nameText.getText().toString().trim();
        String email = emailText.getText().toString().trim();
        String password = passwordText.getText().toString().trim();
        String conf_password = conf_passwordText.getText().toString().trim();
        String mobile = input_Mobile.getText().toString().trim();


        if (f_name.isEmpty() || f_name.length() < 3) {
            f_nameText.setError("at least 3 characters");
            valid = false;
        } else {
            f_nameText.setError(null);
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailText.setError("enter a valid email address");
            valid = false;
        } else {
            emailText.setError(null);
        }
        if (mobile.isEmpty() || mobile.length() < 10 || !Patterns.PHONE.matcher(mobile).matches()) {
            input_Mobile.setError("enter a valid mobile number");
            valid = false;
        } else {
            input_Mobile.setError(null);
        }
        if (password.isEmpty() || password.length() < 4 || password.length() > 10) {
            passwordText.setError("between 4 and 10 alphanumeric characters");
            valid = false;
        } else {
            passwordText.setError(null);
        }
        if (conf_password.isEmpty() || conf_password.length() < 4 || conf_password.length() > 10 || (!conf_password.equals(password))) {
            conf_passwordText.setError("password not match");
            valid = false;
        } else {
            conf_passwordText.setError(null);
        }

        return valid;
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {
            case PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    if (userChoosenTask.equals(getResources().getString(R.string.capture)))
                        if (Permission_Utils.isExplicitCameraPermissionRequired(activity)) {
                            ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.CAMERA}, CAMERA_CAPTURE_PERMISSIONS_REQUEST_CODE);
                        } else {
                            cameraIntent();
                        }
                    else if (userChoosenTask.equals(getResources().getString(R.string.library)))
                        galleryIntent();
                } else {
                    AlertDialog alert = getAlertDialog();
                    alert.show();
                }
                break;

            case CAMERA_CAPTURE_PERMISSIONS_REQUEST_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    cameraIntent();
                }
                break;


        }
    }

    @NonNull
    private AlertDialog getAlertDialog() {
        AlertDialog.Builder alertBuilder = new AlertDialog.Builder(activity);
        alertBuilder.setCancelable(true);
        alertBuilder.setTitle("Permission Required!");
        alertBuilder.setMessage("External storage permission");
        alertBuilder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE);
            }
        });
        AlertDialog alert = alertBuilder.create();
        return alert;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK && requestCode == REQUEST_CAMERA) {
            new ImageCompression().execute(pictureImagePath);
        } else if (requestCode == REQUEST_CODE_GALLERY_IMAGE && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String[] projection = {MediaStore.Images.Media.DATA};
            Cursor cursor = getActivity().getContentResolver().query(uri, projection, null, null, null);
            cursor.moveToFirst();
            int columnIndex = cursor.getColumnIndex(projection[0]);
            final String picturePath = cursor.getString(columnIndex); // returns null
            cursor.close();
            //copy the selected file of gallery into app's sdcard folder and perform the compression operations on it.
            //And override the original image with the newly resized image.
            getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        CommonUtils.copyFile(picturePath, pictureImagePath);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
            new ImageCompression().execute(pictureImagePath);
        } else {
            pictureImagePath = "";
        }

    }

    private void selectImage() {
        final CharSequence[] items = {getResources().getString(R.string.capture), getResources().getString(R.string.library),
                getResources().getString(R.string.forleaveNohintvalue)};

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(getResources().getString(R.string.addphoto));
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {

                if (items[item].equals(getResources().getString(R.string.capture))) {
                    userChoosenTask = getResources().getString(R.string.capture);
                    if (Permission_Utils.isExplicitExternalPermissionRequired(activity)) {
                        ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE);
                    } else {
                        if (Permission_Utils.isExplicitCameraPermissionRequired(activity)) {
                            // request permissions and handle the result in onRequestPermissionsResult()
                            ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.CAMERA}, CAMERA_CAPTURE_PERMISSIONS_REQUEST_CODE);
                        } else {
                            cameraIntent();
                        }
                    }
                } else if (items[item].equals(getResources().getString(R.string.library))) {
                    userChoosenTask = getResources().getString(R.string.library);
                    boolean result = Utility.checkPermission(activity);
                    if (result)
                        galleryIntent();

                } else if (items[item].equals(getResources().getString(R.string.forleaveNohintvalue))) {
                    dialog.dismiss();
                }
                CommonUtils.hideKeyboard(activity);
            }
        });
        builder.show();
    }

    private void galleryIntent() {
        UtilsImageName utilImg = new UtilsImageName();
        pictureImagePath = utilImg.getFileName(getActivity());
        File imageFile = new File(pictureImagePath);
        Uri imageFileUri = Uri.fromFile(imageFile); // convert path to Uri
        Intent galleryintent = new Intent(
                Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryintent.setType("image/*");
        galleryintent.putExtra(MediaStore.EXTRA_OUTPUT, imageFileUri);   // set the image file name
        startActivityForResult(
                Intent.createChooser(galleryintent, "Select File"),
                REQUEST_CODE_GALLERY_IMAGE);

    }

    private void cameraIntent() {
        UtilsImageName utilImg = new UtilsImageName();
        pictureImagePath = utilImg.getFileName(getActivity());
        File file = new File(pictureImagePath);

        Uri outputFileUri = FileProvider.getUriForFile(getActivity(), getActivity().getPackageName() + ".provider", file);
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        List<ResolveInfo> resInfoList = getActivity().getPackageManager().queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
        for (ResolveInfo resolveInfo : resInfoList) {
            String packageName = resolveInfo.activityInfo.packageName;
            getActivity().grantUriPermission(packageName, outputFileUri, Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        intent.putExtra(MediaStore.EXTRA_OUTPUT, outputFileUri);   // set the image file name
        startActivityForResult(intent, REQUEST_CAMERA);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == txtSelectFile.getId()) {
            selectImage();
        }

        if (v.getId() == btnSubmit.getId()) {
            signup();

        }
    }

    public class ImageCompression extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... strings) {
            if (strings.length == 0 || strings[0] == null)
                return null;
            return CommonUtils.compressImage(strings[0]);
        }

        protected void onPostExecute(String imagePath) {
            onCaptureImageResult(imagePath);
        }
    }

    private void onCaptureImageResult(String imagePath) {
        File imgFile = new File(imagePath);
        if (imgFile.exists()) {
            pictureImagePath = imagePath.substring(imagePath.lastIndexOf("/") + 1, imagePath.length()).trim();
            noFileSelected.setText(pictureImagePath);
            setBitmaps.setImageBitmap(BitmapFactory.decodeFile(new File(imagePath).getAbsolutePath()));
            imageUpload();
        }
    }

    private void imageUpload() {
        if (activity != null && isAdded()) {
            File file = new File(pictureImagePath);
            imageMimeTypes = FileUtils.getMimeType(file);
            String directoryPath = Environment.getExternalStorageDirectory() + File.separator + "Android/data/" + getActivity().getPackageName() + "/files/Images";
            String FullPath = directoryPath + "/" + pictureImagePath;
            if (activity != null && isAdded()) {
                try {
                    new MultipartUploadRequest(getActivity(), SessionManager.TradoAPI + "UploadVendorImage")
                            .addFileToUpload(FullPath, "File") //Adding file
                            .addParameter("ContentType", imageMimeTypes)
                            .addParameter("Extension", ".jpg")
                            .addParameter("VendorID", VenderID)
                            .setMaxRetries(20)
                            .setBearerAuth(new UploadStatusDelegate() {
                                @Override
                                public void onProgress(Context context, UploadInfo uploadInfo) {

                                }

                                @Override
                                public void onError(Context context, UploadInfo uploadInfo, ServerResponse serverResponse, Exception exception) {

                                }

                                @Override
                                public void onCompleted(Context context, UploadInfo uploadInfo, ServerResponse serverResponse) {

                                }

                                @Override
                                public void onCancelled(Context context, UploadInfo uploadInfo) {

                                }
                            }.toString()).startUpload();

                } catch (Exception exc) {
                }
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (activity != null && isAdded()) {
            if (mSwipeRefreshLayout != null && mSwipeRefreshLayout.isRefreshing()) {
                mSwipeRefreshLayout.setRefreshing(false);
            }
        }
    }

    public void messageToast(String message) {
        Context context = getActivity();
        LayoutInflater inflater = getLayoutInflater();
        View customToastroot = inflater.inflate(R.layout.customtoast, null);
        TextView toastMessage = customToastroot.findViewById(R.id.txtToastMessage);
        toastMessage.setText(message);

        Toast customtoast = new Toast(context);
        customtoast.setView(customToastroot);
        customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
        customtoast.setDuration(Toast.LENGTH_SHORT);
        customtoast.show();
    }
}
