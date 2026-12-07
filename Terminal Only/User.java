import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Scanner;

class User {
    private String name;
    private String pass;
    private String email;

    User(String name, String pass, String email) {
        this.name = name;
        this.pass = pass;
        this.email = email;
    }
    String getName() { 
        return name; 
    }
    String getEmail() { 
        return email; 
    }

    void save() throws IOException {
        try (FileWriter fw = new FileWriter("users.txt", true)) {
            fw.write(name + "," + pass + "," + email + "\n");
        }
    }
    static boolean usernameExists(String name) throws IOException {
        File file = new File("users.txt");
        if (!file.exists()) 
        return false;

        try (Scanner f = new Scanner(file)) {
            while (f.hasNextLine()) {
                String[] data = f.nextLine().split(",", -1);
                if (data.length >= 1 && data[0].equalsIgnoreCase(name)) {
                    return true;
                }
            }
        }
        return false;
    }
    static User find(String name, String pass)
            throws IOException, GameException {
        File file = new File("users.txt");

        if (file.exists()) {
            try (Scanner f = new Scanner(file)) {
                while (f.hasNextLine()) {
                    String[] data = f.nextLine().split(",", -1);
                    if (data.length == 3 &&
                        data[0].equals(name) &&
                        data[1].equals(pass)) {
                        return new User(data[0], data[1], data[2]);
                    }
                }
            }
        }
        throw new GameException("Invalid username or password!");
    }
    static User findByEmail(String email) throws IOException, GameException {
        File file = new File("users.txt");
        if (file.exists()) {
            try (Scanner f = new Scanner(file)) {
                while (f.hasNextLine()) {
                    String[] data = f.nextLine().split(",", -1);
                    if (data.length == 3 && data[2].equalsIgnoreCase(email)) {
                        return new User(data[0], data[1], data[2]);
                    }
                }
            }
        }
        throw new GameException("No account found with that email.");
    }

    /** @return null if the password is acceptable, otherwise the reason it is not */
    static String checkPassword(String p) {
        if (p == null || p.isEmpty()) return "Password cannot be empty.";
        if (p.length() < 8) return "Password must be at least 8 characters.";
        if (p.contains(",") || p.contains(" ")) return "Password cannot contain commas or spaces.";
        boolean upper = false, lower = false, digit = false, special = false;
        for (char c : p.toCharArray()) {
            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
            else if (Character.isDigit(c)) digit = true;
            else special = true;
        }
        if (!upper)   return "Password needs at least one uppercase letter.";
        if (!lower)   return "Password needs at least one lowercase letter.";
        if (!digit)   return "Password needs at least one number.";
        if (!special) return "Password needs at least one special character (e.g. @ # $ !).";
        return null;
    }

    static boolean emailExists(String email) throws IOException {
        File file = new File("users.txt");
        if (!file.exists()) return false;

        try (Scanner f = new Scanner(file)) {
            while (f.hasNextLine()) {
                String[] data = f.nextLine().split(",", -1);
                if (data.length == 3 && data[2].equalsIgnoreCase(email)) {
                    return true;
                }
            }
        }
        return false;
    }

    void updatePassword(String newPass) throws IOException {
        File original = new File("users.txt");
        if (!original.exists()) throw new IOException("No users file found.");
        File temp = new File("users_temp.txt");

        try (Scanner f = new Scanner(original);
             FileWriter fw = new FileWriter(temp)) {
            while (f.hasNextLine()) {
                String[] data = f.nextLine().split(",", -1);
                if (data.length == 3 && data[0].equals(name)) {
                    data[1] = newPass;
                }
                fw.write(String.join(",", data) + "\n");
            }
        }

        Files.move(temp.toPath(), original.toPath(), StandardCopyOption.REPLACE_EXISTING);
        pass = newPass;
    }
}
