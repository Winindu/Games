package Test;

import java.util.List;
import java.util.Arrays;
import java.util.Scanner;

public class ConsoleSurvey extends SurveyTemplate {

    private Scanner sc;
    private static final List<String> VALID_ROLES = Arrays.asList(
            "Defender", "Supporter", "Coordinator", "Strategist", "Attacker"
    );

    public ConsoleSurvey(Scanner sc) {
        this.sc = sc;
    }

//    protected String askName() {
//        System.out.print("Enter Name: ");
//        return sc.nextLine();
//    }
    protected String askName() {
        while (true) {
            System.out.print("Enter Name: ");
            String name = sc.nextLine().trim();

            if (!name.isEmpty()) {
                return name;
            }

            System.out.println("Name cannot be empty! Please try again.");
        }
    }


    protected String askEmail() {
        while (true) {
            System.out.print("Enter Email: ");
            String email = sc.nextLine().trim();

            // Simple validation: must contain '@' and '.'
            if (email.contains("@") && email.contains(".") && email.indexOf('@') < email.lastIndexOf('.')) {
                return email;
            }

            System.out.println("Invalid email format! Please try again.");
        }
    }

//    protected String askEmail() {
//        System.out.print("Enter Email: ");
//        return sc.nextLine();
//    }

    protected String askGame() {
        System.out.print("Enter Preferred Game: ");
        return sc.nextLine();
    }

    protected int askSkill() {
        int skill = -1;
        while (skill < 1 || skill > 10) {
            System.out.print("Enter Skill Level (1–10): ");
            try { skill = Integer.parseInt(sc.nextLine()); }
            catch (Exception ignored) {}
        }
        return skill;
    }

    protected String askRole() {
        while (true) {
            System.out.println("\nChoose Preferred Role:");
            for (String r : VALID_ROLES) System.out.println("- " + r);

            String role = sc.nextLine().trim();
            if (VALID_ROLES.contains(role)) return role;

            System.out.println("Invalid role!");
        }
    }

    protected int askPersonalityScore() {
        String[] q = {
                "I enjoy taking the lead.",
                "I prefer analyzing situations.",
                "I work well with others.",
                "I stay calm under pressure.",
                "I like quick decision-making."
        };

        int total = 0;
        for (int i = 0; i < 5; i++) {
            int ans = 0;
            while (ans < 1 || ans > 5) {
                System.out.print("Q" + (i + 1) + ": ");
                try { ans = Integer.parseInt(sc.nextLine()); }
                catch (Exception ignored) {}
            }
            total += ans;
        }

        return total * 4; // matches original logic
    }
}
