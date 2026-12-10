package model;

import util.DateUtil;

public class Notification {

    private String notificationId;
    private String recipient;
    private String message;
    private String timestamp;
    private boolean read;

    public Notification(String notificationId, String recipient,
                        String message) {

        this.notificationId = notificationId;
        this.recipient = recipient;
        this.message = message;
        this.timestamp = DateUtil.now();
        this.read = false;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return read;
    }

    public void markAsRead() {
        this.read = true;
    }

    public void displayNotification() {

        String tag = read ? "      " : "[NEW] ";

        System.out.println(tag + "[" + timestamp + "] " + message);
    }
}
