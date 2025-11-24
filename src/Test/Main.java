package Test;

import java.util.*;
import java.io.*;

public class Main {

    private static int readIntRange(Scanner sc, String message, int min, int max) {
        int value;

        while (true) {
            System.out.print(message);

            try {
                value = Integer.parseInt(sc.nextLine());

                if (value >= min && value <= max) {
                    return value;
                } else {
                    System.out.println("❌ Value must be between " + min + " and " + max + ".");
                }

            } catch (Exception e) {
                System.out.println("❌ Invalid number! Try again.");
            }
        }
    }

    public static void main(String[] args) {
        try {

            Scanner sc = new Scanner(System.in);

            // Default constraints
            Config config = Config.getInstance();


            List<Participant> surveyParticipants = new ArrayList<>();
            TeamBuilder builder = null;
            String csvPath = null;

            int choice = -1;

            while (choice != 3) {

                System.out.println("\n===== USER MENU =====");
                System.out.println("1. Complete Survey");
                System.out.println("2. Upload CSV & Form Teams");
                System.out.println("3. Exit");
                System.out.print("Enter choice: ");

                try { choice = Integer.parseInt(sc.nextLine()); }
                catch (Exception e) { choice = -1; }

                // -----------------------------------------------------
                // 1. SURVEY – THREAD HANDLING
                // -----------------------------------------------------
                if (choice == 1) {

                    SurveyTask task = new SurveyTask(surveyParticipants);
                    Thread surveyThread = new Thread(task);

                    surveyThread.start();
                    surveyThread.join(); // REMOVE if you want full concurrency

                    System.out.println("Survey saved! Total participants: "
                            + surveyParticipants.size());
                }

                // -----------------------------------------------------
                // 2. CSV + TEAM BUILDER MENU
                // -----------------------------------------------------
                else if (choice == 2) {

                    System.out.print("Enter CSV path (or leave empty): ");
                    String in = sc.nextLine();

                    if (!in.trim().isEmpty())
                        csvPath = in;   //csv path is saved

                    else if (csvPath == null) {
                        System.out.println("No previous CSV path found!");
                        continue;
                    }

                    int sub = -1;

                    // Submenu loop
                    while (sub != 5) {
                        System.out.println("\n== TEAM BUILDER MENU ==");
                        System.out.println("1. Set Constraints");
                        System.out.println("2. Form Teams");
                        System.out.println("3. View Teams");
                        System.out.println("4. Export to CSV");
                        System.out.println("5. Back");
                        System.out.print("Enter: ");

                        try { sub = Integer.parseInt(sc.nextLine()); }
                        catch (Exception e) { sub = -1; }

                        // ------------- SET CONSTRAINTS -------------------
                        if (sub == 1) {

                            // TEAM SIZE: 2–12
                            config.teamSize = readIntRange(sc,
                                    "Team size (2–12): ",
                                    2, 12);

                            // GAME CAP: 1–teamSize
                            config.gameCap = readIntRange(sc,
                                    "Game Cap (1–" + config.teamSize + "): ",
                                    1, config.teamSize);

                            // MIN ROLES: 1–5
                            config.minRoles = readIntRange(sc,
                                    "Min Roles (1–5): ",
                                    1, 5);

                            // MIN LEADERS: 0–5
                            config.minLeaders = readIntRange(sc,
                                    "Min Leaders (0–5): ",
                                    0, 5);

                            // MAX LEADERS: must be ≥ minLeaders and ≤ 5
                            config.maxLeaders = readIntRange(sc,
                                    "Max Leaders (" + config.minLeaders + "–5): ",
                                    config.minLeaders, 5);

                            // MIN THINKERS: 0–5
                            config.minThinkers = readIntRange(sc,
                                    "Min Thinkers (0–5): ",
                                    0, 5);

                            // MAX THINKERS: must be ≥ minThinkers and ≤ 5
                            config.maxThinkers = readIntRange(sc,
                                    "Max Thinkers (" + config.minThinkers + "–5): ",
                                    config.minThinkers, 5);
                        }


                        // ------------- FORM TEAMS (THREAD) ---------------
                        else if (sub == 2) {

                            builder = new TeamBuilder(
                                    config.teamSize,
                                    config.gameCap,
                                    config.minRoles,
                                    config.minLeaders,
                                    config.maxLeaders,
                                    config.minThinkers,
                                    config.maxThinkers
                            );

                            // -------------------------------
                            // CSV PATH ERROR HANDLING HERE
                            // -------------------------------
                            try {
                                builder.loadParticipants(csvPath);

                                // Add survey participants too
                                for (Participant p : surveyParticipants)
                                    builder.addParticipant(p);

                                // SAVE combined CSV — also needs protection
                                try {
                                    builder.saveCombinedCSV("combined_participants.csv");
                                    System.out.println("✔ Combined CSV saved as combined_participants.csv");
                                } catch (Exception e) {
                                    System.out.println("❌ Error saving combined CSV: " + e.getMessage());
                                    System.out.println("Returning to Team Builder Menu...");
                                    continue;   // go back to submenu safely
                                }

                            } catch (Exception e) {
                                System.out.println("❌ Error loading CSV file!");
                                System.out.println("Reason: " + e.getMessage());
                                System.out.println("Please check the file path and try again.");
                                continue;   // return to TEAM BUILDER MENU, not crash
                            }


                            // Update global average skill
                            int totalSkill = 0;
                            for (Participant p : builder.participants)
                                totalSkill += p.skillLevel;

                            builder.globalAvgSkill =
                                    (double) totalSkill / builder.participants.size();

                            // Run builder thread
                            TeamBuilderTask task = new TeamBuilderTask(builder);
                            Thread teamThread = new Thread(task);

                            teamThread.start();
                            teamThread.join();  // REMOVE for async/non-blocking

                            System.out.println("✔ Teams formed!");
                        }

                        // ------------- VIEW TEAMS -------------------------
                        else if (sub == 3) {
                            if (builder != null) {
                                builder.displayResults();

                                int totalTeams = builder.teams.size();
                                int balancedTeams = builder.getBalancedTeamCount();
                                double percent = (balancedTeams * 100.0) / totalTeams;

                                System.out.println("\n===== TEAM BALANCE SUMMARY =====");
                                System.out.println("Total Teams        : " + totalTeams);
                                System.out.println("Balanced Teams     : " + balancedTeams);
                                System.out.printf("Percentage Balanced: %.2f%%\n", percent);
                                System.out.println("================================\n");

                            } else {
                                System.out.println("No teams formed yet!");
                            }

                        }

                        // ------------- EXPORT TEAMS -----------------------
                        else if (sub == 4) {
                            if (builder != null) {
                                builder.saveTeams("formed_teams.csv");
                                System.out.println("✔ Teams exported!");
                            } else {
                                System.out.println("Nothing to export!");
                            }
                        }

                        else if (sub == 5) {
                            break; // return to main menu
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Application error:");
            e.printStackTrace();
        }
    }
}

