package ua.lviv.tariffs.repository;

import ua.lviv.tariffs.db.TariffDao;
import ua.lviv.tariffs.model.Tariff;
import ua.lviv.tariffs.util.LoggerUtil;

import java.sql.SQLException;
import java.util.*;

public class TariffRepository {

    private final Map<UUID, Tariff> store = new LinkedHashMap<>();
    private final TariffDao dao;

    public TariffRepository(TariffDao dao) {
        this.dao = dao;
        loadFromDb();
    }

    private void loadFromDb() {
        try {
            for (Tariff t : dao.findAll()) {
                store.put(t.getId(), t);
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to load tariffs from database", e);
        }
    }

    public void add(Tariff tariff) {
        store.put(tariff.getId(), tariff);
        try {
            dao.insert(tariff);
        } catch (SQLException e) {
            LoggerUtil.error("Failed to insert tariff", e);
        }
    }

    public void remove(UUID id) {
        store.remove(id);
        try {
            dao.delete(id);
        } catch (SQLException e) {
            LoggerUtil.error("Failed to delete tariff", e);
        }
    }

    public void update(Tariff tariff) {
        try {
            dao.update(tariff);
        } catch (SQLException e) {
            LoggerUtil.error("Failed to update tariff", e);
        }
    }

    public Collection<Tariff> all() {
        return Collections.unmodifiableCollection(store.values());
    }

    public Tariff findById(UUID id) {
        return store.get(id);
    }

    public void clear() {
        store.clear();
        try {
            dao.deleteAll();
        } catch (SQLException e) {
            LoggerUtil.error("Failed to clear tariffs", e);
        }
    }

    public boolean isEmpty() {
        return store.isEmpty();
    }

    public int size() {
        return store.size();
    }
}
