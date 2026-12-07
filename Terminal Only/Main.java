public class Main {
    public static void main(String[] args) {
        while (true) {
            User player = Login.loginMenu();
            boolean quit = new MainMenu(player).run();
            if (quit) {
                System.out.println("Goodbye!");
                break;
            }
        }
    }
}
