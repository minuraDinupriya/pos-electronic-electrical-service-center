package edu.icet.crm;

public class AppInitializer {
    public static void main(String[] args) {
        if (args.length == 1 && "--create-owner".equals(args[0])) {
            if (!OwnerSetup.run(System.console(), System.err)) {
                System.exit(1);
            }
            return;
        }
        Main.main(args);
    }
}
