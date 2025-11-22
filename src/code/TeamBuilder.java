package code;

import java.io.*;
import java.util.*;
//codeB-->
// Participant class - represents a club member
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
        gameCount.put(p.game, gameCount.get(p.game) - 1);
        if (gameCount.get(p.game) == 0) {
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

// Main TeamBuilder class
public class TeamBuilder {
    private List<Participant> participants;
    private List<Team> teams;
    private int teamSize;
    private int gameCap;
    private int minRoles;
    private double globalAvgSkill;
    private int minLeaders;
    private int maxLeaders;
    private int minThinkers;
    private int maxThinkers;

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

    // Calculate compatibility score for adding participant to team
    private int calculateCompatibility(Participant p, Team team) {
        int score = 0;

        // Game variety check
        if (team.getGameCount(p.game) < gameCap) {
            score += 10;
        } else {
            score -= 50; // Heavy penalty for exceeding cap
        }

//         Role diversity check
        if (!team.roles.contains(p.role)) {
            score += 15;
        } else if (team.roles.contains(p.role) && team.size() < teamSize) {
            score += 5;
        }

        // Strong role diversity rule
//        if (!team.roles.contains(p.role)) {
//
//            // If team still needs more role types, heavily encourage it
//            if (team.roles.size() < minRoles) {
//                score += 40;
//            } else {
//                score += 20;
//            }
//
//        } else {
//            // Team already has this role — small benefit or even small penalty
//            score -= 5;
//        }


        // Personality check
        if (p.personalityType.equals("Leader")) {
            int leaderCount = team.personalityCount.get("Leader");
            if (leaderCount < minLeaders) {       //current team has less than minimum required leaders
                score += 25;
            } else if (leaderCount >= maxLeaders) {        //current team has more than maximum required leaders
                score -= 40;
            } else {                               //current team has in-between minimum required leaders and max required leaders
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

        // Skill balance check
        if (team.size() > 0) {
            double newAvg = (team.avgSkill * team.size() + p.skillLevel)
                    / (team.size() + 1);
            double deviation = Math.abs(newAvg - globalAvgSkill);
            score -= (int)(deviation * 2);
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

//        if (thinkers > maxThinkers) {
//            violations.add("Too much Thinkers");
//        }

//        if (team.personalityCount.get("Leader") < 1) {
//            violations.add("Missing Leader");
//        }
//        if (team.personalityCount.get("Thinker") < 1) {
//            violations.add("Insufficient Thinkers");
//        }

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
                improved = trySwapToFix(team) || improved;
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
        List<String> violations = checkViolations(unbalancedTeam);
        if (violations.isEmpty()) return false;

        // Try swapping with each other team
        for (Team otherTeam : teams) {
            if (otherTeam == unbalancedTeam) continue;

            // Try swapping each member
            for (Participant p1 : new ArrayList<>(unbalancedTeam.members)) {
                for (Participant p2 : new ArrayList<>(otherTeam.members)) {

                    // Simulate swap
                    unbalancedTeam.removeMember(p1);
                    otherTeam.removeMember(p2);
                    unbalancedTeam.addMember(p2);
                    otherTeam.addMember(p1);

                    // Check if swap improves both teams
                    List<String> v1 = checkViolations(unbalancedTeam);
                    List<String> v2 = checkViolations(otherTeam);

                    if (v1.size() < violations.size() && v2.size() <=
                            checkViolations(otherTeam).size()) {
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
            // Configuration
            int teamSize = 5;
            int gameCap = 3;
            int minRoles = 3;
            int minLeaders = 1;
            int maxLeaders = 1;
            int minThinkers= 1;
            int maxThinkers = 2;

            TeamBuilder builder = new TeamBuilder(teamSize, gameCap, minRoles,minLeaders,maxLeaders,minThinkers,maxThinkers);

            // Load participants
//            builder.loadParticipants("participants_sample.csv");
            builder.loadParticipants("C:\\Users\\RichardxMartin\\OneDrive\\OOP\\oopcw\\src\\code\\participants_sample.csv");
//            builder.loadParticipants("C:\\Users\\RichardxMartin\\OneDrive\\OOP\\oopcw\\src\\code\\participants_sample.csv");
//                                               C:\Users\RichardxMartin\OneDrive\OOP\oopcw\src\code\participants_sample.csv
            // Form teams
            builder.formTeams();

            // Optimize teams
            builder.optimizeTeams();

            // Display results
            builder.displayResults();

            // Save to file
            builder.saveTeams("formed_teams.csv");

        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
//  OUTPUT when run;
//"C:\Program Files\Java\jdk-23\bin\java.exe" "-javaagent:C:\Program Files\JetBrains\IntelliJ IDEA 2024.2.3\lib\idea_rt.jar=5318:C:\Program Files\JetBrains\IntelliJ IDEA 2024.2.3\bin" -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -classpath C:\Users\RichardxMartin\OneDrive\OOP\oopcw\out\production\oopcw code.TeamBuilder
//        Loaded 100 participants
//        Global Average Skill: 5.56
//
//        Forming 14 teams...
//
//
//        Optimizing teams...
//
//        Optimization complete after 4 iterations
//
//============================================================
//        TEAM FORMATION RESULTS
//============================================================
//
//        === Team 1 ===
//        Members: 7
//        Avg Skill: 6.14
//        Roles: [Strategist, Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=5, Thinker=1, Balanced=1
//        Games: {Chess=1, DOTA 2=2, Basketball=1, Valorant=1, FIFA=2}
//        Players:
//        - Participant_91 (P091) - FIFA, Strategist, Skill:10, Leader
//  - Participant_19 (P019) - FIFA, Supporter, Skill:9, Leader
//  - Participant_82 (P082) - Valorant, Attacker, Skill:10, Leader
//  - Participant_47 (P047) - DOTA 2, Attacker, Skill:10, Balanced
//  - Participant_70 (P070) - Basketball, Coordinator, Skill:1, Leader
//  - Participant_43 (P043) - DOTA 2, Defender, Skill:2, Leader
//  - Participant_66 (P066) - Chess, Strategist, Skill:1, Thinker
//
//✗ VIOLATIONS: [Too many Leaders]
//        ------------------------------------------------------------
//
//        === Team 2 ===
//        Members: 7
//        Avg Skill: 5.86
//        Roles: [Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=4, Thinker=3, Balanced=0
//        Games: {Chess=1, CS:GO=1, Basketball=2, FIFA=3}
//        Players:
//        - Participant_22 (P022) - Chess, Attacker, Skill:9, Leader
//  - Participant_97 (P097) - FIFA, Attacker, Skill:3, Leader
//  - Participant_85 (P085) - Basketball, Coordinator, Skill:10, Leader
//  - Participant_33 (P033) - FIFA, Defender, Skill:7, Thinker
//  - Participant_67 (P067) - Basketball, Attacker, Skill:1, Leader
//  - Participant_9 (P009) - CS:GO, Supporter, Skill:6, Thinker
//  - Participant_39 (P039) - FIFA, Supporter, Skill:5, Thinker
//
//✗ VIOLATIONS: [Too many Leaders]
//        ------------------------------------------------------------
//
//        === Team 3 ===
//        Members: 7
//        Avg Skill: 5.43
//        Roles: [Strategist, Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=4, Thinker=3, Balanced=0
//        Games: {Chess=3, DOTA 2=1, CS:GO=1, FIFA=2}
//        Players:
//        - Participant_52 (P052) - FIFA, Attacker, Skill:2, Leader
//  - Participant_15 (P015) - DOTA 2, Coordinator, Skill:8, Thinker
//  - Participant_69 (P069) - CS:GO, Supporter, Skill:5, Thinker
//  - Participant_3 (P003) - FIFA, Defender, Skill:4, Thinker
//  - Participant_40 (P040) - Chess, Coordinator, Skill:9, Leader
//  - Participant_55 (P055) - Chess, Coordinator, Skill:8, Leader
//  - Participant_1 (P001) - Chess, Strategist, Skill:2, Leader
//
//✗ VIOLATIONS: [Too many Leaders]
//        ------------------------------------------------------------
//
//        === Team 4 ===
//        Members: 7
//        Avg Skill: 5.71
//        Roles: [Strategist, Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=1, Thinker=3, Balanced=3
//        Games: {Chess=2, DOTA 2=2, CS:GO=1, Valorant=1, FIFA=1}
//        Players:
//        - Participant_58 (P058) - Valorant, Defender, Skill:3, Leader
//  - Participant_36 (P036) - Chess, Strategist, Skill:9, Thinker
//  - Participant_72 (P072) - DOTA 2, Attacker, Skill:5, Thinker
//  - Participant_30 (P030) - CS:GO, Coordinator, Skill:4, Thinker
//  - Participant_44 (P044) - FIFA, Supporter, Skill:6, Balanced
//  - Participant_89 (P089) - Chess, Supporter, Skill:6, Balanced
//  - Participant_53 (P053) - DOTA 2, Defender, Skill:7, Balanced
//
//✓ BALANCED TEAM
//------------------------------------------------------------
//
//        === Team 5 ===
//        Members: 7
//        Avg Skill: 4.86
//        Roles: [Strategist, Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=1, Thinker=3, Balanced=3
//        Games: {Chess=1, CS:GO=2, Basketball=2, FIFA=2}
//        Players:
//        - Participant_49 (P049) - Basketball, Supporter, Skill:3, Leader
//  - Participant_63 (P063) - Chess, Defender, Skill:8, Thinker
//  - Participant_21 (P021) - FIFA, Strategist, Skill:4, Thinker
//  - Participant_60 (P060) - CS:GO, Coordinator, Skill:4, Thinker
//  - Participant_11 (P011) - Basketball, Strategist, Skill:8, Balanced
//  - Participant_2 (P002) - FIFA, Attacker, Skill:5, Balanced
//  - Participant_95 (P095) - CS:GO, Coordinator, Skill:2, Balanced
//
//✓ BALANCED TEAM
//------------------------------------------------------------
//
//        === Team 6 ===
//        Members: 7
//        Avg Skill: 5.57
//        Roles: [Strategist, Defender, Coordinator, Supporter]
//        Personalities: Leader=1, Thinker=3, Balanced=3
//        Games: {DOTA 2=1, CS:GO=2, Basketball=1, Valorant=2, FIFA=1}
//        Players:
//        - Participant_54 (P054) - Valorant, Supporter, Skill:8, Thinker
//  - Participant_93 (P093) - CS:GO, Defender, Skill:4, Thinker
//  - Participant_6 (P006) - CS:GO, Strategist, Skill:2, Thinker
//  - Participant_83 (P083) - DOTA 2, Defender, Skill:10, Balanced
//  - Participant_29 (P029) - Basketball, Supporter, Skill:5, Balanced
//  - Participant_25 (P025) - FIFA, Coordinator, Skill:9, Leader
//  - Participant_38 (P038) - Valorant, Defender, Skill:1, Balanced
//
//✓ BALANCED TEAM
//------------------------------------------------------------
//
//        === Team 7 ===
//        Members: 7
//        Avg Skill: 5.57
//        Roles: [Strategist, Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=1, Thinker=3, Balanced=3
//        Games: {DOTA 2=2, CS:GO=1, Basketball=1, FIFA=3}
//        Players:
//        - Participant_94 (P094) - CS:GO, Supporter, Skill:2, Leader
//  - Participant_81 (P081) - FIFA, Strategist, Skill:10, Thinker
//  - Participant_12 (P012) - DOTA 2, Attacker, Skill:3, Thinker
//  - Participant_18 (P018) - FIFA, Defender, Skill:3, Thinker
//  - Participant_86 (P086) - FIFA, Strategist, Skill:9, Balanced
//  - Participant_41 (P041) - Basketball, Strategist, Skill:5, Balanced
//  - Participant_65 (P065) - DOTA 2, Coordinator, Skill:7, Balanced
//
//✓ BALANCED TEAM
//------------------------------------------------------------
//
//        === Team 8 ===
//        Members: 7
//        Avg Skill: 5.71
//        Roles: [Strategist, Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=3, Thinker=2, Balanced=2
//        Games: {CS:GO=3, Basketball=2, Valorant=1, FIFA=1}
//        Players:
//        - Participant_28 (P028) - CS:GO, Defender, Skill:8, Leader
//  - Participant_16 (P016) - CS:GO, Strategist, Skill:6, Leader
//  - Participant_10 (P010) - Valorant, Coordinator, Skill:5, Leader
//  - Participant_57 (P057) - CS:GO, Attacker, Skill:7, Thinker
//  - Participant_84 (P084) - FIFA, Supporter, Skill:5, Thinker
//  - Participant_50 (P050) - Basketball, Coordinator, Skill:5, Balanced
//  - Participant_56 (P056) - Basketball, Strategist, Skill:4, Balanced
//
//✗ VIOLATIONS: [Too many Leaders]
//        ------------------------------------------------------------
//
//        === Team 9 ===
//        Members: 7
//        Avg Skill: 5.86
//        Roles: [Strategist, Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=3, Thinker=2, Balanced=2
//        Games: {Chess=2, DOTA 2=2, CS:GO=1, Basketball=2}
//        Players:
//        - Participant_31 (P031) - Basketball, Strategist, Skill:8, Leader
//  - Participant_4 (P004) - Basketball, Supporter, Skill:4, Leader
//  - Participant_13 (P013) - DOTA 2, Defender, Skill:4, Leader
//  - Participant_42 (P042) - DOTA 2, Attacker, Skill:7, Thinker
//  - Participant_90 (P090) - Chess, Coordinator, Skill:5, Thinker
//  - Participant_26 (P026) - Chess, Strategist, Skill:8, Balanced
//  - Participant_98 (P098) - CS:GO, Defender, Skill:5, Balanced
//
//✗ VIOLATIONS: [Too many Leaders]
//        ------------------------------------------------------------
//
//        === Team 10 ===
//        Members: 7
//        Avg Skill: 6.00
//        Roles: [Strategist, Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=3, Thinker=2, Balanced=2
//        Games: {Chess=3, DOTA 2=1, CS:GO=1, Basketball=1, Valorant=1}
//        Players:
//        - Participant_37 (P037) - DOTA 2, Attacker, Skill:8, Leader
//  - Participant_46 (P046) - CS:GO, Strategist, Skill:5, Leader
//  - Participant_79 (P079) - Chess, Supporter, Skill:5, Leader
//  - Participant_48 (P048) - Valorant, Defender, Skill:6, Thinker
//  - Participant_45 (P045) - Chess, Coordinator, Skill:2, Thinker
//  - Participant_35 (P035) - Basketball, Coordinator, Skill:8, Balanced
//  - Participant_71 (P071) - Chess, Strategist, Skill:8, Balanced
//
//✗ VIOLATIONS: [Too many Leaders]
//        ------------------------------------------------------------
//
//        === Team 11 ===
//        Members: 7
//        Avg Skill: 5.14
//        Roles: [Strategist, Attacker, Defender, Supporter]
//        Personalities: Leader=1, Thinker=3, Balanced=3
//        Games: {DOTA 2=2, Basketball=3, Valorant=1, FIFA=1}
//        Players:
//        - Participant_88 (P088) - FIFA, Defender, Skill:4, Leader
//  - Participant_96 (P096) - DOTA 2, Strategist, Skill:8, Thinker
//  - Participant_87 (P087) - Basketball, Attacker, Skill:4, Thinker
//  - Participant_99 (P099) - Valorant, Supporter, Skill:3, Thinker
//  - Participant_92 (P092) - Basketball, Attacker, Skill:7, Balanced
//  - Participant_59 (P059) - DOTA 2, Supporter, Skill:4, Balanced
//  - Participant_62 (P062) - Basketball, Attacker, Skill:6, Balanced
//
//✓ BALANCED TEAM
//------------------------------------------------------------
//
//        === Team 12 ===
//        Members: 7
//        Avg Skill: 5.86
//        Roles: [Strategist, Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=1, Thinker=3, Balanced=3
//        Games: {DOTA 2=2, CS:GO=2, Valorant=1, FIFA=2}
//        Players:
//        - Participant_73 (P073) - DOTA 2, Defender, Skill:8, Leader
//  - Participant_75 (P075) - Valorant, Coordinator, Skill:8, Thinker
//  - Participant_24 (P024) - DOTA 2, Supporter, Skill:7, Thinker
//  - Participant_51 (P051) - FIFA, Strategist, Skill:2, Thinker
//  - Participant_17 (P017) - CS:GO, Attacker, Skill:10, Balanced
//  - Participant_23 (P023) - CS:GO, Defender, Skill:3, Balanced
//  - Participant_74 (P074) - FIFA, Supporter, Skill:3, Balanced
//
//✓ BALANCED TEAM
//------------------------------------------------------------
//
//        === Team 13 ===
//        Members: 7
//        Avg Skill: 5.86
//        Roles: [Strategist, Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=3, Thinker=1, Balanced=3
//        Games: {Chess=1, DOTA 2=1, CS:GO=1, Valorant=1, FIFA=3}
//        Players:
//        - Participant_34 (P034) - FIFA, Supporter, Skill:7, Leader
//  - Participant_76 (P076) - FIFA, Strategist, Skill:7, Leader
//  - Participant_100 (P100) - CS:GO, Coordinator, Skill:7, Leader
//  - Participant_27 (P027) - Chess, Attacker, Skill:6, Thinker
//  - Participant_8 (P008) - Valorant, Defender, Skill:10, Balanced
//  - Participant_32 (P032) - DOTA 2, Attacker, Skill:2, Balanced
//  - Participant_77 (P077) - FIFA, Attacker, Skill:2, Balanced
//
//✗ VIOLATIONS: [Too many Leaders]
//        ------------------------------------------------------------
//
//        === Team 14 ===
//        Members: 7
//        Avg Skill: 5.57
//        Roles: [Strategist, Attacker, Defender, Coordinator, Supporter]
//        Personalities: Leader=3, Thinker=1, Balanced=3
//        Games: {DOTA 2=1, CS:GO=3, Valorant=1, FIFA=2}
//        Players:
//        - Participant_61 (P061) - CS:GO, Strategist, Skill:7, Leader
//  - Participant_64 (P064) - CS:GO, Supporter, Skill:6, Leader
//  - Participant_7 (P007) - DOTA 2, Attacker, Skill:5, Leader
//  - Participant_78 (P078) - FIFA, Defender, Skill:6, Thinker
//  - Participant_5 (P005) - CS:GO, Coordinator, Skill:9, Balanced
//  - Participant_14 (P014) - FIFA, Supporter, Skill:3, Balanced
//  - Participant_20 (P020) - Valorant, Coordinator, Skill:3, Balanced
//
//✗ VIOLATIONS: [Too many Leaders]
//        ------------------------------------------------------------
//
//        Balanced Teams: 6/14
//        Success Rate: 42.9%
//
//        Teams saved to formed_teams.csv
//
//        Process finished with exit code 0
//
//
