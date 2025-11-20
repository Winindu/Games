import java.util.*;

public class RosterGenerator {

    static int MAX_TEAMS = 1_00;
    static int totalTeams = 0;

    public static void main(String[] args) {

        // ----------------------------
        // Example lists (unequal sizes)
        // ----------------------------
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

        // Group lists
        List<List<String>> set1 = Arrays.asList(A, B, C, D, E);
        List<List<String>> set2 = Arrays.asList(X0, X1, X2, X3, X4);
        List<List<String>> set3 = Arrays.asList(Y0, Y1, Y2, Y3, Y4);

        // All sets for removal convenience
        List<List<List<String>>> allSets = Arrays.asList(set1, set2, set3);

        // ----------------------------
        // Step 1: generate all possible teamsets for set1
        // ----------------------------
        List<List<List<String>>> allTeamsets1 = generateAllTeamsets(set1);

        // ----------------------------
        // Nested loops as per your description
        // ----------------------------
        outer:
        for (List<List<String>> teamset1 : allTeamsets1) {

            removePlayersFromAllSets(teamset1, allSets);

            List<List<List<String>>> allTeamsets2 = generateAllTeamsets(set2);

            for (List<List<String>> teamset2 : allTeamsets2) {

                removePlayersFromAllSets(teamset2, allSets);

                List<List<List<String>>> allTeamsets3 = generateAllTeamsets(set3);

                for (List<List<String>> teamset3 : allTeamsets3) {

                    removePlayersFromAllSets(teamset3, allSets);

                    // Count total teams in this Roster
                    int rosterTeams = teamset1.size() + teamset2.size() + teamset3.size();
                    totalTeams += rosterTeams;

                    // Check limit
                    if (totalTeams >= MAX_TEAMS) {
                        System.out.println("Reached maximum team count: " + totalTeams);
                        return;
                    }

                    // Restore teamset3 players
                    restorePlayersToAllSets(teamset3, allSets);
                }

                // Restore teamset2 players
                restorePlayersToAllSets(teamset2, allSets);
            }

            // Restore teamset1 players
            restorePlayersToAllSets(teamset1, allSets);
        }

        System.out.println("Total teams generated: " + totalTeams);
    }

    // ----------------------------
    // Generate all valid teamsets for a set
    // ----------------------------
    public static List<List<List<String>>> generateAllTeamsets(List<List<String>> set) {
        List<List<List<String>>> result = new ArrayList<>();

        // Recursive backtracking
        generateTeamsetsHelper(set, new ArrayList<>(), result);

        return result;
    }

    private static void generateTeamsetsHelper(List<List<String>> set, List<List<String>> currentTeamset, List<List<List<String>>> result) {
        List<Integer> nonEmpty = new ArrayList<>();
        for (int i = 0; i < set.size(); i++) {
            if (!set.get(i).isEmpty()) nonEmpty.add(i);
        }

        if (nonEmpty.size() < 3) {
            if (!currentTeamset.isEmpty()) {
                result.add(deepCopyTeamset(currentTeamset));
            }
            return;
        }

        // Try all combinations of 3 different lists
        for (int i = 0; i < nonEmpty.size() - 2; i++) {
            for (int j = i + 1; j < nonEmpty.size() - 1; j++) {
                for (int k = j + 1; k < nonEmpty.size(); k++) {

                    int idx1 = nonEmpty.get(i);
                    int idx2 = nonEmpty.get(j);
                    int idx3 = nonEmpty.get(k);

                    // Try all combinations of picking one player from each list
                    for (String p1 : new ArrayList<>(set.get(idx1))) {
                        for (String p2 : new ArrayList<>(set.get(idx2))) {
                            for (String p3 : new ArrayList<>(set.get(idx3))) {

                                List<String> team = Arrays.asList(p1, p2, p3);

                                // Remove players temporarily
                                set.get(idx1).remove(p1);
                                set.get(idx2).remove(p2);
                                set.get(idx3).remove(p3);

                                currentTeamset.add(team);
                                generateTeamsetsHelper(set, currentTeamset, result);
                                currentTeamset.remove(currentTeamset.size() - 1);

                                // Restore players
                                set.get(idx1).add(p1);
                                set.get(idx2).add(p2);
                                set.get(idx3).add(p3);
                            }
                        }
                    }
                }
            }
        }
    }

    // ----------------------------
    // Remove all players in a teamset from all sets
    // ----------------------------
    public static void removePlayersFromAllSets(List<List<String>> teamset, List<List<List<String>>> allSets) {
        for (List<String> team : teamset) {
            for (String player : team) {
                for (List<List<String>> set : allSets) {
                    for (List<String> list : set) {
                        list.remove(player);
                    }
                }
            }
        }
    }

    // Restore players back to all sets
    public static void restorePlayersToAllSets(List<List<String>> teamset, List<List<List<String>>> allSets) {
        for (List<String> team : teamset) {
            for (String player : team) {
                for (List<List<String>> set : allSets) {
                    for (List<String> list : set) {
                        // Avoid duplicates
                        if (!list.contains(player)) {
                            list.add(player);
                        }
                    }
                }
            }
        }
    }

    // Deep copy of teamset
    public static List<List<String>> deepCopyTeamset(List<List<String>> teamset) {
        List<List<String>> copy = new ArrayList<>();
        for (List<String> team : teamset) {
            copy.add(new ArrayList<>(team));
        }
        return copy;
    }
}

