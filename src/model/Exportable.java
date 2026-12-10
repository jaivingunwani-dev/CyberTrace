package model;

// Implemented by classes whose data can be exported to a CSV file
public interface Exportable {

    String toCsvLine();

    // Wraps text in quotes so commas inside it do not break the CSV
    static String clean(String text) {

        if (text == null) {
            return "";
        }

        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
