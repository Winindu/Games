package AllInOne3;

import TeamMate.SurveyTask;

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
        personalityCount.put(p.personalityType, personalityCount.get(p.personalityType) + 1);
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

        roles.clear();
        for (Participant m : members) roles.add(m.role);

        updateAvgSkill();
    }

    private void updateAvgSkill() {
        if (members.isEmpty()) {
            avgSkill = 0.0;
            return;
        }
        int total = 0;
        for (Participant p : members) total += p.skillLevel;
        avgSkill = (double) total / members.size();
    }

    public boolean isFull(int teamSize) {
        return members.size() >= teamSize;
    }

    public int getGameCount(String game) {
        return gameCount.getOrDefault(game, 0);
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
        for (Participant p : members) sb.append("  - ").append(p).append("\n");
        return sb.toString();
    }

    static class Survey {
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
                } catch (Exception ignored) {
                }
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
                    } catch (Exception ignored) {
                    }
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

    static class SurveyTask implements Runnable {
        private List<Participant> surveyList;

        public SurveyTask(List<Participant> surveyList) {
            this.surveyList = surveyList;
        }

        @Override
        public void run() {
            Participant p = Survey.conductSurvey(new Scanner(System.in));
            synchronized (surveyList) {
                surveyList.add(p);
            }
            System.out.println("✔ Survey completed by " + p.name);
        }
    }
}

class TeamBuilderTask implements Runnable {
    private TeamBuilder builder;

    TeamBuilderTask(TeamBuilder builder) {
        this.builder = builder;
    }

    @Override
    public void run() {
        builder.formTeams();
        builder.optimizeTeams();
        System.out.println("✔ Teams formed in background thread!");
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

    public TeamBuilder(int teamSize, int gameCap, int minRoles,
                       int minLeaders, int maxLeaders,
                       int minThinkers, int maxThinkers) {

        this.participants = new ArrayList<>();
        this.teams = new ArrayList<>();
        this.teamSize = teamSize;
        this.gameCap = gameCap;
        this.minRoles = minRoles;
        this.minLeaders = minLeaders;
        this.maxLeaders = maxLeaders;
        this.minThinkers = minThinkers;
        this.maxThinkers = maxThinkers;
    }

    public void loadParticipants(String filename) throws IOException {
        if (filename == null)
            throw new IllegalArgumentException("CSV filename is null");

        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line = br.readLine();

        int totalSkill = 0;

        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",");
            if (parts.length >= 7) {

                String id = parts[0];
                String name = parts[1];
                String email = parts[2];
                String game = parts[3];
                int skill = Integer.parseInt(parts[4]);
                String role = parts[5];
                int personality = Integer.parseInt(parts[6]);

                participants.add(
                        new Participant(id, name, email, game, skill, role, personality)
                );
                totalSkill += skill;
            }
        }

        br.close();

        globalAvgSkill = participants.isEmpty() ? 0 :
                (double) totalSkill / participants.size();
    }

    private void sortParticipants() {
        participants.sort((a, b) -> {
            int p1 = getPriority(a.personalityType);
            int p2 = getPriority(b.personalityType);

            if (p1 != p2) return Integer.compare(p1, p2);

            return Integer.compare(b.skillLevel, a.skillLevel);
        });
    }

    private int getPriority(String type) {
        if (type.equals("Leader")) return 1;
        if (type.equals("Thinker")) return 2;
        if (type.equals("Balanced")) return 3;
        return 4;
    }

    public void addParticipant(Participant p) {
        participants.add(p);
    }

    private int calculateCompatibility(Participant p, Team team) {
        int score = 0;

        if (team.getGameCount(p.game) < gameCap) score += 10;
        else score -= 50;

        if (!team.roles.contains(p.role)) {
            if (team.roles.size() < minRoles) score += 40;
            else score += 15;
        } else score -= 5;

        int lc = team.personalityCount.get("Leader");
        int tc = team.personalityCount.get("Thinker");

        if (p.personalityType.equals("Leader")) {
            if (lc < minLeaders) score += 25;
            else if (lc >= maxLeaders) score -= 40;
            else score += 10;
        }

        else if (p.personalityType.equals("Thinker")) {
            if (tc < minThinkers) score += 10;
            else if (tc >= maxThinkers) score -= 20;
            else score += 5;
        }

        else score += 12;

        if (team.members.size() > 0) {
            double newAvg = (team.avgSkill * team.members.size() + p.skillLevel)
                    / (team.members.size() + 1);

            score -= (int)(Math.abs(newAvg - globalAvgSkill));
        }

        return score;
    }

    public void formTeams() {
        sortParticipants();

        int numTeams = participants.size() / teamSize;

        for (int i = 0; i < numTeams; i++)
            teams.add(new Team(i + 1));

        for (Participant p : participants) {
            int bestScore = Integer.MIN_VALUE;
            int idx = -1;

            for (int i = 0; i < teams.size(); i++) {
                Team t = teams.get(i);
                if (!t.isFull(teamSize)) {
                    int s = calculateCompatibility(p, t);
                    if (s > bestScore) {
                        bestScore = s;
                        idx = i;
                    }
                }
            }

            if (idx != -1) teams.get(idx).addMember(p);
        }
    }

    private List<String> checkViolations(Team t) {
        List<String> v = new ArrayList<>();

        for (var e : t.gameCount.entrySet()) {
            if (e.getValue() > gameCap) v.add("Game cap exceeded");
        }

        if (t.roles.size() < minRoles) v.add("Insufficient roles");

        int lc = t.personalityCount.get("Leader");
        int tc = t.personalityCount.get("Thinker");

        if (lc < minLeaders) v.add("Missing Leader");
        if (lc > maxLeaders) v.add("Too many Leaders");
        if (tc < minThinkers) v.add("Missing Thinker");
        if (tc > maxThinkers) v.add("Too many Thinkers");

        if (Math.abs(t.avgSkill - globalAvgSkill) > globalAvgSkill * 0.15)
            v.add("Skill imbalance");

        return v;
    }

    public void optimizeTeams() {
        int best = countBalancedTeams();
        int stagnant = 0;

        for (int iter = 0; iter < 10 && stagnant < 3; iter++) {

            for (Team t : teams)
                if (!checkViolations(t).isEmpty()) trySwap(t);

            int now = countBalancedTeams();
            if (now > best) {
                best = now;
                stagnant = 0;
            } else stagnant++;
        }
    }

    private boolean trySwap(Team T1) {
        List<String> before1 = checkViolations(T1);
        if (before1.isEmpty()) return false;

        for (Team T2 : teams) {
            if (T2 == T1) continue;

            List<String> before2 = checkViolations(T2);

            for (Participant p1 : new ArrayList<>(T1.members)) {
                for (Participant p2 : new ArrayList<>(T2.members)) {

                    T1.removeMember(p1);
                    T2.removeMember(p2);
                    T1.addMember(p2);
                    T2.addMember(p1);

                    int oldTotal = before1.size() + before2.size();
                    int newTotal = checkViolations(T1).size() + checkViolations(T2).size();

                    if (newTotal < oldTotal) return true;
                    T1.removeMember(p2);
                    T2.removeMember(p1);
                    T1.addMember(p1);
                    T2.addMember(p2);
                }
            }
        }
        return false;
    }

    private int countBalancedTeams() {
        int c = 0;
        for (Team t : teams)
            if (checkViolations(t).isEmpty()) c++;
        return c;
    }

    public void saveTeams(String file) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(file));
        bw.write("TeamID,PlayerID,Name,Game,Role,Personality,Skill\n");

        for (Team t : teams) {
            for (Participant p : t.members) {
                bw.write(t.teamId + "," + p.id + "," + p.name + "," +
                        p.game + "," + p.role + "," + p.personalityType +
                        "," + p.skillLevel + "\n");
            }
        }

        bw.close();
    }

    public void displayResults() {
        for (Team t : teams) {
            System.out.println(t);
            System.out.println(checkViolations(t).isEmpty()
                    ? "✓ BALANCED"
                    : "✗ Violations: " + checkViolations(t));
            System.out.println("--------------------------------");
        }
    }

    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);

            int teamSize = 5;
            int gameCap = 2;
            int minRoles = 3;
            int minLeaders = 1, maxLeaders = 1;
            int minThinkers = 1, maxThinkers = 2;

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

                if (choice == 1) {

                    // CONCURRENCY FIX 13-A
//                    Thread surveyThread = new Thread(() -> {
//                        Participant p = Survey.conductSurvey(sc);
//                        synchronized (surveyParticipants) {
//                            surveyParticipants.add(p);
//                        }
//                    });
//                    surveyThread.start();
//                    surveyThread.join();
//
//                    System.out.println("Survey saved! Total: " + surveyParticipants.size());

//                    Thread surveyThread = new Thread(() -> {
//                        Participant p = Survey.conductSurvey(new Scanner(System.in));
//                        synchronized (surveyParticipants) {
//                            surveyParticipants.add(p);
//                            System.out.println("✔ Survey completed by " + p.name);
//                            System.out.println("✔ Total surveys so far: " + surveyParticipants.size());
//                        }
//                    });

                    SurveyTask task = new SurveyTask(surveyParticipants);
                    Thread surveyThread = new Thread(task);
                    surveyThread.start();
                    surveyThread.join();     //DEACTIVATE THIS IF CONCURRENT PROCESS NEEDED.--> BUT REMEMBER , ITS GOING TO BE MESSY IN CONSOLE

//                    System.out.println("🧵 Survey started in a separate thread...");                 //when concurrent processing(without join) is happening
//                    System.out.println("You can continue using the menu while survey runs!");        //when concurrent processing(without join) is happening

                }
//                Enter CSV path (or leave empty):

                else if (choice == 2) {
                    System.out.print("Enter CSV path (or leave empty): ");
                    String in = sc.nextLine();

                    if (!in.trim().isEmpty()) csvPath = in;
                    else if (csvPath == null) {
                        System.out.println("No previous CSV path!");
                        continue;
                    }

                    int sub = -1;
                    while (sub != 5) {
                        System.out.println("\n== TEAM BUILDER MENU ==");
                        System.out.println("1. Set Constraints");
                        System.out.println("2. Form Teams");
                        System.out.println("3. View Teams");
                        System.out.println("4. Export");
                        System.out.println("5. Back");
                        System.out.print("Enter: ");

                        try { sub = Integer.parseInt(sc.nextLine()); }
                        catch (Exception e) { sub = -1; }

                        if (sub == 1) {
                            System.out.print("Team size: ");
                            teamSize = Integer.parseInt(sc.nextLine());

                            System.out.print("Game Cap: ");
                            gameCap = Integer.parseInt(sc.nextLine());

                            System.out.print("Min Roles: ");
                            minRoles = Integer.parseInt(sc.nextLine());

                            System.out.print("Min Leaders: ");
                            minLeaders = Integer.parseInt(sc.nextLine());

                            System.out.print("Max Leaders: ");
                            maxLeaders = Integer.parseInt(sc.nextLine());

                            System.out.print("Min Thinkers: ");
                            minThinkers = Integer.parseInt(sc.nextLine());

                            System.out.print("Max Thinkers: ");
                            maxThinkers = Integer.parseInt(sc.nextLine());
                        }

                        else if (sub == 2) {
                            builder = new TeamBuilder(
                                    teamSize, gameCap, minRoles,
                                    minLeaders, maxLeaders,
                                    minThinkers, maxThinkers
                            );

                            builder.loadParticipants(csvPath);

                            for (Participant p : surveyParticipants)
                                builder.addParticipant(p);

                            System.out.println("============participants============>"+ builder.participants.size());

                            int totalSkill = 0;
                            for (Participant p : builder.participants)
                                totalSkill += p.skillLevel;
                            builder.globalAvgSkill =
                                    (double) totalSkill / builder.participants.size();

                            // FINAL BUILDER COPY FOR THREAD (Fix for your error)
                            final TeamBuilder finalBuilder = builder;

                            // CONCURRENCY FIX 13-B
//                            Thread teamThread = new Thread(() -> {
//                                finalBuilder.formTeams();
//                                finalBuilder.optimizeTeams();
//                            });
                            TeamBuilderTask t = new TeamBuilderTask(builder);
                            Thread teamBuilderThread = new Thread(t);

                            teamBuilderThread.start();
                            teamBuilderThread.join();

                            builder.saveTeams("formed_teams.csv");
                            System.out.println("Teams formed!");
                        }

                        else if (sub == 3) {
                            if (builder != null) builder.displayResults();
                            else System.out.println("No teams formed yet!");
                        }

                        else if (sub == 4) {
                            if (builder != null) {
                                builder.saveTeams("formed_teams.csv");
                                System.out.println("Exported!");
                            } else {
                                System.out.println("Nothing to export!");
                            }
                        }

                        else if (sub == 5) break;
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
