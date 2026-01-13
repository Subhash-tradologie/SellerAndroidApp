package com.tradologie.supplier.utils;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnCancelListener;
import android.content.DialogInterface.OnClickListener;
import android.content.Intent;
import android.content.IntentFilter;

import com.tradologie.supplier.R;


public class DialogUtil {

    private static AlertDialog alertDialog;

    public static void showAlert(Context context, String message,
                                 final Runnable handler) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(context);
        dialog.setCancelable(false);
        dialog.setTitle(context.getString(R.string.app_name));
        dialog.setMessage(message);
        dialog.setPositiveButton("OK", new OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (handler != null) {
                    handler.run();
                }
            }
        });


        dialog.setOnCancelListener(new OnCancelListener() {

            @Override
            public void onCancel(DialogInterface arg0) {
//                if (handler != null) {
//                    handler.run();
//                }

            }
        });
        dialog.show();
    }



    public static void showAlertWithAlertMessage(Context context, String alertMessage, String message,
                                                 final Runnable handler) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(context);
        dialog.setCancelable(false);
        dialog.setTitle(alertMessage);
        dialog.setMessage(message);
        dialog.setPositiveButton("OK", new OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (handler != null) {
                    handler.run();
                }
            }
        });


        dialog.setOnCancelListener(new OnCancelListener() {

            @Override
            public void onCancel(DialogInterface arg0) {
//                if (handler != null) {
//                    handler.run();
//                }

            }
        });
        dialog.show();
    }


    public static void showAlertWithOkAndCancelButton(Context context, String message,
                                                      final Runnable handlerOk, final Runnable handlerCanel) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(context);
        dialog.setTitle(context.getString(R.string.app_name));
        dialog.setCancelable(false);
        dialog.setMessage(message);
        dialog.setPositiveButton("Cancel", new OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (handlerOk != null) {
                    handlerOk.run();
                }

            }
        });
        dialog.setNegativeButton("OK", new OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();

                if (handlerCanel != null) {
                    handlerCanel.run();
                }
            }
        });

        dialog.setOnCancelListener(new OnCancelListener() {

            @Override
            public void onCancel(DialogInterface arg0) {
//                if (handler != null) {
//                    handler.run();
//                }

            }
        });
        dialog.show();
    }



   /* public static void showAlertWithSigninAndNotnowButton(Context context, String alertMessage, String message,
                                                          final Runnable handlerOk, final Runnable handlerCanel) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(context, R.style.StackedAlertDialogStyle);
        dialog.setTitle(alertMessage);
        dialog.setCancelable(false);
        dialog.setMessage(message);
        dialog.setPositiveButton(context.getString(R.string.notnow), new OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (handlerOk != null) {
                    handlerOk.run();
                }
            }
        });
        dialog.setNegativeButton(context.getString(R.string.signin), new OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (handlerCanel != null) {
                    handlerCanel.run();
                }
            }
        });

        dialog.setOnCancelListener(new OnCancelListener() {

            @Override
            public void onCancel(DialogInterface arg0) {
//                if (handler != null) {
//                    handler.run();
//                }

            }
        });
        dialog.show();
    }
*/
    public static ProgressDialog getProgressDialog(Context context) {
        ProgressDialog dialog = new ProgressDialog(context);
        dialog.setMessage("Please Wait");
        dialog.setCancelable(false);
        return dialog;
    }

    public final static void hideProgressDialog(ProgressDialog dialog) {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
            dialog = null;
        }
    }

    public static ProgressDialog getProgressDialogSignIn(Context context) {
        ProgressDialog dialog = new ProgressDialog(context);
        dialog.setMessage(context.getString(R.string.signing_in));
        dialog.setCancelable(false);
        return dialog;
    }

    public static void unregisterTimeChangeBrodcast(Context context, BroadcastReceiver broadcastreceiver) {
        if (broadcastreceiver != null)
            context.unregisterReceiver(broadcastreceiver);
    }

    public static void sendTimeChangeBroadcast(Context context, BroadcastReceiver broadcastreceiver) {
        context.registerReceiver(broadcastreceiver, new IntentFilter(Intent.ACTION_TIME_TICK));

    }
}
