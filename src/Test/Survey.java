package Test;

//import Participant;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

class Survey {
    private static final List<String> VALID_ROLES = Arrays.asList(
            "Defender", "Supporter", "Coordinator", "Strategist", "Attacker"
    );

    public static Participant conductSurvey(Scanner sc) {
        System.out.println("=== TeamMate Survey ===");

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        System.out.print("Enter Preferred Game: ");
        String game = sc.nextLine();

        int skillLevel = -1;
        while (skillLevel < 1 || skillLevel > 10) {
            System.out.print("Enter Skill Level (1–10): ");
            try {
                skillLevel = Integer.parseInt(sc.nextLine().trim());
            } catch (Exception ignored) {}
        }

        String role = "";
        while (true) {
            System.out.println("\nChoose Preferred Role:");
            for (String r : VALID_ROLES) System.out.println("- " + r);

            role = sc.nextLine().trim();
            if (VALID_ROLES.contains(role)) break;
            System.out.println("Invalid role!");
        }

        String[] questions = {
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
                try {
                    ans = Integer.parseInt(sc.nextLine().trim());
                } catch (Exception ignored) {}
            }
            total += ans;
        }

        int scaledScore = total * 4;

        return new Participant(
                UUID.randomUUID().toString(),
                name, email, game, skillLevel, role, scaledScore
        );
    }
}
