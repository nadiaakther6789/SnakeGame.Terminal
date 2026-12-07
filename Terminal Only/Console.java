import java.util.Scanner;

class Console {

    private static final Scanner in = new Scanner(System.in);

    static String line() {
        return in.nextLine();
    }

    static String ask(String prompt) {
        System.out.print(prompt);
        return in.nextLine();
    }

    static boolean isBack(String s) {
        return s.trim().equals("0");
    }

    static void waitEnter() {
        System.out.print("Press Enter to go back...");
        in.nextLine();
    }

    static void clear() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }
}
