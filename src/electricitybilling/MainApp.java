package electricitybilling;


public class MainApp {
    public static void main(String[] args) {

        AppData.loadAll();

        
        AppData.seedIfEmpty();

        System.out.println("=== Tariff Check ===");

        System.out.println("Residential Tariff: " + AppData.residentialTariff);
        System.out.println("Commercial Tariff: " + AppData.commercialTariff);
        System.out.println("Tariff File Exists: " + java.nio.file.Files.exists(java.nio.file.Paths.get("tariff.csv")));
        System.out.println("Loaded users: " + AppData.users.size());
        for (AppData.User u : AppData.users.values()) {
            System.out.println("User: " + u.name + " - Role: " + u.role);
        }
        java.awt.EventQueue.invokeLater(() -> {
            new RoleSelectionFrame().setVisible(true);
        });
        
        AppData.checkAndWarnOverdueCustomers();
        AppData.checkReadingsWithoutPayment();
    }
}
