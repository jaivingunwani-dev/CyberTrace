package util;

import java.util.Scanner;

public class InputHelper {

    // Reads a number from the user.
    // Returns -1 if the input is not a number, so the menu
    // shows "Invalid choice!" instead of crashing.
    public static int readInt(Scanner sc) {

        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
