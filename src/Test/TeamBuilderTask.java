package Test;

//package AllInOne3;

class TeamBuilderTask implements Runnable {
    private TeamBuilder builder;

    TeamBuilderTask(TeamBuilder builder) {
        this.builder = builder;
    }

    @Override
    public void run() {
        try {
            builder.formTeams();
            builder.optimizeTeams();
            System.out.println("✔ Teams formed in background thread!");
        }
        catch (Exception e) {
            System.out.println("⚠ ERROR: Team formation failed due to an internal issue.");
            System.out.println("⚠ Please check constraints, CSV quality, or try again.");
            // Optional debugging:
            // e.printStackTrace();
        }
    }
}
