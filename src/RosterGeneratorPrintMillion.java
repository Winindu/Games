import java.util.*;

public class RosterGeneratorPrintMillion {

    static final int TEAM_SIZE = 3;
    static final int MAX_TEAMS = 1_000_000;

    public static void main(String[] args) {

        // -------------------------
        // Example lists
        // -------------------------
        ArrayList<String> A = new ArrayList<>(Arrays.asList("A1","A2","A3","A4","A5","A6"));
        ArrayList<String> B = new ArrayList<>(Arrays.asList("B1","B2","B3","B4","B5"));
        ArrayList<String> C = new ArrayList<>(Arrays.asList("C1","C2","C3","C4","C5","C6","C7"));
        ArrayList<String> D = new ArrayList<>(Arrays.asList("D1","D2","D3","D4","D5"));
        ArrayList<String> E = new ArrayList<>(Arrays.asList("E1","E2","E3","E4","E5","E6","E7","E8"));

        ArrayList<String> X0 = new ArrayList<>(Arrays.asList("A1","B1","C1","D1","E1","E2","E3"));
        ArrayList<String> X1 = new ArrayList<>(Arrays.asList("A2","A3","B2","C2","D2"));
        ArrayList<String> X2 = new ArrayList<>(Arrays.asList("A4","A5","A6","B3","C3","C4","C5"));
        ArrayList<String> X3 = new ArrayList<>(Arrays.asList("B4","C6","D3","D4","E4"));
        ArrayList<String> X4 = new ArrayList<>(Arrays.asList("B5","C7","D5","E5","E6","E7","E8"));

        ArrayList<String> Y0 = new ArrayList<>(Arrays.asList("A1","A2","B1","C1","D1"));
        ArrayList<String> Y1 = new ArrayList<>(Arrays.asList("A3","B2","C2","D2","E1","E2"));
        ArrayList<String> Y2 = new ArrayList<>(Arrays.asList("A4","B3","C3","C4","D3"));
        ArrayList<String> Y3 = new ArrayList<>(Arrays.asList("A5","A6","B4","C5","D4","E3","E4"));
        ArrayList<String> Y4 = new ArrayList<>(Arrays.asList("B5","C6","C7","D5","E5","E6","E7","E8"));

        List<List<String>> set1 = Arrays.asList(A, B, C, D, E);
        List<List<String>> set2 = Arrays.asList(X0, X1, X2, X3, X4);
        List<List<String>> set3 = Arrays.asList(Y0, Y1, Y2, Y3, Y4);

        List<List<List<String>>> allSets = Arrays.asList(set1, set2, set3);

        int totalTeamCount = 0;

        int teamset1Possibility = 0;
        int teamset2Possibility = 0;
        int teamset3Possibility = 0;

        // -------------------------
        // Outer loop: teamset1
        // -------------------------
        while (totalTeamCount < MAX_TEAMS) {
            teamset1Possibility++;
            List<List<String>> teamset1 = createNextTeamsetSequential(set1);
            if (teamset1.isEmpty()) break;

            removePlayers(teamset1, allSets);
            totalTeamCount += teamset1.size();

            teamset2Possibility = 0;

            // -------------------------
            // Middle loop: teamset2
            // -------------------------
            while (totalTeamCount < MAX_TEAMS) {
                teamset2Possibility++;
                List<List<String>> teamset2 = createNextTeamsetSequential(set2);
                if (teamset2.isEmpty()) break;

// ---- PRINT TEAMSET 2 IN REALTIME ----
                System.out.println("\n===== TEAMSET 2 #" + teamset2Possibility + " =====");
                for (List<String> t : teamset2) {
                    System.out.println("TS2 team: " + t);
                }
                System.out.println("==================================\n");
// -------------------------------------

                removePlayers(teamset2, allSets);
                totalTeamCount += teamset2.size();

                teamset3Possibility = 0;


                // -------------------------
                // Inner loop: teamset3
                // -------------------------
                while (totalTeamCount < MAX_TEAMS) {
                    teamset3Possibility++;
                    List<List<String>> teamset3 = createNextTeamsetSequential(set3);
                    if (teamset3.isEmpty()) break;

                    removePlayers(teamset3, allSets);
                    totalTeamCount += teamset3.size();

                    // -------------------------
                    // Print all teams as they are generated
                    // -------------------------
                    printAllTeams(teamset1, teamset2, teamset3);

                    if (totalTeamCount >= MAX_TEAMS) {
                        System.out.println("Reached max limit of teams: " + MAX_TEAMS);
                        return;
                    }

                    restorePlayers(teamset3, allSets);
                }

                restorePlayers(teamset2, allSets);
            }

            restorePlayers(teamset1, allSets);
        }

        System.out.println("Roster generation finished. Total teams created: " + totalTeamCount);
    }

    // -------------------------
    // Deterministic teamset generator
    // -------------------------
    public static List<List<String>> createNextTeamsetSequential(List<List<String>> sets) {
        List<List<String>> teamset = new ArrayList<>();

        while (true) {
            List<Integer> nonEmpty = new ArrayList<>();
            for (int i = 0; i < sets.size(); i++) {
                if (!sets.get(i).isEmpty()) nonEmpty.add(i);
            }
            if (nonEmpty.size() < 3) break;

            // Pick first three non-empty lists
            int i1 = nonEmpty.get(0);
            int i2 = nonEmpty.get(1);
            int i3 = nonEmpty.get(2);

            String p1 = sets.get(i1).remove(0);
            String p2 = sets.get(i2).remove(0);
            String p3 = sets.get(i3).remove(0);

            teamset.add(Arrays.asList(p1, p2, p3));
        }

        // Restore players for next sequential possibility
        for (List<String> team : teamset) {
            sets.get(0).add(team.get(0));
            sets.get(1).add(team.get(1));
            sets.get(2).add(team.get(2));
        }

        return teamset;
    }

    public static void removePlayers(List<List<String>> teamset, List<List<List<String>>> allSets) {
        for (List<String> team : teamset) {
            for (String player : team) {
                for (List<List<String>> setGroup : allSets) {
                    for (List<String> list : setGroup) {
                        list.remove(player);
                    }
                }
            }
        }
    }

    public static void restorePlayers(List<List<String>> teamset, List<List<List<String>>> allSets) {
        for (List<String> team : teamset) {
            for (String player : team) {
                for (List<List<String>> setGroup : allSets) {
                    for (List<String> list : setGroup) {
                        if (!list.contains(player)) list.add(player);
                    }
                }
            }
        }
    }

    // -------------------------
    // Print all teams in all teamsets
    // -------------------------
    public static void printAllTeams(List<List<String>> ts1, List<List<String>> ts2, List<List<String>> ts3) {
        int counter = 1;

        for (List<String> team : ts1) {
            System.out.println("Team " + (counter++) + ": " + team);
        }
        for (List<String> team : ts2) {
            System.out.println("Team " + (counter++) + ": " + team);
        }
        for (List<String> team : ts3) {
            System.out.println("Team " + (counter++) + ": " + team);
        }
    }
}
