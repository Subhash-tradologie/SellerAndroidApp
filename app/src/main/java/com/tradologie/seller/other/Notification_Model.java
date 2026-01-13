package com.tradologie.supplier.other;

import java.io.Serializable;

/**
 * Created by android on 12/05/18.
 */

public class Notification_Model implements Serializable {

        String ContentText;
        String ContentTitle;
        String EndDateTime;
        String ExtType;
        String FCMLogID;
        String ImageUrl;
        String NotificationID;
        String NotificationType;
        String Priority;
        String Source;
        String StartDateTime;
        String UpdatedDate;
        String UserType;

    public Notification_Model(String contentText, String contentTitle, String endDateTime, String extType, String FCMLogID, String imageUrl, String notificationID,
                              String notificationType, String priority, String source, String startDateTime, String updatedDate, String userType) {
        ContentText = contentText;
        ContentTitle = contentTitle;
        EndDateTime = endDateTime;
        ExtType = extType;
        this.FCMLogID = FCMLogID;
        ImageUrl = imageUrl;
        NotificationID = notificationID;
        NotificationType = notificationType;
        Priority = priority;
        Source = source;
        StartDateTime = startDateTime;
        UpdatedDate = updatedDate;
        UserType = userType;
    }

    public String getContentText() {
        return ContentText;
    }

    public String getContentTitle() {
        return ContentTitle;
    }

    public String getEndDateTime() {
        return EndDateTime;
    }

    public String getExtType() {
        return ExtType;
    }

    public String getFCMLogID() {
        return FCMLogID;
    }

    public String getImageUrl() {
        return ImageUrl;
    }

    public String getNotificationID() {
        return NotificationID;
    }

    public String getNotificationType() {
        return NotificationType;
    }

    public String getPriority() {
        return Priority;
    }

    public String getSource() {
        return Source;
    }

    public String getStartDateTime() {
        return StartDateTime;
    }

    public String getUpdatedDate() {
        return UpdatedDate;
    }

    public String getUserType() {
        return UserType;
    }
}
