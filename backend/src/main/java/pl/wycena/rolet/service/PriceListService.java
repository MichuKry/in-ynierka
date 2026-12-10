package pl.wycena.rolet.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import pl.wycena.rolet.model.PriceListItem;

import java.util.List;
import java.util.Optional;

// odczyt cennika z PostgreSQL
@Service
public class PriceListService {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<PriceListItem> ROW_MAPPER = (rs, rowNum) -> {
        PriceListItem item = new PriceListItem();
        item.setId(rs.getLong("id"));
        item.setCategory(rs.getString("category"));
        item.setName(rs.getString("name"));
        item.setDescription(rs.getString("description"));
        item.setPa39Price(rs.getBigDecimal("pa39_price"));
        item.setPa43Price(rs.getBigDecimal("pa43_price"));
        item.setPriceType(rs.getString("price_type"));

        int torque = rs.getInt("torque_nm");
        item.setTorqueNm(rs.wasNull() ? null : torque);

        item.setColorGroup(rs.getString("color_group"));

        int boxHeight = rs.getInt("box_height_mm");
        item.setBoxHeightMm(rs.wasNull() ? null : boxHeight);

        return item;
    };

    public PriceListService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // aktywne pozycje wybranej kategorii
    public List<PriceListItem> findByCategory(String category) {
        String sql = """
                SELECT id, category, name, description, pa39_price, pa43_price, price_type,
                       torque_nm, color_group, box_height_mm
                FROM price_list_items
                WHERE active = TRUE AND category = ?
                ORDER BY id
                """;
        return jdbcTemplate.query(sql, ROW_MAPPER, category);
    }

    // wszystkie aktywne pozycje cennika
    public List<PriceListItem> findAllActive() {
        String sql = """
                SELECT id, category, name, description, pa39_price, pa43_price, price_type,
                       torque_nm, color_group, box_height_mm
                FROM price_list_items
                WHERE active = TRUE
                ORDER BY category, id
                """;
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    // pozycja cennika po kategorii i nazwie
    public Optional<PriceListItem> findByCategoryAndName(String category, String name) {
        String sql = """
                SELECT id, category, name, description, pa39_price, pa43_price, price_type,
                       torque_nm, color_group, box_height_mm
                FROM price_list_items
                WHERE active = TRUE AND category = ? AND name = ?
                """;
        List<PriceListItem> rows = jdbcTemplate.query(sql, ROW_MAPPER, category, name);
        return rows.stream().findFirst();
    }

    // dopłata kolorystyczna dla grupy wybranego koloru
    public Optional<PriceListItem> findColorSurcharge(String colorName) {
        Optional<PriceListItem> color = findByCategoryAndName("kolory", colorName);
        if (color.isEmpty() || color.get().getColorGroup() == null) {
            return Optional.empty();
        }
        return findByCategoryAndName("kolory_ceny", color.get().getColorGroup());
    }

    // najsłabszy aktywny silnik o wymaganym momencie (Nm)
    public Optional<PriceListItem> findMotorByTorqueNm(int torqueNm) {
        String sql = """
                SELECT id, category, name, description, pa39_price, pa43_price, price_type,
                       torque_nm, color_group, box_height_mm
                FROM price_list_items
                WHERE active = TRUE AND category = 'silniki' AND torque_nm >= ?
                ORDER BY torque_nm ASC
                LIMIT 1
                """;
        List<PriceListItem> rows = jdbcTemplate.query(sql, ROW_MAPPER, torqueNm);
        return rows.stream().findFirst();
    }
}
