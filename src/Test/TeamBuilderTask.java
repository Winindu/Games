package Test;
import java.util.logging.*;

//package AllInOne3;

class TeamBuilderTask implements Runnable {
    private static final Logger logger = Logger.getLogger(TeamBuilderTask.class.getName());

    private TeamBuilder builder;

    TeamBuilderTask(TeamBuilder builder) {
        this.builder = builder;
        logger.info("TeamBuilderTask initialized with TeamBuilder instance.");

    }

    @Override
    public void run() {
        logger.info("TeamBuilderTask thread started.");

        try {
            builder.formTeams();
            logger.info("formTeams() executed successfully.");

            builder.optimizeTeams();
            logger.info("optimizeTeams() executed successfully.");
            System.out.println("✔ Teams formed in background thread!");

            System.out.println("✔ Teams formed in background thread!");
        }
        catch (Exception e) {
            System.out.println("⚠ ERROR: Team formation failed due to an internal issue.");
            System.out.println("⚠ Please check constraints, CSV quality, or try again.");
            // Optional debugging:
            // e.printStackTrace();
            logger.log(Level.SEVERE, "Exception during team formation thread execution.", e);

        }
    }
}
