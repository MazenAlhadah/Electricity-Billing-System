package electricitybilling;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;

public class AppData {

    public static final String USERS_FILE = "users.csv";
    public static final String CUSTOMERS_FILE = "customers.csv";
    public static final String READINGS_FILE = "readings.csv";
    public static final String BILLS_FILE = "bills.csv";
    public static final String TARIFF_FILE = "tariff.csv";
    public static final String COMPLAINTS_FILE = "complaints.csv";
    public static double residentialTariff = 0.8;
    public static double commercialTariff = 1.2;

    static final DateTimeFormatter DF = DateTimeFormatter.ISO_LOCAL_DATE;

    public static Map<String, String> customerNames = new LinkedHashMap<>();
    public static Map<String, String> customerRegions = new LinkedHashMap<>();
    public static Map<String, String> customerEmails = new LinkedHashMap<>();
    public static Map<String, String> customerContracts = new LinkedHashMap<>();
    public static Map<String, Boolean> customerActive = new LinkedHashMap<>();
    public static Map<String, Boolean> customerApproved = new LinkedHashMap<>();
    public static Map<String, String> customerTypes = new LinkedHashMap<>();
    public static Map<String, List<Complaint>> complaints = new LinkedHashMap<>();

    public static Map<String, User> users = new LinkedHashMap<>();

    public static List<Reading> readings = new ArrayList<>();

    public static Map<String, List<Bill>> bills = new LinkedHashMap<>();

    public static double tariff = 1.0;

    public static class User {
        public String id, username, name, role, region, password;
        public User(String id, String username, String name, String role, String region,String password) {
            this.id = id; this.username = username; this.name = name; this.role = role; this.region = region;
            this.password = password;
        }
    }

    public static class Reading {
        public String id, meter, status, submittedBy;
        public LocalDate date;
        public double value;
        public Reading(String id, String meter, LocalDate date, double value, String status, String submittedBy) {
            this.id = id; this.meter = meter; this.date = date; this.value = value; this.status = status; this.submittedBy = submittedBy;
        }
    }

    public static class Bill {
        public String id, meter;
        public double amount;
        public LocalDate due;
        public boolean paid;
        public LocalDate paidDate;
        public Bill(String id, String meter, double amount, LocalDate due, boolean paid, LocalDate paidDate) {
            this.id = id; this.meter = meter; this.amount = amount; this.due = due; this.paid = paid; this.paidDate = paidDate;
        }
    }


    public static void loadAll() {
        loadUsers();
        loadCustomers();
        loadReadings();
        loadBills();
        loadTariff();
        loadComplaints();
    }

    public static void saveAll() {
        saveUsers();
        saveCustomers();
        saveReadings();
        saveBills();
        saveTariff();
        saveComplaints();
    }

    public static void loadUsers() {
        users.clear();
        try {
            Path p = Paths.get(USERS_FILE);
            if (!Files.exists(p)) return;
            for (String line : Files.readAllLines(p)) {
                if (line.trim().isEmpty()) continue;
                String[] s = line.split(",", -1);
                if (s.length < 5) continue;
                users.put(s[0], new User(s[0], s[1], s[2], s[3], s[4],s[5]));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void saveUsers() {
        try (PrintWriter pw = new PrintWriter(USERS_FILE)) {
            for (User u : users.values()) {
                pw.println(String.join(",", safe(u.id), safe(u.username), safe(u.name), safe(u.role), safe(u.region), safe(u.password)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadCustomers() {
        customerNames.clear(); customerRegions.clear(); customerEmails.clear();
        customerContracts.clear(); customerActive.clear(); customerApproved.clear();
        customerTypes.clear();
        try {
            Path p = Paths.get(CUSTOMERS_FILE);
            if (!Files.exists(p)) return;
            for (String line : Files.readAllLines(p)) {
                if (line.trim().isEmpty()) continue;
                String[] s = line.split(",", -1);
                if (s.length < 8) continue;
                String meter = s[0];
                customerNames.put(meter, s[1]);
                customerRegions.put(meter, s[2]);
                customerContracts.put(meter, s[3]);
                customerEmails.put(meter, s[4]);
                customerTypes.put(meter, s[5]);
                customerActive.put(meter, Boolean.parseBoolean(s[6]));
                customerApproved.put(meter, Boolean.parseBoolean(s[7]));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void saveCustomers() {
        try (PrintWriter pw = new PrintWriter(CUSTOMERS_FILE)) {
            for (String meter : customerNames.keySet()) {
                String line = String.join(",",
                        safe(meter),
                        safe(customerNames.get(meter)),
                        safe(customerRegions.get(meter)),
                        safe(customerContracts.get(meter)),
                        safe(customerEmails.get(meter)),
                        safe(customerTypes.getOrDefault(meter, "RESIDENTIAL")),
                        String.valueOf(customerActive.getOrDefault(meter, false)),
                        String.valueOf(customerApproved.getOrDefault(meter, false))
                );
                pw.println(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadReadings() {
        readings.clear();
        try {
            Path p = Paths.get(READINGS_FILE);
            if (!Files.exists(p)) return;
            for (String line : Files.readAllLines(p)) {
                if (line.trim().isEmpty()) continue;
                String[] s = line.split(",", -1);
                if (s.length < 6) continue;
                Reading r = new Reading(s[0], s[1], LocalDate.parse(s[2], DF), Double.parseDouble(s[3]), s[4], s[5]);
                readings.add(r);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void saveReadings() {
        try (PrintWriter pw = new PrintWriter(READINGS_FILE)) {
            for (Reading r : readings) {
                pw.println(String.join(",",
                        safe(r.id),
                        safe(r.meter),
                        r.date.format(DF),
                        String.valueOf(r.value),
                        safe(r.status),
                        safe(r.submittedBy)
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadBills() {
        bills.clear();
        try {
            Path p = Paths.get(BILLS_FILE);
            if (!Files.exists(p)) return;
            for (String line : Files.readAllLines(p)) {
                if (line.trim().isEmpty()) continue;
                String[] s = line.split(",", -1);
                if (s.length < 6) continue;
                String id = s[0], meter = s[1];
                double amount = Double.parseDouble(s[2]);
                LocalDate due = LocalDate.parse(s[3], DF);
                boolean paid = Boolean.parseBoolean(s[4]);
                LocalDate paidDate = s[5].isEmpty() ? null : LocalDate.parse(s[5], DF);
                Bill b = new Bill(id, meter, amount, due, paid, paidDate);
                bills.computeIfAbsent(meter, k -> new ArrayList<>()).add(b);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void saveBills() {
        try (PrintWriter pw = new PrintWriter(BILLS_FILE)) {
            for (List<Bill> bl : bills.values()) {
                for (Bill b : bl) {
                    pw.println(String.join(",",
                            safe(b.id),
                            safe(b.meter),
                            String.valueOf(b.amount),
                            b.due.format(DF),
                            String.valueOf(b.paid),
                            b.paidDate == null ? "" : b.paidDate.format(DF)
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static String safe(String s) { return s == null ? "" : s.replace("\n", " ").replace("\r", ""); }

    public static void addReading(String meter, double value) {
        String id = "R-" + UUID.randomUUID().toString().substring(0, 8);
        Reading r = new Reading(id, meter, LocalDate.now(), value, "PENDING", customerNames.getOrDefault(meter, ""));
        readings.add(r);
        saveReadings();
    }

    public static boolean payBill(String billId) {
        for (List<Bill> bl : bills.values()) {
            for (Bill b : bl) {
                if (b.id.equals(billId)) {
                    b.paid = true;
                    b.paidDate = LocalDate.now();
                    saveBills();
                    return true;
                }
            }
        }
        return false;
    }

    public static Bill findBill(String billId) {
        for (List<Bill> bl : bills.values()) {
            for (Bill b : bl) {
                if (b.id.equals(billId)) return b;
            }
        }
        return null;
    }

    public static void copyCustomer(String oldMeter, String newMeter) {
        if (!customerNames.containsKey(oldMeter)) return;
        customerNames.put(newMeter, customerNames.get(oldMeter));
        customerRegions.put(newMeter, customerRegions.get(oldMeter));
        customerEmails.put(newMeter, customerEmails.get(oldMeter));
        customerContracts.put(newMeter, customerContracts.get(oldMeter));
        customerTypes.put(newMeter, customerTypes.get(oldMeter));
        customerApproved.put(newMeter, true);
        customerActive.put(newMeter, true);

        customerNames.remove(oldMeter);
        customerRegions.remove(oldMeter);
        customerEmails.remove(oldMeter);
        customerContracts.remove(oldMeter);
        customerTypes.remove(oldMeter);
        customerApproved.remove(oldMeter);
        customerActive.remove(oldMeter);

        saveCustomers();
    }

    public static Bill createBillForMeter(String meter, double consumption) {
        String id = "BILL-" + UUID.randomUUID().toString().substring(0,8);
    
    String customerType = customerTypes.getOrDefault(meter, "RESIDENTIAL");
    double tariff = customerType.equals("COMMERCIAL") ? commercialTariff : residentialTariff;
    double amount = consumption * tariff;
    
    Bill b = new Bill(id, meter, amount, LocalDate.now().plusDays(30), false, null);
    bills.computeIfAbsent(meter, k -> new ArrayList<>()).add(b);
    saveBills();
    return b;
    }

    public static double lastApprovedReadingValue(String meter) {
        double last = 0;
        for (Reading r : readings) {
            if (r.meter.equals(meter) && "APPROVED".equalsIgnoreCase(r.status)) {
                last = Math.max(last, r.value);
            }
        }
        return last;
    }

    public static void seedIfEmpty() {
        if (users.isEmpty()) {
        String aid = UUID.randomUUID().toString();
        users.put(aid, new User(aid, "admin", "MazenAlhadah", "ADMIN", "ALL", "123"));

        saveUsers();
        }
    }

    public static Map.Entry<String, Bill> findBillEntry(String billId) {
        for (Map.Entry<String, List<Bill>> e : bills.entrySet()) {
            for (Bill b : e.getValue()) {
                if (b.id.equals(billId)) return Map.entry(e.getKey(), b);
            }
        }
        return null;
    }
    public static void loadTariff() {
    try {
        Path p = Paths.get(TARIFF_FILE);
        if (!Files.exists(p)) {
            residentialTariff = 0.8;
            commercialTariff = 1.2;
            saveTariff();
            return;
        }
        
        List<String> lines = Files.readAllLines(p);
        if (lines.size() >= 1) {
            String[] s = lines.get(0).split(",");
            residentialTariff = Double.parseDouble(s[0]);
            commercialTariff = Double.parseDouble(s[1]);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    public static void saveTariff() {
        try (PrintWriter pw = new PrintWriter(TARIFF_FILE)) {
            pw.println(residentialTariff + "," + commercialTariff);
        } catch (Exception e) {
            e.printStackTrace();
        }
}
    public static class Complaint {
    public String id, meter, title, description, status, response;
    public LocalDate date;
    
    public Complaint(String id, String meter, String title, String description, 
                    String status, LocalDate date, String response) {
        this.id = id;
        this.meter = meter;
        this.title = title;
        this.description = description;
        this.status = status;
        this.date = date;
        this.response = response;
    }
}
    
    public static void loadComplaints() {
    complaints.clear();
    try {
        Path p = Paths.get(COMPLAINTS_FILE);
        if (!Files.exists(p)) return;
        for (String line : Files.readAllLines(p)) {
            if (line.trim().isEmpty()) continue;
            String[] s = line.split(",", -1);
            if (s.length < 7) continue;
            Complaint c = new Complaint(s[0], s[1], s[2], s[3], s[4], 
                                      LocalDate.parse(s[5], DF), s[6]);
            complaints.computeIfAbsent(c.meter, k -> new ArrayList<>()).add(c);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}
    
    public static String getCustomerInfo(String meter) {
    if (!customerNames.containsKey(meter)) {
        return "Customer not found";
    }
    
    return String.format(
        "Name: %s, Email: %s, Region: %s, Type: %s, Approved: %s, Active: %s",
        customerNames.get(meter),
        customerEmails.get(meter),
        customerRegions.get(meter),
        customerTypes.get(meter),
        customerApproved.get(meter),
        customerActive.get(meter)
    );
}
    

public static void saveComplaints() {
    try (PrintWriter pw = new PrintWriter(COMPLAINTS_FILE)) {
        for (List<Complaint> cl : complaints.values()) {
            for (Complaint c : cl) {
                pw.println(String.join(",",
                        safe(c.id),
                        safe(c.meter),
                        safe(c.title),
                        safe(c.description),
                        safe(c.status),
                        c.date.format(DF),
                        safe(c.response)
                ));
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

public static void addComplaint(String meter, String title, String description) {
    String id = "COMP-" + UUID.randomUUID().toString().substring(0, 8);
    Complaint c = new Complaint(id, meter, title, description, "PENDING", LocalDate.now(), "");
    complaints.computeIfAbsent(meter, k -> new ArrayList<>()).add(c);
    saveComplaints();
}

public static void updateComplaintStatus(String complaintId, String status, String response) {
    for (List<Complaint> cl : complaints.values()) {
        for (Complaint c : cl) {
            if (c.id.equals(complaintId)) {
                c.status = status;
                c.response = response;
                saveComplaints();
                return;
            }
        }
    }
}
    

public static void checkAndWarnOverdueCustomers() {
    for (String meter : customerNames.keySet()) {
        if (!customerActive.get(meter) || !customerApproved.get(meter)) {
            continue;
        }
        
        int unpaidBillsCount = 0;
        if (bills.containsKey(meter)) {
            for (Bill bill : bills.get(meter)) {
                if (!bill.paid && bill.due.isBefore(LocalDate.now())) {
                    unpaidBillsCount++;
                }
            }
        }
        
        if (unpaidBillsCount >= 3) {
            String customerName = customerNames.get(meter);
            String customerEmail = customerEmails.get(meter);
            
            String warningMessage = String.format(
                "⚠️ WARNING: Customer %s (Meter: %s) has %d overdue bills!%n" +
                "Email: %s%n" +
                "Please contact the customer immediately to settle payments.",
                customerName, meter, unpaidBillsCount, customerEmail
            );
            
            System.out.println("=== OVERDUE BILLS WARNING ===");
            System.out.println(warningMessage);
            System.out.println("Warning Date: " + LocalDate.now());
            System.out.println("=============================");
	    System.out.println(warningMessage);
	    EmailService.sendEmail(customerEmail, "Warning", warningMessage);
        }
    }
}

public static int getReadingsSinceLastPaidBill(String meter) {
    if (!bills.containsKey(meter)) {
        return 0;
    }
    
    LocalDate lastPaidDate = null;
    for (Bill bill : bills.get(meter)) {
        if (bill.paid && bill.paidDate != null) {
            if (lastPaidDate == null || bill.paidDate.isAfter(lastPaidDate)) {
                lastPaidDate = bill.paidDate;
            }
        }
    }
    
    if (lastPaidDate == null) {
        return (int) readings.stream()
                .filter(r -> r.meter.equals(meter) && "APPROVED".equals(r.status))
                .count();
    }
    
    final LocalDate finalLastPaidDate = lastPaidDate;

    return (int) readings.stream()
            .filter(r -> r.meter.equals(meter) && 
                        "APPROVED".equals(r.status) && 
                        r.date.isAfter(finalLastPaidDate))
            .count();
}
    public static void checkReadingsWithoutPayment() {
    for (String meter : customerNames.keySet()) {
        if (!customerActive.get(meter) || !customerApproved.get(meter)) {
            continue;
        }
        
        int readingsSinceLastPayment = getReadingsSinceLastPaidBill(meter);
        if (readingsSinceLastPayment >= 3) {
            String customerEmail = customerEmails.get(meter);
            String warningMessage = String.format(
                "⚠️ WARNING: Customer %s (Meter: %s) has submitted %d readings without payment!%n" +
                "Email: %s%n" +
                "Please follow up on payment status with the customer.",
                customerNames.get(meter), meter, readingsSinceLastPayment, customerEmail
            );
            
            System.out.println("=== READINGS WITHOUT PAYMENT WARNING ===");
            System.out.println(warningMessage);
            System.out.println("Warning Date: " + LocalDate.now());
            System.out.println("=======================================");
	    EmailService.sendEmail(customerEmail, "Warning", warningMessage);
        }
    }
}
}
