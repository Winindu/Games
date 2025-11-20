package h1;

import java.util.*;

public class RosterGeneratorFixed {

    static final int TEAM_SIZE = 3;
    static final int MAX_ROSTERS = 10;

    public static void main(String[] args) {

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

        int rosterCount = 0;

        while (rosterCount < MAX_ROSTERS) {

            List<List<String>> ts1 = createNextTeamset(set1);
            if (ts1.isEmpty()) break;
            removePlayers(ts1, allSets);

            List<List<String>> ts2 = createNextTeamset(set2);
            if (ts2.isEmpty()) { restorePlayers(ts1, allSets); break; }
            removePlayers(ts2, allSets);

            List<List<String>> ts3 = createNextTeamset(set3);
            if (ts3.isEmpty()) { restorePlayers(ts2, allSets); restorePlayers(ts1, allSets); break; }
            removePlayers(ts3, allSets);

            rosterCount++;

            System.out.println("=========== ROSTER " + rosterCount + " ===========");
            printAllTeams(ts1, ts2, ts3);
            System.out.println();

            restorePlayers(ts3, allSets);
            restorePlayers(ts2, allSets);
            restorePlayers(ts1, allSets);
        }

        System.out.println("Finished. Printed " + rosterCount + " rosters.");
    }

    public static List<List<String>> createNextTeamset(List<List<String>> sets) {
        List<List<String>> teamset = new ArrayList<>();

        List<Integer> nonEmpty;
        while (true) {
            nonEmpty = new ArrayList<>();
            for (int i = 0; i < sets.size(); i++)
                if (!sets.get(i).isEmpty()) nonEmpty.add(i);

            if (nonEmpty.size() < 3) break;

            String p1 = sets.get(nonEmpty.get(0)).remove(0);
            String p2 = sets.get(nonEmpty.get(1)).remove(0);
            String p3 = sets.get(nonEmpty.get(2)).remove(0);

            teamset.add(Arrays.asList(p1, p2, p3));
        }

        return teamset;
    }

    public static void removePlayers(List<List<String>> teamset, List<List<List<String>>> allSets) {
        for (List<String> team : teamset)
            for (String p : team)
                for (List<List<String>> group : allSets)
                    for (List<String> list : group)
                        list.remove(p);
    }

    public static void restorePlayers(List<List<String>> teamset, List<List<List<String>>> allSets) {
        for (List<String> team : teamset)
            for (String p : team)
                for (List<List<String>> group : allSets)
                    for (List<String> list : group)
                        if (!list.contains(p)) list.add(p);
    }

    public static void printAllTeams(List<List<String>> ts1, List<List<String>> ts2, List<List<String>> ts3) {
        int n = 1;
        for (List<String> t : ts1) System.out.println("Team " + (n++) + ": " + t);
        for (List<String> t : ts2) System.out.println("Team " + (n++) + ": " + t);
        for (List<String> t : ts3) System.out.println("Team " + (n++) + ": " + t);
    }
}

