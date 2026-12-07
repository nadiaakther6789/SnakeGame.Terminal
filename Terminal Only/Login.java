import java.io.IOException;

class Login {

    static User loginMenu() {
        while (true) {
            System.out.println();
            System.out.println("+==========================+");
            System.out.println("|       SNAKE GAME         |");
            System.out.println("+==========================+");
            System.out.println("|  1. Login                |");
            System.out.println("|  2. Sign Up              |");
            System.out.println("|  3. Play as Guest        |");
            System.out.println("|  4. Quit                 |");
            System.out.println("+==========================+");
            String choice = Console.ask("Choice: ").trim();

            try {
                switch (choice) {
                    case "1":
                        User user = login();
                        if (user != null) return user;
                        break;
                    case "2":
                        register();
                        break;
                    case "3":
                        System.out.println("Playing as Guest!");
                        return new GuestUser();
                    case "4":
                        System.out.println("Goodbye!");
                        System.exit(0);
                        break;
                    default:
                        System.out.println("Choose 1, 2, 3 or 4.");
                }
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static User login() throws IOException {
        while (true) {
            System.out.println("\n===== LOGIN =====");
            System.out.println("1. Enter Username & Password");
            System.out.println("2. Forgot Password");
            System.out.println("0. Back");
            String choice = Console.ask("Choice: ").trim();

            if (choice.equals("1")) {
                System.out.println("(type 0 at any prompt to go back)");
                String name = Console.ask("Username: ").trim();
                if (Console.isBack(name)) continue;

                String pass = Console.ask("Password: ");
                if (Console.isBack(pass)) continue;

                try {
                    User user = User.find(name, pass);
                    System.out.println("Welcome, " + user.getName() + "!");
                    return user;
                } catch (GameException e) {
                    System.out.println(e.getMessage());
                }
            } else if (choice.equals("2")) {
                forgotPassword();
            } else if (Console.isBack(choice) || choice.equals("3")) {
                return null;
            } else {
                System.out.println("Choose 1, 2 or 0.");
            }
        }
    }

    private static void register() throws IOException {
        System.out.println("\n===== SIGN UP =====   (type 0 at any prompt to go back)");
        String name = Console.ask("Choose username: ").trim();
        if (Console.isBack(name)) return;
        if (name.isEmpty() || name.contains(",")) {
            System.out.println("Username cannot be empty or contain commas.");
            return;
        }

        if (User.usernameExists(name)) {
            System.out.println("That username is already taken.");
            return;
        }

        String email = Console.ask("Email: ").trim();
        if (Console.isBack(email)) return;
        if (!email.contains("@") || email.contains(",")) {
            System.out.println("Enter a valid email address.");
            return;
        }

        if (User.emailExists(email)) {
            System.out.println("That email is already registered.");
            return;
        }

        System.out.println("(Password rules: at least 8 characters, with uppercase, lowercase, number and special character.)");
        String pass = Console.ask("Password: ");
        if (Console.isBack(pass)) return;
        String problem = User.checkPassword(pass);
        if (problem != null) {
            System.out.println(problem);
            return;
        }

        new User(name, pass, email).save();
        System.out.println("Sign up successful! You can now log in.");
    }

    private static void forgotPassword() throws IOException {
        System.out.println("\n===== FORGOT PASSWORD =====   (type 0 at any prompt to go back)");
        String email = Console.ask("Registered email: ").trim();
        if (Console.isBack(email)) return;

        User user;
        try {
            user = User.findByEmail(email);
        } catch (GameException e) {
            System.out.println(e.getMessage());
            return;
        }
        // OTP (6 digit)
        int otp = 100000 + (int) (Math.random() * 900000);
        System.out.println("A 6-digit OTP has been sent to " + user.getEmail() + ".");
        System.out.println("[DEMO MODE - no real email is sent. Your OTP: " + otp + "]");

        boolean verified = false;
        for (int tries = 1; tries <= 3 && !verified; tries++) {
            String entered = Console.ask("Enter OTP: ").trim();
            if (Console.isBack(entered)) return;
            if (entered.equals(String.valueOf(otp))) {
                verified = true;
            } else if (tries < 3) {
                System.out.println("Incorrect OTP. Try again (" + (3 - tries) + " left).");
            }
        }
        if (!verified) {
            System.out.println("Too many wrong attempts. Please start again.");
            return;
        }

        System.out.println("(Password rules: at least 8 characters, with uppercase, lowercase, number and special character.)");
        String newPass = Console.ask("New password: ");
        if (Console.isBack(newPass)) return;
        String problem = User.checkPassword(newPass);
        if (problem != null) {
            System.out.println(problem);
            return;
        }

        user.updatePassword(newPass);
        System.out.println("Password reset successful. Please log in.");
    }
}
