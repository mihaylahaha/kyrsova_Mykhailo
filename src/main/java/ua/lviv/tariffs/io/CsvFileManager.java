package ua.lviv.tariffs.io;

import ua.lviv.tariffs.model.*;
import ua.lviv.tariffs.repository.TariffRepository;
import ua.lviv.tariffs.util.LoggerUtil;

import java.io.*;
import java.util.Locale;

public class CsvFileManager {

    private static final String HEADER = "type;name;monthlyFee;clients;minutes;dataGb;sms;network;extra1;extra2";

    public void saveTariffs(TariffRepository repo, String filename) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            out.println(HEADER);
            for (Tariff t : repo.all()) {
                out.println(toCsvLine(t));
            }
        }
    }

    public void loadTariffs(TariffRepository repo, String filename) throws IOException {
        repo.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                Tariff t = parseLine(line);
                if (t != null) repo.add(t);
            }
        }
    }

    private String toCsvLine(Tariff t) {
        String type;
        String extra1 = "";
        String extra2 = "";
        if (t instanceof PrepaidTariff p) {
            type = "PREPAID";
            extra1 = String.valueOf(p.getTopUpBonusPercent());
        } else if (t instanceof PostpaidTariff p) {
            type = "POSTPAID";
            extra1 = String.valueOf(p.getContractMonths());
        } else if (t instanceof UnlimitedTariff u) {
            type = "UNLIMITED";
            extra1 = String.valueOf(u.getFairUseGb());
            extra2 = String.valueOf(u.getThrottleMbps());
        } else {
            type = "UNKNOWN";
        }
        return String.join(";",
                type, t.getName(),
                String.format(Locale.US, "%.2f", t.getMonthlyFee()),
                String.valueOf(t.getClients()),
                String.valueOf(t.getMinutes()),
                String.format(Locale.US, "%.2f", t.getDataGb()),
                String.valueOf(t.getSms()),
                t.getNetwork().name(),
                extra1, extra2);
    }

    private Tariff parseLine(String line) {
        try {
            String[] p = line.split(";", -1);
            String type = p[0];
            String name = p[1];
            double fee = Double.parseDouble(p[2]);
            int clients = Integer.parseInt(p[3]);
            int minutes = Integer.parseInt(p[4]);
            double dataGb = Double.parseDouble(p[5]);
            int sms = Integer.parseInt(p[6]);
            NetworkType network = NetworkType.valueOf(p[7]);
            String extra1 = p.length > 8 ? p[8] : "";
            String extra2 = p.length > 9 ? p[9] : "";

            return switch (type) {
                case "PREPAID" -> new PrepaidTariff(name, fee, clients, minutes, dataGb, sms,
                        network, Integer.parseInt(extra1));
                case "POSTPAID" -> new PostpaidTariff(name, fee, clients, minutes, dataGb, sms,
                        network, Integer.parseInt(extra1));
                case "UNLIMITED" -> new UnlimitedTariff(name, fee, clients, minutes, dataGb, sms,
                        network, Double.parseDouble(extra1), Integer.parseInt(extra2));
                default -> null;
            };
        } catch (Exception e) {
            LoggerUtil.warn("Cannot parse CSV line: " + line);
            return null;
        }
    }
}
