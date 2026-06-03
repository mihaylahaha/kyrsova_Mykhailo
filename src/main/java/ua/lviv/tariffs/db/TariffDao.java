package ua.lviv.tariffs.db;

import ua.lviv.tariffs.model.*;
import ua.lviv.tariffs.util.LoggerUtil;

import java.sql.*;
import java.util.*;

public class TariffDao {

    private final Connection connection;

    public TariffDao(Connection connection) {
        this.connection = connection;
    }

    public void insert(Tariff t) throws SQLException {
        String sql = "INSERT INTO tariffs(id,type,name,monthly_fee,clients,minutes,data_gb,sms,network,extra1,extra2) "
                   + "VALUES(?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            fillStatement(ps, t);
            ps.executeUpdate();
            LoggerUtil.userAction("DB insert tariff id=" + t.getId());
        }
    }

    public void update(Tariff t) throws SQLException {
        String sql = "UPDATE tariffs SET type=?,name=?,monthly_fee=?,clients=?,minutes=?,"
                   + "data_gb=?,sms=?,network=?,extra1=?,extra2=? WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, typeOf(t));
            ps.setString(2, t.getName());
            ps.setDouble(3, t.getMonthlyFee());
            ps.setInt(4, t.getClients());
            ps.setInt(5, t.getMinutes());
            ps.setDouble(6, t.getDataGb());
            ps.setInt(7, t.getSms());
            ps.setString(8, t.getNetwork().name());
            ps.setString(9, extra1Of(t));
            ps.setString(10, extra2Of(t));
            ps.setString(11, t.getId().toString());
            ps.executeUpdate();
            LoggerUtil.userAction("DB update tariff id=" + t.getId());
        }
    }

    public void delete(UUID id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM tariffs WHERE id=?")) {
            ps.setString(1, id.toString());
            ps.executeUpdate();
            LoggerUtil.userAction("DB delete tariff id=" + id);
        }
    }

    public void deleteAll() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("DELETE FROM tariffs");
            LoggerUtil.userAction("DB cleared all tariffs");
        }
    }

    public List<Tariff> findAll() throws SQLException {
        List<Tariff> result = new ArrayList<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM tariffs")) {
            while (rs.next()) {
                Tariff t = fromRow(rs);
                if (t != null) result.add(t);
            }
        }
        LoggerUtil.userAction("DB loaded " + result.size() + " tariffs");
        return result;
    }

    private void fillStatement(PreparedStatement ps, Tariff t) throws SQLException {
        ps.setString(1, t.getId().toString());
        ps.setString(2, typeOf(t));
        ps.setString(3, t.getName());
        ps.setDouble(4, t.getMonthlyFee());
        ps.setInt(5, t.getClients());
        ps.setInt(6, t.getMinutes());
        ps.setDouble(7, t.getDataGb());
        ps.setInt(8, t.getSms());
        ps.setString(9, t.getNetwork().name());
        ps.setString(10, extra1Of(t));
        ps.setString(11, extra2Of(t));
    }

    private String typeOf(Tariff t) {
        if (t instanceof PrepaidTariff) return "PREPAID";
        if (t instanceof PostpaidTariff) return "POSTPAID";
        if (t instanceof UnlimitedTariff) return "UNLIMITED";
        return "UNKNOWN";
    }

    private String extra1Of(Tariff t) {
        if (t instanceof PrepaidTariff p) return String.valueOf(p.getTopUpBonusPercent());
        if (t instanceof PostpaidTariff p) return String.valueOf(p.getContractMonths());
        if (t instanceof UnlimitedTariff u) return String.valueOf(u.getFairUseGb());
        return "";
    }

    private String extra2Of(Tariff t) {
        if (t instanceof UnlimitedTariff u) return String.valueOf(u.getThrottleMbps());
        return "";
    }

    private Tariff fromRow(ResultSet rs) throws SQLException {
        UUID id = UUID.fromString(rs.getString("id"));
        String type = rs.getString("type");
        String name = rs.getString("name");
        double fee = rs.getDouble("monthly_fee");
        int clients = rs.getInt("clients");
        int minutes = rs.getInt("minutes");
        double dataGb = rs.getDouble("data_gb");
        int sms = rs.getInt("sms");
        NetworkType network = NetworkType.valueOf(rs.getString("network"));
        String extra1 = rs.getString("extra1");
        String extra2 = rs.getString("extra2");

        return switch (type) {
            case "PREPAID" -> new PrepaidTariff(id, name, fee, clients, minutes, dataGb, sms,
                    network, extra1.isBlank() ? 0 : Integer.parseInt(extra1));
            case "POSTPAID" -> new PostpaidTariff(id, name, fee, clients, minutes, dataGb, sms,
                    network, extra1.isBlank() ? 0 : Integer.parseInt(extra1));
            case "UNLIMITED" -> new UnlimitedTariff(id, name, fee, clients, minutes, dataGb, sms,
                    network,
                    extra1.isBlank() ? 0.0 : Double.parseDouble(extra1),
                    extra2.isBlank() ? 0 : Integer.parseInt(extra2));
            default -> {
                LoggerUtil.warn("Unknown tariff type in DB: " + type);
                yield null;
            }
        };
    }
}
