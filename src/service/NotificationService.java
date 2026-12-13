package service;

import model.*;
import java.util.ArrayList;

public class NotificationService {

    private ArrayList<Notification> notifications;
    private int notificationCount;

    private AccessControlService accessService;

    // Constructor
    public NotificationService() {

        notifications = new ArrayList<>();
        notificationCount = 100;

        accessService = new AccessControlService();
    }

    // Called by the other services. No permission check because
    // it is not triggered by a menu option.
    public void send(String recipient, String message) {

        notificationCount++;

        String notificationId = "N" + notificationCount;

        notifications.add(new Notification(
                notificationId, recipient, message
        ));
    }

    // View all notifications of the logged in user
    public void viewMyNotifications(User user) {

        if (!accessService.hasPermission(user, "VIEW_NOTIFICATIONS")) {
            System.out.println("Access Denied!");
            return;
        }

        boolean found = false;

        System.out.println("\n===== MY NOTIFICATIONS =====");

        for (Notification n : notifications) {

            if (n.getRecipient().equals(user.getUsername())) {
                n.displayNotification();
                found = true;
            }
        }

        if (!found) {
            System.out.println("You have no notifications.");
        }
    }

    // Mark every notification of the user as read
    public void markAllRead(User user) {

        if (!accessService.hasPermission(user, "VIEW_NOTIFICATIONS")) {
            System.out.println("Access Denied!");
            return;
        }

        for (Notification n : notifications) {

            if (n.getRecipient().equals(user.getUsername())) {
                n.markAsRead();
            }
        }

        System.out.println("All notifications marked as read.");
    }

    public int countUnread(String username) {

        int count = 0;

        for (Notification n : notifications) {

            if (n.getRecipient().equals(username) && !n.isRead()) {
                count++;
            }
        }

        return count;
    }

    // Shown at the top of every dashboard
    public void showUnreadNotice(String username) {

        int unread = countUnread(username);

        if (unread > 0) {
            System.out.println("You have " + unread
                    + " unread notification(s).");
        }
    }
}
