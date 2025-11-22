package AllInOne2;

//package AllInOne;

import java.io.*;
import java.util.*;


class Participant {
    String id;
    String name;
    String email;
    String game;
    int skillLevel;
    String role;
    int personalityScore;
    String personalityType;

    public Participant(String id, String name, String email, String game,
                       int skillLevel, String role, int personalityScore) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.game = game;
        this.skillLevel = skillLevel;
        this.role = role;
        this.personalityScore = personalityScore;
        this.personalityType = calculatePersonalityType(personalityScore);
    }

    private String calculatePersonalityType(int score) {
        if (score >= 90 && score <= 100) return "Leader";
        else if (score >= 70 && score <= 89) return "Balanced";
        else if (score >= 50 && score <= 69) return "Thinker";
        else return "Unknown";
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s, %s, Skill:%d, %s",
                name, id, game, role, skillLevel, personalityType);
    }
}


// Team class - represents a formed team
class Team {
    int teamId;
    List<Participant> members;
    Map<String, Integer> gameCount;
    Set<String> roles;
    Map<String, Integer> personalityCount;
    double avgSkill;

    public Team(int teamId) {
        this.teamId = teamId;
        this.members = new ArrayList<>();
        this.gameCount = new HashMap<>();
        this.roles = new HashSet<>();
        this.personalityCount = new HashMap<>();
        this.personalityCount.put("Leader", 0);
        this.personalityCount.put("Thinker", 0);
        this.personalityCount.put("Balanced", 0);
        this.personalityCount.put("Unknown", 0);

        this.avgSkill = 0.0;
    }

    public void addMember(Participant p) {
        members.add(p);
        gameCount.put(p.game, gameCount.getOrDefault(p.game, 0) + 1);
        roles.add(p.role);
        personalityCount.put(p.personalityType,
                personalityCount.get(p.personalityType) + 1);
        updateAvgSkill();
    }

    public void removeMember(Participant p) {
        members.remove(p);
        gameCount.put(p.game, gameCount.getOrDefault(p.game, 0) - 1);
        if (gameCount.get(p.game) <= 0) {
            gameCount.remove(p.game);
        }
        personalityCount.put(p.personalityType,
                personalityCount.get(p.personalityType) - 1);

        // Recalculate roles
        roles.clear();
        for (Participant m : members) {
            roles.add(m.role);
        }
        updateAvgSkill();
    }

    private void updateAvgSkill() {
        if (members.isEmpty()) {
            avgSkill = 0.0;
            return;
        }
        int total = 0;
        for (Participant p : members) {
            total += p.skillLevel;
        }
        avgSkill = (double) total / members.size();
    }

    public int getGameCount(String game) {
        return gameCount.getOrDefault(game, 0);
    }

    public boolean isFull(int teamSize) {
        return members.size() >= teamSize;
    }

    public int size() {
        return members.size();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== Team ").append(teamId).append(" ===\n");
        sb.append("Members: ").append(members.size()).append("\n");
        sb.append("Avg Skill: ").append(String.format("%.2f", avgSkill)).append("\n");
        sb.append("Roles: ").append(roles).append("\n");
        sb.append("Personalities: Leader=").append(personalityCount.get("Leader"))
                .append(", Thinker=").append(personalityCount.get("Thinker"))
                .append(", Balanced=").append(personalityCount.get("Balanced")).append("\n");
        sb.append("Games: ").append(gameCount).append("\n");
        sb.append("Players:\n");
        for (Participant p : members) {
            sb.append("  - ").append(p).append("\n");
        }
        return sb.toString();
    }
}

class Survey {

    // Allowed roles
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

        // ------------------------------
        // Validate Skill Level (1–10)
        // ------------------------------
        int skillLevel = -1;
        while (skillLevel < 1 || skillLevel > 10) {
            System.out.print("Enter Skill Level (1–10): ");
            try {
                skillLevel = Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                skillLevel = -1;
            }
            if (skillLevel < 1 || skillLevel > 10) {
                System.out.println("Invalid! Skill Level must be between 1 and 10.");
            }
        }

        // ------------------------------
        // Validate Preferred Role
        // ------------------------------
        String role = "";
        while (true) {
            System.out.println("\nChoose Preferred Role:");
            for (String r : VALID_ROLES) System.out.println("- " + r);

            System.out.print("Enter role exactly as above: ");
            role = sc.nextLine().trim();

            if (VALID_ROLES.contains(role)) break;

            System.out.println("Invalid role! Choose one from the given list.");
        }

        // ------------------------------
        // Personality 5 Questions
        // ------------------------------
        System.out.println("\nAnswer each question from 1 (Strongly Disagree) to 5 (Strongly Agree)");

        String[] questions = {
                "I enjoy taking the lead and guiding others during group activities.",
                "I prefer analyzing situations and coming up with strategic solutions.",
                "I work well with others and enjoy collaborative teamwork.",
                "I am calm under pressure and can help maintain team morale.",
                "I like making quick decisions and adapting in dynamic situations."
        };

        int total = 0;
        for (int i = 0; i < 5; i++) {
            int ans = 0;
            while (ans < 1 || ans > 5) {
                System.out.print("Q" + (i + 1) + ": " + questions[i] + " → ");
                try {
                    ans = Integer.parseInt(sc.nextLine().trim());
                } catch (Exception e) {
                    ans = 0;
                }
                if (ans < 1 || ans > 5) {
                    System.out.println("Invalid input! Enter a number between 1 and 5.");
                }
            }
            total += ans;
        }

        int scaledScore = total * 4;

        // ------------------------------
        // Determine Personality Type
        // ------------------------------
        String personalityType;

        if (scaledScore >= 90)
            personalityType = "Leader";
        else if (scaledScore >= 70)
            personalityType = "Balanced";
        else
            personalityType = "Thinker";

        System.out.println("\n=== Survey Completed ===");
        System.out.println("Personality Score: " + scaledScore);
        System.out.println("Personality Type: " + personalityType);

        // ------------------------------
        // Create Participant Object
        // ------------------------------
        return new Participant(
                UUID.randomUUID().toString(), // auto ID
                name,
                email,
                game,
                skillLevel,
                role,
                scaledScore
        );
    }
}

public class TeamBuilder {
    List<Participant> participants;
    List<Team> teams;
    int teamSize;
    int gameCap;
    int minRoles;
    double globalAvgSkill;
    int minLeaders;
    int maxLeaders;
    int minThinkers;
    int maxThinkers;


    public TeamBuilder(int teamSize, int gameCap, int minRoles, int minLeaders,int maxLeaders, int minThinkers, int maxThinkers) {
        this.participants = new ArrayList<>();
        this.teams = new ArrayList<>();
        this.teamSize = teamSize;
        this.gameCap = gameCap;
        this.minRoles = minRoles;
        this.minLeaders= minLeaders;
        this.maxLeaders= maxLeaders;
        this.minThinkers = minThinkers;
        this.maxThinkers = maxThinkers;
    }

    // Load participants from CSV
    public void loadParticipants(String filename) throws IOException {
        if (filename == null) {
            throw new IllegalArgumentException("CSV filename is null");
        }
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line = br.readLine(); // Skip header

        int totalSkill = 0;
        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",");
            if (parts.length >= 7) {
                try {
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    String email = parts[2].trim();
                    String game = parts[3].trim();
                    int skill = Integer.parseInt(parts[4].trim());
                    String role = parts[5].trim();
                    int personality = Integer.parseInt(parts[6].trim());

                    Participant p = new Participant(id, name, email, game,
                            skill, role, personality);
                    participants.add(p);
                    totalSkill += skill;
                } catch (NumberFormatException e) {
                    System.err.println("Invalid data in line: " + line);
                }
            }
        }
        br.close();

        if (!participants.isEmpty()) {
            globalAvgSkill = (double) totalSkill / participants.size();
        }
        System.out.println("Loaded " + participants.size() + " participants");
        System.out.println("Global Average Skill: " +
                String.format("%.2f", globalAvgSkill));
    }

    // Step 1: Sort participants (Leaders first, then by skill)
    private void sortParticipants() {
        participants.sort((p1, p2) -> {
            // First by personality type priority
            int priority1 = getPersonalityPriority(p1.personalityType);
            int priority2 = getPersonalityPriority(p2.personalityType);

            if (priority1 != priority2) {
                return Integer.compare(priority1, priority2);
            }
            // Then by skill level (descending)
            return Integer.compare(p2.skillLevel, p1.skillLevel);
        });
    }

    private int getPersonalityPriority(String type) {
        if (type.equals("Leader")) return 1;
        if (type.equals("Thinker")) return 2;
        if (type.equals("Balanced")) return 3;
        return 4;
    }

    public void addParticipant(Participant p) {
        participants.add(p);
    }

    // Calculate compatibility score for adding participant to team
    private int calculateCompatibility(Participant p, Team team) {
        int score = 0;

        // Game variety check
        if (team.getGameCount(p.game) < gameCap) {
            score += 10;
        } else {
            score -= 50; // Heavy penalty for exceeding cap
        }

        // Role diversity scoring (STRONGER encouragement for missing roles)
        int currentRoleCount = team.roles.size();

        if (!team.roles.contains(p.role)) {
            if (currentRoleCount < minRoles) {
                score += 40;   // strongly encourage new role
            } else {
                score += 15;   // normal encouragement
            }
        } else {
            score -= 5;        // discourage duplicates slightly
        }

        // Personality check
        if (p.personalityType.equals("Leader")) {
            int leaderCount = team.personalityCount.get("Leader");
            if (leaderCount < minLeaders) {       // current team has less than minimum required leaders
                score += 25;
            } else if (leaderCount >= maxLeaders) {        // current team has more than maximum required leaders
                score -= 40;
            } else {                               // current team has in-between minimum and max
                score += 10;
            }
        } else if (p.personalityType.equals("Thinker")) {
            int thinkerCount = team.personalityCount.get("Thinker");
            if (thinkerCount < minThinkers) {
                score += 10;          // encourage adding more
            } else if (thinkerCount >= maxThinkers) {
                score -= 20;          // discourage adding too many
            } else {
                score += 5;           // acceptable range
            }
        } else { // Balanced
            score += 12;
        }

        // Skill balance check (SOFTENED penalty so it doesn't dominate)
        if (team.size() > 0) {
            double newAvg = (team.avgSkill * team.size() + p.skillLevel)
                    / (team.size() + 1);
            double deviation = Math.abs(newAvg - globalAvgSkill);
            score -= (int)(deviation * 1); // soften multiplier from 2 -> 1
        }

        return score;
    }

    // Step 2: Initial team formation (greedy approach)
    public void formTeams() {
        sortParticipants();

        int numTeams = participants.size() / teamSize;
        for (int i = 0; i < numTeams; i++) {
            teams.add(new Team(i + 1));
        }

        if (numTeams == 0) {
            System.out.println("Not enough participants to form any teams.");
            return;
        }

        // Warn if personality counts can't satisfy constraints (simple check)
        long totalLeaders = participants.stream().filter(p -> p.personalityType.equals("Leader")).count();
        long totalThinkers = participants.stream().filter(p -> p.personalityType.equals("Thinker")).count();

        if (totalLeaders < numTeams * minLeaders) {
            System.out.println("⚠ Warning: Not enough Leaders to satisfy minLeaders per team.");
        }
        if (totalThinkers < numTeams * minThinkers) {
            System.out.println("⚠ Warning: Not enough Thinkers to satisfy minThinkers per team.");
        }

        System.out.println("\nForming " + numTeams + " teams...\n");

        // Assign each participant to best team
        for (Participant p : participants) {
            int bestTeamIdx = -1;
            int bestScore = Integer.MIN_VALUE;

            for (int i = 0; i < teams.size(); i++) {
                Team team = teams.get(i);
                if (!team.isFull(teamSize)) {
                    int score = calculateCompatibility(p, team);
                    if (score > bestScore) {
                        bestScore = score;
                        bestTeamIdx = i;
                    }
                }
            }

            if (bestTeamIdx != -1) {
                teams.get(bestTeamIdx).addMember(p);
            }
        }
    }

    // Check if team violates constraints
    private List<String> checkViolations(Team team) {
        List<String> violations = new ArrayList<>();

        // Check game cap
        for (Map.Entry<String, Integer> entry : team.gameCount.entrySet()) {
            if (entry.getValue() > gameCap) {
                violations.add("Game cap exceeded: " + entry.getKey());
            }
        }

        // Check role diversity
        if (team.roles.size() < minRoles) {
            violations.add("Insufficient role diversity");
        }

        // Check personality mix
        int leaders = team.personalityCount.get("Leader");
        int thinkers = team.personalityCount.get("Thinker");

        if (leaders < minLeaders) {
            violations.add("Missing Leader");
        }
        if (leaders > maxLeaders) {
            violations.add("Too many Leaders");
        }

        if (thinkers < minThinkers) {
            violations.add("Insufficient Thinkers");
        }

        if (thinkers > maxThinkers) {
            violations.add("Too much Thinkers");
        }

        // Check skill balance (within 15% of global average)
        double deviation = Math.abs(team.avgSkill - globalAvgSkill);
        if (deviation > globalAvgSkill * 0.15) {
            violations.add("Skill imbalance");
        }

        return violations;
    }

    // Step 3: Fix unbalanced teams through swapping
    public void optimizeTeams() {
        System.out.println("\nOptimizing teams...\n");

        int maxIterations = 10;
        int iteration = 0;
        int stagnantCount = 0;
        int bestBalancedCount = countBalancedTeams();

        while (iteration < maxIterations && stagnantCount < 3) {
            boolean improved = false;

            for (Team team : teams) {
                List<String> violations = checkViolations(team);
                if (violations.isEmpty()) continue;

                // Try to fix through single player swap
                boolean didSwap = trySwapToFix(team);
                improved = improved || didSwap;
            }

            int currentBalanced = countBalancedTeams();
            if (currentBalanced > bestBalancedCount) {
                bestBalancedCount = currentBalanced;
                stagnantCount = 0;
            } else {
                stagnantCount++;
            }

            iteration++;
        }

        System.out.println("Optimization complete after " + iteration + " iterations");
    }

    private boolean trySwapToFix(Team unbalancedTeam) {
        List<String> originalViolations = checkViolations(unbalancedTeam);
        if (originalViolations.isEmpty()) return false;

        // Try swapping with each other team
        for (Team otherTeam : teams) {
            if (otherTeam == unbalancedTeam) continue;

            // Save original violations for otherTeam
            List<String> originalOtherViolations = checkViolations(otherTeam);

            // Try swapping each member
            for (Participant p1 : new ArrayList<>(unbalancedTeam.members)) {
                for (Participant p2 : new ArrayList<>(otherTeam.members)) {

                    // Simulate swap
                    unbalancedTeam.removeMember(p1);
                    otherTeam.removeMember(p2);
                    unbalancedTeam.addMember(p2);
                    otherTeam.addMember(p1);

                    // Check if swap improves both teams (total violations reduced)
                    List<String> v1 = checkViolations(unbalancedTeam);
                    List<String> v2 = checkViolations(otherTeam);

                    int beforeTotal = originalViolations.size() + originalOtherViolations.size();
                    int afterTotal = v1.size() + v2.size();

                    if (afterTotal < beforeTotal) {
                        return true; // Keep the swap
                    }

                    // Undo swap
                    unbalancedTeam.removeMember(p2);
                    otherTeam.removeMember(p1);
                    unbalancedTeam.addMember(p1);
                    otherTeam.addMember(p2);
                }
            }
        }
        return false;
    }

    private int countBalancedTeams() {
        int count = 0;
        for (Team team : teams) {
            if (checkViolations(team).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    // Save teams to CSV
    public void saveTeams(String filename) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(filename));
        bw.write("TeamID,PlayerID,PlayerName,Game,Role,PersonalityType,SkillLevel\n");

        for (Team team : teams) {
            for (Participant p : team.members) {
                bw.write(String.format("%d,%s,%s,%s,%s,%s,%d\n",
                        team.teamId, p.id, p.name, p.game, p.role,
                        p.personalityType, p.skillLevel));
            }
        }
        bw.close();
        System.out.println("\nTeams saved to " + filename);
    }

    // Display results
    public void displayResults() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("TEAM FORMATION RESULTS");
        System.out.println("=".repeat(60));

        for (Team team : teams) {
            System.out.println(team);
            List<String> violations = checkViolations(team);
            if (violations.isEmpty()) {
                System.out.println("✓ BALANCED TEAM");
            } else {
                System.out.println("✗ VIOLATIONS: " + violations);
            }
            System.out.println("-".repeat(60));
        }

        int balanced = countBalancedTeams();
        System.out.println("\nBalanced Teams: " + balanced + "/" + teams.size());
        System.out.println("Success Rate: " +
                String.format("%.1f%%", (balanced * 100.0 / teams.size())));
    }

    // Main method
    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            int choice = -1;

            // Default settings
            int teamSize = 5;
            int gameCap = 2;
            int minRoles = 3;
            int minLeaders = 1;
            int maxLeaders = 1;
            int minThinkers = 1;
            int maxThinkers = 2;
            List<Participant> surveyParticipants = new ArrayList<>();

            TeamBuilder builder = null; // <-- IMPORTANT (global inside main)
            String csvPath = null;

            while (choice != 3) {
                System.out.println("\n===== USER MENU =====");
                System.out.println("1. Complete Survey ");
                System.out.println("2. Upload CSV & Form Teams");
                System.out.println("3. Exit");
                System.out.print("Enter your choice: ");

                try {
                    choice = Integer.parseInt(sc.nextLine().trim());
                } catch (Exception e) {
                    choice = -1;
                }

                if (choice == 1) {
                    Participant p = Survey.conductSurvey(sc);

                    surveyParticipants.add(p);

                    System.out.println("\nSurvey completed and participant stored!");
                    System.out.println("Current survey count: " + surveyParticipants.size());
                }
                else if (choice == 2) {

                    System.out.print("Enter CSV file path (leave empty to keep previous): ");
                    String input = sc.nextLine();

                    if (!input.trim().isEmpty()) {
                        csvPath = input;      // user entered a new path
                        System.out.println("CSV path updated.");
                    } else {
                        if (csvPath == null) {
                            System.out.println("❗ No previous CSV path found. Please enter a valid path.");
                            continue; // go back to menu
                        }
                        System.out.println("Using previous CSV path: " + csvPath);
                    }


                    int subChoice = -1;

                    while (subChoice != 5) {
                        System.out.println("\n===== TEAM BUILDER MENU =====");
                        System.out.println("1. Define Teamsize and Constraints");
                        System.out.println("2. Form Teams");
                        System.out.println("3. View Teams");
                        System.out.println("4. Export Teams");
                        System.out.println("5. Back to USER MENU");
                        System.out.print("Enter your choice: ");
                        try {
                            subChoice = Integer.parseInt(sc.nextLine().trim());
                        } catch (Exception e) {
                            subChoice = -1;
                        }

                        if (subChoice == 1) {
                            System.out.print("Enter team size: ");
                            try {
                                teamSize = Integer.parseInt(sc.nextLine().trim());
                            } catch (Exception e) {
                                teamSize = 5;
                            }

                            System.out.print("Enter game cap: ");
                            try {
                                gameCap = Integer.parseInt(sc.nextLine().trim());
                            } catch (Exception e) {
                                gameCap = 2;
                            }

                            System.out.print("Enter minimum roles: ");
                            try {
                                minRoles = Integer.parseInt(sc.nextLine().trim());
                            } catch (Exception e) {
                                minRoles = 3;
                            }

                            System.out.print("Enter minimum Leaders: ");
                            try {
                                minLeaders = Integer.parseInt(sc.nextLine().trim());
                            } catch (Exception e) {
                                minLeaders = 1;
                            }

                            System.out.print("Enter maximum Leaders: ");
                            try {
                                maxLeaders = Integer.parseInt(sc.nextLine().trim());
                            } catch (Exception e) {
                                maxLeaders = 1;
                            }

                            System.out.print("Enter minimum Thinkers: ");
                            try {
                                minThinkers = Integer.parseInt(sc.nextLine().trim());
                            } catch (Exception e) {
                                minThinkers = 1;
                            }

                            System.out.print("Enter maximum Thinkers: ");
                            try {
                                maxThinkers = Integer.parseInt(sc.nextLine().trim());
                            } catch (Exception e) {
                                maxThinkers = 2;
                            }
                        }

                        else if (subChoice == 2) {
                            builder = new TeamBuilder(teamSize, gameCap, minRoles,
                                    minLeaders, maxLeaders,
                                    minThinkers, maxThinkers);

                            // Load from CSV
                            try {
                                builder.loadParticipants(csvPath);
                            } catch (Exception e) {
                                System.out.println("Failed to load CSV: " + e.getMessage());
                                continue;
                            }

                            // Add SURVEY participants
                            for (Participant p : surveyParticipants) {
                                builder.addParticipant(p);
                            }
                            // NOTE: per your instruction we DO NOT clear surveyParticipants here
                            // Recalculate global average skill AFTER merging survey participants
                            int totalSkill = 0;
                            for (Participant p : builder.participants) {
                                totalSkill += p.skillLevel;
                            }
                            builder.globalAvgSkill = (double) totalSkill / builder.participants.size();

                            System.out.println("Total participants after merging surveys: " + builder.participants.size());

                            builder.formTeams();
                            builder.optimizeTeams();
                            try {
                                builder.saveTeams("formed_teams.csv");
                            } catch (Exception e) {
                                System.out.println("Failed to save teams: " + e.getMessage());
                            }

                            System.out.println("\nTeams formed successfully!");
                        }
                        else if (subChoice == 3) {
                            if (builder == null) {
                                System.out.println("\n❗ No teams have been formed yet!");
                            } else {
                                builder.displayResults();  // <-- SHOW TEAMS HERE
                            }
                        }
                        else if (subChoice == 4) {
                            if (builder != null) {
                                try {
                                    builder.saveTeams("formed_teams.csv");
                                    System.out.println("Teams exported to formed_teams.csv");
                                } catch (IOException e) {
                                    System.out.println("Failed to export teams: " + e.getMessage());
                                }
                            } else {
                                System.out.println("No teams to export!");
                            }
                        }
                        else if (subChoice == 5) {
                            System.out.println("Returning to USER MENU...");
                            break;
                        } else {
                            System.out.println("Invalid choice. Try again.");
                        }
                    }
                }
                else if (choice == 3) {
                    System.out.println("Exiting program...");
                }
                else {
                    System.out.println("Invalid choice. Try again.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
