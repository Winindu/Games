package Test;

import java.util.*;
import java.io.*;
import java.util.logging.*;


public class Main {

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    static {
        try {
            LogManager.getLogManager().reset();

            // Create a file handler
            FileHandler fileHandler = new FileHandler("app.log", false);// set this to Falsee, if u want to overwrite app.log
            // "true" = append to log file instead of overwriting

            fileHandler.setLevel(Level.ALL);
            fileHandler.setFormatter(new SimpleFormatter());  // readable text format

            Logger rootLogger = Logger.getLogger("");
            rootLogger.setLevel(Level.ALL);
            rootLogger.addHandler(fileHandler);   // send all logs to file

            logger.setUseParentHandlers(true);
            logger.setLevel(Level.ALL);

        } catch (IOException e) {
            System.err.println("Failed to set up logger file handler");
            e.printStackTrace();
        }
    }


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
            logger.info("Application started.");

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

                try { choice = Integer.parseInt(sc.nextLine());
                    logger.info("User selected main menu option: " + choice);
                }
                catch (Exception e) { choice = -1;
                    logger.warning("Invalid input for main menu; resetting choice to -1");
                }

                // -----------------------------------------------------
                // 1. SURVEY – THREAD HANDLING
                // -----------------------------------------------------
                if (choice == 1) {
                    logger.info("Starting survey thread.");

                    SurveyTask task = new SurveyTask(surveyParticipants);
                    Thread surveyThread = new Thread(task);

                    surveyThread.start();
                    surveyThread.join(); // REMOVE if you want full concurrency
                    logger.info("Survey thread finished. Total participants: " + surveyParticipants.size());

                    System.out.println("Survey saved! Total participants: "
                            + surveyParticipants.size());
                }

                // -----------------------------------------------------
                // 2. CSV + TEAM BUILDER MENU
                // -----------------------------------------------------
                else if (choice == 2) {

                    System.out.print("Enter CSV path (or leave empty): ");
                    String in = sc.nextLine();
//                    logger.info("CSV path entered: " + csvPath);


                    if (!in.trim().isEmpty()){
                        csvPath = in;
                        logger.info("CSV path: " + csvPath);
                    }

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

                        try { sub = Integer.parseInt(sc.nextLine());
                            logger.info("User selected Team Builder option: " + sub);
                        }
                        catch (Exception e) { sub = -1;
                            logger.warning("Invalid input for main menu; resetting choice to -1");
                        }

                        // ------------- SET CONSTRAINTS -------------------
                        if (sub == 1) {

                            // TEAM SIZE: 2–12
                            config.teamSize = readIntRange(sc,
                                    "Team size (2–12): ",
                                    2, 12);
                            logger.info("Team size set to: " + config.teamSize);

                            // GAME CAP: 1–teamSize
                            config.gameCap = readIntRange(sc,
                                    "Game Cap (1–" + config.teamSize + "): ",
                                    1, config.teamSize);
                            logger.info("Game cap set to: " + config.gameCap);

                            // MIN ROLES: 1–5
                            config.minRoles = readIntRange(sc,
                                    "Min Roles (1–5): ",
                                    1, 5);
                            logger.info("Min roles set to: " + config.minRoles);

                            // MIN LEADERS: 0–5
                            config.minLeaders = readIntRange(sc,
                                    "Min Leaders (0–5): ",
                                    0, 5);
                            logger.info("Min leaders set to: " + config.minLeaders);

                            // MAX LEADERS: must be ≥ minLeaders and ≤ 5
                            config.maxLeaders = readIntRange(sc,
                                    "Max Leaders (" + config.minLeaders + "–5): ",
                                    config.minLeaders, 5);
                            logger.info("Max leaders set to: " + config.maxLeaders);

                            // MIN THINKERS: 0–5
                            config.minThinkers = readIntRange(sc,
                                    "Min Thinkers (0–5): ",
                                    0, 5);
                            logger.info("Min thinkers set to: " + config.minThinkers);

                            // MAX THINKERS: must be ≥ minThinkers and ≤ 5
                            config.maxThinkers = readIntRange(sc,
                                    "Max Thinkers (" + config.minThinkers + "–5): ",
                                    config.minThinkers, 5);
                            logger.info("Max thinkers set to: " + config.maxThinkers);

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
                                logger.info("TeamBuilder created with constraints.");
                                builder.loadParticipants(csvPath);
//                                logger.info("Loading participants from CSV: " + csvPath);


                                // Add survey participants too
                                for (Participant p : surveyParticipants)
                                    builder.addParticipant(p);

                                // SAVE combined CSV — also needs protection
                                try {
                                    logger.info("Saving combined CSV to combined_participants.csv");
                                    builder.saveCombinedCSV("combined_participants.csv");
                                    System.out.println("✔ Combined CSV saved as combined_participants.csv");
                                } catch (Exception e) {
                                    logger.log(Level.SEVERE, "Failed to save combined CSV", e);
                                    System.out.println("❌ Error saving combined CSV: " + e.getMessage());
                                    System.out.println("Returning to Team Builder Menu...");
                                    continue;   // go back to submenu safely
                                }

                            } catch (Exception e) {
                                logger.log(Level.SEVERE, "Error loading CSV file", e);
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
                            logger.info("Global average skill calculated: " + builder.globalAvgSkill);


                            // Run builder thread
                            logger.info("Starting TeamBuilder thread.");

                            TeamBuilderTask task = new TeamBuilderTask(builder);
                            Thread teamThread = new Thread(task);

                            teamThread.start();
                            teamThread.join();  // REMOVE for async/non-blocking
                            logger.info("TeamBuilder thread finished. Teams formed: " + builder.teams.size());

                            System.out.println("✔ Teams formed!");
                        }

                        // ------------- VIEW TEAMS -------------------------
                        else if (sub == 3) {
                            if (builder != null) {
                                logger.info("Displaying teams.");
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
                                logger.warning("Attempted to view teams before forming any.");
                                System.out.println("No teams formed yet!");
                            }

                        }

                        // ------------- EXPORT TEAMS -----------------------
                        else if (sub == 4) {
                            if (builder != null) {
                                logger.info("Saving teams to formed_teams.csv");
                                builder.saveTeams("formed_teams.csv");
                                System.out.println("✔ Teams exported!");
                            } else {
                                logger.warning("Attempted to export teams before forming any.");
                                System.out.println("Nothing to export!");
                            }
                        }

                        else if (sub == 5) {
                            logger.info("Returning to main menu.");
                            break; // return to main menu
                        }
                    }
                }
            }
            logger.info("User chose to exit the application.");


        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unhandled application error", e);
            System.out.println("Application error! Please check logs.");
        }
    }
}

