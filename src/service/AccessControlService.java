package service;

import model.User;

public class AccessControlService {

    // Check whether a user has permission to perform an operation
    public boolean hasPermission(User user, String operation) {

        if (user == null) {
            return false;
        }

        String role = user.getRole();

        // Admin permissions
        if (role.equals("ADMIN")) {

            return true;
        }

        // Investigator permissions
        else if (role.equals("INVESTIGATOR")) {

            if (operation.equals("VIEW_ASSIGNED_CASES")
                    || operation.equals("UPDATE_CASE_STATUS")
                    || operation.equals("MANAGE_SUSPECTS")
                    || operation.equals("MANAGE_EVIDENCE")
                    || operation.equals("VIEW_TIMELINE")
                    || operation.equals("MANAGE_NOTES")
                    || operation.equals("MANAGE_WITNESSES")
                    || operation.equals("MANAGE_CUSTODY")
                    || operation.equals("SEARCH_CASES")
                    || operation.equals("VIEW_MY_TASKS")
                    || operation.equals("UPDATE_TASK")
                    || operation.equals("VIEW_NOTIFICATIONS")) {

                return true;
            }
        }

        // Reporter permissions
        else if (role.equals("REPORTER")) {

            if (operation.equals("REGISTER_COMPLAINT")
                    || operation.equals("VIEW_MY_COMPLAINTS")
                    || operation.equals("TRACK_COMPLAINT")
                    || operation.equals("GIVE_FEEDBACK")
                    || operation.equals("VIEW_NOTIFICATIONS")) {

                return true;
            }
        }

        return false;
    }

    // Display access result
    public void checkAccess(User user, String operation) {

        if (hasPermission(user, operation)) {

            System.out.println("Access Granted!");

        } else {

            System.out.println("Access Denied!");
        }
    }
}
