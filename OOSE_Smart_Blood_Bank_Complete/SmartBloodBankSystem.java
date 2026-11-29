import java.util.*;

/**
 * Complete Prototype of the Smart Blood Bank & Emergency Donor Finder (CS25C10 - OOSE).
 * Implements donor registration with eligibility checks, 90-day cooldown rule,
 * live 8-group stock, low-stock alerts, emergency allocation, and 10 km SOS fallback.
 */
public class SmartBloodBankSystem {
    static final String[] GROUPS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
    static final double SOS_RADIUS_KM = 10.0;
    static final int MIN_AGE = 18, MAX_AGE = 65;
    static final double MIN_WEIGHT_KG = 50.0;
    static final int LOW_STOCK_LIMIT = 5;

    static final Map<String, List<String>> COMPATIBLE_DONORS = new LinkedHashMap<>();
    static {
        COMPATIBLE_DONORS.put("O-", List.of("O-"));
        COMPATIBLE_DONORS.put("O+", List.of("O+", "O-"));
        COMPATIBLE_DONORS.put("A-", List.of("A-", "O-"));
        COMPATIBLE_DONORS.put("A+", List.of("A+", "A-", "O+", "O-"));
        COMPATIBLE_DONORS.put("B-", List.of("B-", "O-"));
        COMPATIBLE_DONORS.put("B+", List.of("B+", "B-", "O+", "O-"));
        COMPATIBLE_DONORS.put("AB-", List.of("AB-", "A-", "B-", "O-"));
        COMPATIBLE_DONORS.put("AB+", List.of(GROUPS));
    }

    private final Map<String, Integer> bloodStock = new LinkedHashMap<>();
    private final List<BloodDonor> donors = new ArrayList<>();
    private final Scanner input = new Scanner(System.in);

    public SmartBloodBankSystem() {
        for (String g : GROUPS) bloodStock.put(g, 0);
    }

    public void registerDonor(String id, String name, String group, String city, int age,
                              double weight, int daysSinceLast, double distanceKm)
            throws InvalidRecordException {
        if (id.isEmpty()) throw new InvalidRecordException("Donor ID cannot be empty.");
        for (BloodDonor d : donors)
            if (d.getDonorId().equals(id)) throw new InvalidRecordException("Donor ID " + id + " already exists.");
        if (!bloodStock.containsKey(group)) throw new InvalidRecordException("Unknown blood group " + group + ".");
        if (age < MIN_AGE || age > MAX_AGE)
            throw new InvalidRecordException("Donor age must be between 18 and 65 years.");
        if (weight < MIN_WEIGHT_KG)
            throw new InvalidRecordException("Donor weight must be at least 50 kg.");
        if (daysSinceLast < 0)
            throw new InvalidRecordException("Days since last donation cannot be negative.");
        if (distanceKm < 0)
            throw new InvalidRecordException("Distance cannot be negative.");
        donors.add(new BloodDonor(id, name, group, city, daysSinceLast, distanceKm));
    }

    public void setAvailability(String id, boolean available) throws InvalidRecordException {
        findDonor(id).setAvailable(available);
    }

    public void addStock(String group, int units) throws InvalidRecordException {
        checkGroup(group);
        if (units <= 0) throw new InvalidRecordException("Units must be a positive number.");
        bloodStock.put(group, bloodStock.get(group) + units);
    }

    public void displayStock() {
        System.out.println("\n--- LIVE BLOOD STOCK (8 groups) ---");
        for (String g : GROUPS) System.out.printf("%-4s: %d unit(s)%n", g, bloodStock.get(g));
    }

    public void showLowStock() {
        System.out.println("\n--- LOW-STOCK ALERTS (< 5 units) ---");
        boolean found = false;
        for (String g : GROUPS) {
            if (bloodStock.get(g) < LOW_STOCK_LIMIT) {
                System.out.println("LOW STOCK: " + g + " has " + bloodStock.get(g) + " unit(s).");
                found = true;
            }
        }
        if (!found) System.out.println("All blood groups are at or above 5 units.");
    }

    public void emergencyRequest(String hospital, String group, int units) throws InvalidRecordException {
        checkGroup(group);
        if (units <= 0) throw new InvalidRecordException("Requested units must be a positive number.");
        int available = bloodStock.get(group);
        if (available >= units) {
            bloodStock.put(group, available - units);
            System.out.println("[ALLOCATED] " + units + " unit(s) of " + group + " reserved for " + hospital + ".");
            return;
        }
        System.out.println("[SOS BROADCAST] Only " + available + " unit(s) of " + group
                + " in stock. Alerting compatible donors within " + (int) SOS_RADIUS_KM + " km:");
        int notified = 0;
        for (BloodDonor d : donors) {
            if (COMPATIBLE_DONORS.get(group).contains(d.getBloodGroup())
                    && d.isEligible() && d.isAvailable() && d.getDistanceKm() <= SOS_RADIUS_KM) {
                System.out.printf(" -> Notified %s (%s, %.1f km)%n", d.getName(), d.getCity(), d.getDistanceKm());
                notified++;
            }
        }
        if (notified == 0) System.out.println(" No eligible compatible donor found within 10 km.");
    }

    private void checkGroup(String group) throws InvalidRecordException {
        if (!bloodStock.containsKey(group)) throw new InvalidRecordException("Unknown blood group " + group + ".");
    }

    private BloodDonor findDonor(String id) throws InvalidRecordException {
        for (BloodDonor d : donors) if (d.getDonorId().equals(id)) return d;
        throw new InvalidRecordException("No donor with ID " + id + ".");
    }

    private String prompt(String message) {
        System.out.print(message);
        if (!input.hasNextLine()) {
            System.out.println("\n[INPUT ENDED] Exiting.");
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    private static int toInt(String text, String label) throws InvalidRecordException {
        try { return Integer.parseInt(text); }
        catch (NumberFormatException e) { throw new InvalidRecordException(label + " must be a whole number."); }
    }

    private static double toDouble(String text, String label) throws InvalidRecordException {
        try { return Double.parseDouble(text); }
        catch (NumberFormatException e) { throw new InvalidRecordException(label + " must be a number."); }
    }

    private void printMenu() {
        System.out.println("\n1. Register donor");
        System.out.println("2. Toggle donor availability (Available / Busy)");
        System.out.println("3. Display live blood stock");
        System.out.println("4. Add collected blood units");
        System.out.println("5. Emergency blood request (stock or SOS)");
        System.out.println("6. Low-stock alerts");
        System.out.println("7. Exit");
    }

    public void run() {
        System.out.println("=== Smart Blood Bank & Emergency Donor Finder ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Enter choice (1-7): ");
            try {
                switch (choice) {
                    case "1":
                        registerDonor(prompt("Donor ID: "), prompt("Name: "), prompt("Blood group: ").toUpperCase(),
                                prompt("City: "), toInt(prompt("Age: "), "Age"),
                                toDouble(prompt("Weight (kg): "), "Weight"),
                                toInt(prompt("Days since last donation: "), "Days since last donation"),
                                toDouble(prompt("Distance from hospital (km): "), "Distance"));
                        System.out.println("[SUCCESS] Donor registered.");
                        break;
                    case "2":
                        String id = prompt("Donor ID: ");
                        String status = prompt("Status (A = Available, B = Busy): ").toUpperCase();
                        if (!status.equals("A") && !status.equals("B"))
                            throw new InvalidRecordException("Status must be A or B.");
                        setAvailability(id, status.equals("A"));
                        System.out.println("[SUCCESS] Donor " + id + " is now " + (status.equals("A") ? "Available" : "Busy") + ".");
                        break;
                    case "3":
                        displayStock();
                        break;
                    case "4":
                        String g = prompt("Blood group: ").toUpperCase();
                        addStock(g, toInt(prompt("Units collected: "), "Units"));
                        System.out.println("[SUCCESS] Stock updated for " + g + ".");
                        break;
                    case "5":
                        String hospital = prompt("Hospital name: ");
                        String bg = prompt("Required blood group: ").toUpperCase();
                        int units = toInt(prompt("Units required: "), "Units");
                        emergencyRequest(hospital, bg, units);
                        break;
                    case "6":
                        showLowStock();
                        break;
                    case "7":
                        System.out.println("Exiting. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("[INVALID] Choose a number from 1 to 7.");
                }
            } catch (InvalidRecordException e) {
                System.out.println("[INVALID RECORD] " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new SmartBloodBankSystem().run();
    }
}

class InvalidRecordException extends Exception {
    public InvalidRecordException(String message) { super(message); }
}

class BloodDonor {
    private final String donorId, name, bloodGroup, city;
    private final int daysSinceLastDonation;
    private final double distanceKm;
    private boolean available = true;

    public BloodDonor(String donorId, String name, String bloodGroup, String city,
                      int daysSinceLastDonation, double distanceKm) {
        this.donorId = donorId;
        this.name = name;
        this.bloodGroup = bloodGroup;
        this.city = city;
        this.daysSinceLastDonation = daysSinceLastDonation;
        this.distanceKm = distanceKm;
    }

    public boolean isEligible() { return daysSinceLastDonation >= 90; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getBloodGroup() { return bloodGroup; }
    public String getCity() { return city; }
    public String getName() { return name; }
    public String getDonorId() { return donorId; }
    public double getDistanceKm() { return distanceKm; }
}
