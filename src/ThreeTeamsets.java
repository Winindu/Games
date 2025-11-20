import java.util.*;

public class ThreeTeamsets {

    public static void main(String[] args) {
        // ----------------------------
        // Example lists (different sizes)
        // ----------------------------
        ArrayList<String> A = new ArrayList<>(Arrays.asList(
                "P1","P2","P3","P4","P5","P6","P7","P8","P9","P10","P11","P12","P13","P14","P15","P16","P17","P18","P19","P20"));
        ArrayList<String> B = new ArrayList<>(Arrays.asList(
                "P21","P22","P23","P24","P25","P26","P27","P28","P29","P30","P31","P32","P33","P34","P35","P36","P37"));
        ArrayList<String> C = new ArrayList<>(Arrays.asList(
                "P38","P39","P40","P41","P42","P43","P44","P45","P46","P47","P48","P49","P50","P51","P52","P53","P54","P55"));
        ArrayList<String> D = new ArrayList<>(Arrays.asList(
                "P56","P57","P58","P59","P60","P61","P62","P63","P64","P65","P66","P67","P68"));
        ArrayList<String> E = new ArrayList<>(Arrays.asList(
                "P69","P70","P71","P72","P73","P74","P75","P76","P77","P78","P79","P80","P81","P82","P83","P84","P85","P86","P87","P88","P89","P90","P91","P92","P93","P94","P95","P96","P97","P98","P99","P100"));

        ArrayList<String> X0 = new ArrayList<>(Arrays.asList(
                "P1","P5","P9","P13","P17","P21","P25","P29","P33","P37","P41","P45","P49","P53","P57","P61","P65","P69","P73","P77"));
        ArrayList<String> X1 = new ArrayList<>(Arrays.asList(
                "P2","P6","P10","P14","P18","P22","P26","P30","P34","P38","P42","P46","P50","P54","P58","P62","P66","P70","P74"));
        ArrayList<String> X2 = new ArrayList<>(Arrays.asList(
                "P3","P7","P11","P15","P19","P23","P27","P31","P35","P39","P43","P47","P51","P55","P59","P63","P67","P71","P75","P79"));
        ArrayList<String> X3 = new ArrayList<>(Arrays.asList(
                "P4","P8","P12","P16","P20","P24","P28","P32","P36","P40","P44","P48","P52","P56","P60","P64","P68","P72","P76","P80","P84","P88"));
        ArrayList<String> X4 = new ArrayList<>(Arrays.asList(
                "P81","P82","P83","P85","P86","P87","P89","P90","P91","P92","P93","P94","P95","P96","P97","P98","P99","P100"));

        ArrayList<String> Y0 = new ArrayList<>(Arrays.asList(
                "P1","P2","P3","P4","P5","P21","P22","P23","P24","P25","P41","P42","P43","P44","P45","P61","P62","P63","P64","P65"));
        ArrayList<String> Y1 = new ArrayList<>(Arrays.asList(
                "P6","P7","P8","P9","P10","P26","P27","P28","P29","P30","P46","P47","P48","P49","P50","P66","P67","P68","P69"));
        ArrayList<String> Y2 = new ArrayList<>(Arrays.asList(
                "P11","P12","P13","P14","P15","P31","P32","P33","P34","P35","P51","P52","P53","P54","P55","P70","P71"));
        ArrayList<String> Y3 = new ArrayList<>(Arrays.asList(
                "P16","P17","P18","P19","P20","P36","P37","P38","P39","P40","P56","P57","P58","P59","P60","P72","P73"));
        ArrayList<String> Y4 = new ArrayList<>(Arrays.asList(
                "P74","P75","P76","P77","P78","P79","P80","P81","P82","P83","P84","P85","P86","P87","P88","P89","P90","P91","P92","P93","P94","P95","P96","P97","P98","P99","P100"));

        List<List<String>> set1 = Arrays.asList(A, B, C, D, E);
        List<List<String>> set2 = Arrays.asList(X0, X1, X2, X3, X4);
        List<List<String>> set3 = Arrays.asList(Y0, Y1, Y2, Y3, Y4);

        List<List<List<String>>> allSets = Arrays.asList(set1, set2, set3);

        // ----------------------------
        // Generate teamsets sequentially
        // ----------------------------
        List<List<String>> teamset1 = generateTeamset(set1, allSets);
        List<List<String>> teamset2 = generateTeamset(set2, allSets);
        List<List<String>> teamset3 = generateTeamset(set3, allSets);

        // ----------------------------
        // Print all 3 teamsets
        // ----------------------------
        printTeamset("Teamset 1 (A–E)", teamset1);
        printTeamset("Teamset 2 (X0–X4)", teamset2);
        printTeamset("Teamset 3 (Y0–Y4)", teamset3);
    }

    // ======================================================
    // Form one teamset from a given 5-arraylist set
    // ======================================================
    public static List<List<String>> generateTeamset(List<List<String>> baseSet, List<List<List<String>>> allSets) {
        List<List<String>> teams = new ArrayList<>();
        Random rand = new Random();

        while (true) {
            List<Integer> nonEmpty = new ArrayList<>();
            for (int i = 0; i < baseSet.size(); i++) {
                if (!baseSet.get(i).isEmpty()) nonEmpty.add(i);
            }

            if (nonEmpty.size() < 3) break; // cannot form more teams

            // Pick first 3 non-empty lists (could shuffle if you want randomness)
            Collections.shuffle(nonEmpty);

            int i1 = nonEmpty.get(0);
            int i2 = nonEmpty.get(1);
            int i3 = nonEmpty.get(2);

            // Pick one random player from each list
            String p1 = baseSet.get(i1).get(rand.nextInt(baseSet.get(i1).size()));
            String p2 = baseSet.get(i2).get(rand.nextInt(baseSet.get(i2).size()));
            String p3 = baseSet.get(i3).get(rand.nextInt(baseSet.get(i3).size()));

            List<String> team = Arrays.asList(p1, p2, p3);
            teams.add(team);

            // Remove players from ALL sets
            removeFromAllSets(p1, allSets);
            removeFromAllSets(p2, allSets);
            removeFromAllSets(p3, allSets);
        }

        return teams;
    }

    // Remove a player from ALL 15 lists
    public static void removeFromAllSets(String player, List<List<List<String>>> allSets) {
        for (List<List<String>> set : allSets) {
            for (List<String> list : set) {
                list.remove(player);
            }
        }
    }

    // Print teamset nicely
    public static void printTeamset(String title, List<List<String>> teamset) {
        System.out.println("=== " + title + " ===");
        for (int i = 0; i < teamset.size(); i++) {
            System.out.println("Team " + (i+1) + ": " + teamset.get(i));
        }
        System.out.println();
    }
}