package Bitcoins;

import java.io.*;
import java.util.*;

public class CryptoPortfolioTracker {

    static final String TRADE_FILE = "data/trades.csv";
    static final String PRICE_FILE = "data/prices.csv";

    public static void main(String[] args) throws Exception {

        setupFiles();   // create csv automatically

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Crypto Portfolio Tracker =====");
            System.out.println("1. Add Trade");
            System.out.println("2. Show Holdings");
            System.out.println("3. Exit");
            System.out.print("Choice: ");

            int ch = Integer.parseInt(sc.nextLine());

            if (ch == 1) addTrade(sc);
            else if (ch == 2) showHoldings();

            else if (ch == 3) break;
        }
    }

    /* ---------- CREATE FILES ---------- */
    static void setupFiles() throws Exception {

        new File("data").mkdir();

        if (!new File(TRADE_FILE).exists())
            new File(TRADE_FILE).createNewFile();

        if (!new File(PRICE_FILE).exists()) {
            FileWriter fw = new FileWriter(PRICE_FILE);
            fw.write("BTC,35000\n");
            fw.write("ETH,2000\n");
            fw.close();
        }
    }

    /* ---------- ADD TRADE ---------- */
    static void addTrade(Scanner sc) throws Exception {
    	
    	System.out.println("Name: ");
    	String name = sc.nextLine();

        System.out.print("Symbol: ");
        String symbol = sc.nextLine().toUpperCase();

        System.out.print("Quantity: ");
        int qty = Integer.parseInt(sc.nextLine());

        System.out.print("Price: ");
        double price = Double.parseDouble(sc.nextLine());

        FileWriter fw = new FileWriter(TRADE_FILE, true);
        fw.write(name + "," +symbol + "," + qty + "," + price + "\n");
        fw.close();

        System.out.println("Trade saved!");
    }

    /* ---------- SHOW HOLDINGS ---------- */
    static void showHoldings() throws Exception {

        BufferedReader br = new BufferedReader(new FileReader(TRADE_FILE));
        String line;

        Map<String, Integer> qtyMap = new HashMap<>();
        Map<String, Double> costMap = new HashMap<>();

        while ((line = br.readLine()) != null) {

            String[] p = line.split(",");
            if (p.length < 4) continue;

            String name = p[0].trim();
            String symbol = p[1].trim().toUpperCase();
            int qty = Integer.parseInt(p[2].trim());
            double price = Double.parseDouble(p[3].trim());

            String key = name + "-" + symbol;

            qtyMap.put(key, qtyMap.getOrDefault(key, 0) + qty);
            costMap.put(key, costMap.getOrDefault(key, 0.0) + qty * price);
        }
        br.close();

        BufferedReader br2 = new BufferedReader(new FileReader(PRICE_FILE));
        Map<String, Double> priceMap = new HashMap<>();

        while ((line = br2.readLine()) != null) {
            String[] p = line.split(",");
            priceMap.put(p[0], Double.parseDouble(p[1]));
        }
        br2.close();

        System.out.println("\nName\tSymbol\tQty\tPnL");

        for (String key : qtyMap.keySet()) {

            String[] parts = key.split("-");
            String name = parts[0];
            String symbol = parts[1];

            int qty = qtyMap.get(key);
            double avg = costMap.get(key) / qty;

            Double current = priceMap.get(symbol);
            if (current == null) {
                System.out.println("Price not available for " + symbol);
                continue;
            }

            double pnl = qty * (current - avg);
            System.out.println(name + "\t" + symbol + "\t" + qty + "\t" + pnl);
        }
    }
}
