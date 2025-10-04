import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MobileRechargeSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Welcome to Simple Mobile Recharge System ===");

        boolean isPrepaid = askPrepaidOrPostpaid(sc);
        String mobile = askMobileNumber(sc);
        Provider provider = chooseProvider(sc);
        provider.showPlans();
        RechargeOption chosen = choosePlan(sc, provider);
        if (chosen == null) {
            System.out.println("No valid plan chosen. Exiting.");
            sc.close();
            return;
        }
        boolean amountOk = askAmount(sc, chosen);
        if (!amountOk) {
            System.out.println("Wrong recharge choose");
            sc.close();
            return;
        }
        askAndProcessPayment(sc, chosen, mobile, isPrepaid);
        sc.close();
        System.out.println("Your Recharge has been done.");
    }

    private static boolean askPrepaidOrPostpaid(Scanner sc) {
        while (true) {
            System.out.println("Choose connection type: 1 - Prepaid, 2 - Postpaid");
            String opt = sc.nextLine().trim();
            if (opt.equals("1")) return true;
            if (opt.equals("2")) return false;
            System.out.println("Invalid input. Enter 1 or 2.");
        }
    }

    private static String askMobileNumber(Scanner sc) {
        while (true) {
            System.out.print("Enter 10-digit mobile number: ");
            String num = sc.nextLine().trim();
            if (num.matches("\\d{10}")) {
                return num;
            }
            System.out.println("Invalid mobile number. Please enter exactly 10 digits.");
        }
    }

    private static Provider chooseProvider(Scanner sc) {
        System.out.println("Choose your service provider:");
        System.out.println("1 - Jio");
        System.out.println("2 - Airtel");
        System.out.println("3 - Vodafone");
        System.out.println("4 - BSNL");
        while (true) {
            System.out.print("Enter choice (1-4): ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": return new Jio();
                case "2": return new Airtel();
                case "3": return new Vodafone();
                case "4": return new BSNL();
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static RechargeOption choosePlan(Scanner sc, Provider provider) {
        while (true) {
            System.out.print("Enter the plan number you want to recharge with: ");
            String s = sc.nextLine().trim();
            try {
                int choice = Integer.parseInt(s);
                RechargeOption opt = provider.getPlanById(choice);
                if (opt != null) {
                    System.out.println("You chose: " + opt.brief());
                    return opt;
                }
            } catch (NumberFormatException e) { }
            System.out.println("Invalid plan number. Please try again.");
        }
    }

    private static boolean askAmount(Scanner sc, RechargeOption chosen) {
        System.out.print("Enter the amount of recharge you want to do: ");
        String s = sc.nextLine().trim();
        try {
            int amt = Integer.parseInt(s);
            return amt == chosen.getAmount();
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static void askAndProcessPayment(Scanner sc, RechargeOption chosen, String mobile, boolean isPrepaid) {
        System.out.println("--- Payment ---");
        System.out.print("Enter your UPI ID (example: name@upi): ");
        String upi = sc.nextLine().trim();
        while (!isValidUpi(upi)) {
            System.out.print("Invalid UPI ID. Enter again: ");
            upi = sc.nextLine().trim();
        }

        System.out.print("Enter your 4-digit UPI PIN: ");
        String pin = sc.nextLine().trim();
        while (!pin.matches("\\d{4}")) {
            System.out.print("Invalid PIN. Enter 4 digits: ");
            pin = sc.nextLine().trim();
        }

        System.out.println("Processing payment of \u20B9" + chosen.getAmount() + " from " + upi + "...");
        System.out.println("Recharge Successful!");
        System.out.println("Details:");
        System.out.println("Mobile: " + mobile + (isPrepaid ? " (Prepaid)" : " (Postpaid)"));
        System.out.println("Plan: " + chosen.brief());
        System.out.println("Amount: \u20B9" + chosen.getAmount());
        System.out.println("Payment method: UPI (" + upi + ")");
    }

    private static boolean isValidUpi(String upi) {
        return upi.contains("@") && upi.length() >= 3;
    }
}

class RechargeOption {
    private int id;
    private int amount;
    private String validity;
    private String benefits;

    public RechargeOption(int id, int amount, String validity, String benefits) {
        this.id = id;
        this.amount = amount;
        this.validity = validity;
        this.benefits = benefits;
    }

    public int getId() { return id; }
    public int getAmount() { return amount; }
    public String getValidity() { return validity; }
    public String getBenefits() { return benefits; }

    public String brief() {
        return amount + " - " + validity + " - " + benefits;
    }

    @Override
    public String toString() {
        return "[" + id + "] Rs." + amount + " | " + validity + " | " + benefits;
    }
}

abstract class Provider {
    protected String name;
    protected List<RechargeOption> plans = new ArrayList<>();

    public String getName() { return name; }

    public void showPlans() {
        System.out.println("Available plans for " + name + ":");
        for (RechargeOption r : plans) {
            System.out.println(r.toString());
        }
    }

    public RechargeOption getPlanById(int id) {
        for (RechargeOption r : plans) if (r.getId() == id) return r;
        return null;
    }
}

class Jio extends Provider {
    public Jio() {
        name = "Jio";
        plans.add(new RechargeOption(1, 239, "28 days", "Unlimited calls + 2GB/day"));
        plans.add(new RechargeOption(2, 98, "28 days", "Unlimited calls + 1GB/day"));
        plans.add(new RechargeOption(3, 349, "56 days", "Unlimited calls + 2.5GB/day + OTT"));
        plans.add(new RechargeOption(4, 149, "28 days", "Unlimited calls + 1.5GB/day"));
        plans.add(new RechargeOption(5, 49, "1 day", "1GB data + Local/Std calls"));
        plans.add(new RechargeOption(6, 599, "84 days", "Unlimited calls + 2GB/day + Prime Video"));
        plans.add(new RechargeOption(7, 399, "56 days", "Unlimited calls + 3GB/day + OTT pack"));
        plans.add(new RechargeOption(8, 19, "1 day", "200MB data"));
        plans.add(new RechargeOption(9, 11, "1 day", "Talktime top-up"));
    }
}

class Airtel extends Provider {
    public Airtel() {
        name = "Airtel";
        plans.add(new RechargeOption(1, 249, "28 days", "Unlimited calls + 2GB/day"));
        plans.add(new RechargeOption(2, 129, "28 days", "Unlimited calls + 1.5GB/day"));
        plans.add(new RechargeOption(3, 399, "84 days", "Unlimited calls + 2GB/day + OTT"));
        plans.add(new RechargeOption(4, 159, "28 days", "Unlimited calls + 1.5GB/day + Wynk"));
        plans.add(new RechargeOption(5, 69, "14 days", "1.5GB/day limited"));
        plans.add(new RechargeOption(6, 699, "365 days", "Yearly plan: Unlimited calls + 2GB/day + Premium"));
        plans.add(new RechargeOption(7, 29, "1 day", "500MB data"));
        plans.add(new RechargeOption(8, 15, "1 day", "100MB data"));
    }
}

class Vodafone extends Provider {
    public Vodafone() {
        name = "Vodafone";
        plans.add(new RechargeOption(1, 199, "28 days", "Unlimited calls + 1.5GB/day"));
        plans.add(new RechargeOption(2, 299, "56 days", "Unlimited calls + 2GB/day"));
        plans.add(new RechargeOption(3, 349, "84 days", "Unlimited calls + 1.5GB/day + OTT"));
        plans.add(new RechargeOption(4, 89, "28 days", "Unlimited calls + 0.5GB/day"));
        plans.add(new RechargeOption(5, 25, "1 day", "600MB data"));
        plans.add(new RechargeOption(6, 499, "90 days", "Unlimited calls + 3GB/day"));
    }
}

class BSNL extends Provider {
    public BSNL() {
        name = "BSNL";
        plans.add(new RechargeOption(1, 179, "28 days", "Unlimited calls + 1GB/day"));
        plans.add(new RechargeOption(2, 259, "56 days", "Unlimited calls + 1.5GB/day"));
        plans.add(new RechargeOption(3, 99, "28 days", "Unlimited calls + 0.75GB/day"));
        plans.add(new RechargeOption(4, 349, "90 days", "Unlimited calls + 2GB/day"));
        plans.add(new RechargeOption(5, 35, "1 day", "700MB data"));
        plans.add(new RechargeOption(6, 9, "1 day", "50MB data"));
    }
}
