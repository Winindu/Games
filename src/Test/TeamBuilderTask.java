package Test;

//package AllInOne3;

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
