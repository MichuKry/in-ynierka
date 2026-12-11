package pl.wycena.rolet.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import pl.wycena.rolet.model.Client;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;

// obsługa bazy kontrahentów w PostgreSQL
@Service
public class ClientService {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Client> ROW_MAPPER = (rs, rowNum) -> {
        Client client = new Client();
        client.setId(rs.getLong("id"));
        client.setCompanyName(rs.getString("company_name"));
        client.setFirstName(rs.getString("first_name"));
        client.setLastName(rs.getString("last_name"));
        client.setNip(rs.getString("nip"));
        client.setStreet(rs.getString("street"));
        client.setPostalCode(rs.getString("postal_code"));
        client.setCountry(rs.getString("country"));
        client.setCity(rs.getString("city"));
        client.setPhone(rs.getString("phone"));
        client.setEmail(rs.getString("email"));
        client.setArchived(rs.getBoolean("archived"));
        client.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        return client;
    };

    public ClientService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // lista aktywnych kontrahentów
    public List<Client> findAll() {
        String sql = """
                SELECT id, company_name, first_name, last_name, nip, street,
                       postal_code, country, city, phone, email, archived, created_at
                FROM clients
                WHERE archived = FALSE
                ORDER BY id
                """;
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    // pobranie kontrahenta po id
    public Client findById(Long id) {
        String sql = """
                SELECT id, company_name, first_name, last_name, nip, street,
                       postal_code, country, city, phone, email, archived, created_at
                FROM clients
                WHERE id = ?
                """;
        List<Client> rows = jdbcTemplate.query(sql, ROW_MAPPER, id);
        if (rows.isEmpty()) {
            throw new NoSuchElementException("Nie znaleziono klienta o id: " + id);
        }
        return rows.get(0);
    }

    // utworzenie nowego kontrahenta
    public Client create(Client client) {
        String country = client.getCountry() != null && !client.getCountry().isBlank()
                ? client.getCountry()
                : "Polska";
        String sql = """
                INSERT INTO clients (company_name, first_name, last_name, nip, street,
                                     postal_code, country, city, phone, email)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        Long id = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                client.getCompanyName(),
                client.getFirstName(),
                client.getLastName(),
                client.getNip(),
                client.getStreet(),
                client.getPostalCode(),
                country,
                client.getCity(),
                client.getPhone(),
                client.getEmail()
        );
        return findById(id);
    }

    // aktualizacja danych kontrahenta
    public Client update(Long id, Client client) {
        String country = client.getCountry() != null && !client.getCountry().isBlank()
                ? client.getCountry()
                : "Polska";
        String sql = """
                UPDATE clients
                SET company_name = ?, first_name = ?, last_name = ?, nip = ?,
                    street = ?, postal_code = ?, country = ?, city = ?, phone = ?, email = ?
                WHERE id = ? AND archived = FALSE
                """;
        int updated = jdbcTemplate.update(
                sql,
                client.getCompanyName(),
                client.getFirstName(),
                client.getLastName(),
                client.getNip(),
                client.getStreet(),
                client.getPostalCode(),
                country,
                client.getCity(),
                client.getPhone(),
                client.getEmail(),
                id
        );
        if (updated == 0) {
            throw new NoSuchElementException("Nie znaleziono aktywnego klienta o id: " + id);
        }
        return findById(id);
    }

    // usunięcie klienta albo archiwizacja przy powiązanych ofertach
    public void delete(Long id) {
        findById(id);
        Integer offersCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM offers WHERE client_id = ?",
                Integer.class,
                id
        );
        if (offersCount != null && offersCount > 0) {
            jdbcTemplate.update("UPDATE clients SET archived = TRUE WHERE id = ?", id);
            return;
        }
        jdbcTemplate.update("DELETE FROM clients WHERE id = ?", id);
    }
}
