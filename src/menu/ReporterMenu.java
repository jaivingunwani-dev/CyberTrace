package menu;

import model.User;
import service.FeedbackService;
import util.InputHelper;
import java.util.Scanner;

// Menus that only the Reporter uses
public class ReporterMenu {

    // ================= GIVE FEEDBACK =================
    public static void giveFeedback(Scanner sc, User user,
                                    FeedbackService feedbackService) {

        System.out.println("\n===== GIVE FEEDBACK =====");

        System.out.print("Enter Case ID: ");
        String caseId = sc.nextLine();

        System.out.print("Enter Rating (1 to 5): ");
        int rating = InputHelper.readInt(sc);

        System.out.print("Enter Comment: ");
        String comment = sc.nextLine();

        feedbackService.giveFeedback(user, caseId, rating, comment);
    }
}
