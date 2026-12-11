package pl.wycena.rolet.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wycena.rolet.model.BlindColours;
import pl.wycena.rolet.model.BlindProfile;
import pl.wycena.rolet.model.Offer;
import pl.wycena.rolet.model.OfferItem;
import pl.wycena.rolet.model.OfferItemAddon;
import pl.wycena.rolet.model.OfferItemPart;
import pl.wycena.rolet.model.OfferListItem;
import pl.wycena.rolet.model.PriceListItem;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

// zapis, odczyt i duplikowanie ofert w PostgreSQL
@Service
public class OfferService {

    private static final DateTimeFormatter NUMBER_MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy/MM");

    private final JdbcTemplate jdbcTemplate;
    private final PricingService pricingService;
    private final PriceListService priceListService;
    private final JsonMapper jsonMapper;

    public OfferService(
            JdbcTemplate jdbcTemplate,
            PricingService pricingService,
            PriceListService priceListService,
            JsonMapper jsonMapper
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.pricingService = pricingService;
        this.priceListService = priceListService;
        this.jsonMapper = jsonMapper;
    }

    // lista ofert do widoku głównego
    public List<OfferListItem> findAll() {
        String sql = """
                SELECT o.id, o.offer_number, c.company_name AS client_name, o.status, o.total_gross
                FROM offers o
                LEFT JOIN clients c ON c.id = o.client_id
                ORDER BY o.id DESC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new OfferListItem(
                rs.getLong("id"),
                rs.getString("offer_number"),
                rs.getString("client_name"),
                rs.getString("status"),
                rs.getBigDecimal("total_gross")
        ));
    }

    // pełny odczyt oferty z pozycjami, częściami i dodatkami
    public Offer findById(Long id) {
        String sql = """
                SELECT o.id, o.offer_number, o.status, o.client_id, c.company_name AS client_name,
                       o.currency, o.vat_rate, o.exchange_rate, o.custom_order, o.custom_order_value,
                       o.total_net, o.total_gross, o.created_at
                FROM offers o
                LEFT JOIN clients c ON c.id = o.client_id
                WHERE o.id = ?
                """;
        List<Offer> rows = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Offer offer = new Offer();
            offer.setId(rs.getLong("id"));
            offer.setOfferNumber(rs.getString("offer_number"));
            offer.setStatus(rs.getString("status"));
            long clientId = rs.getLong("client_id");
            offer.setClientId(rs.wasNull() ? null : clientId);
            offer.setClientName(rs.getString("client_name"));
            offer.setCurrency(rs.getString("currency"));
            offer.setVatRate(rs.getInt("vat_rate"));
            offer.setExchangeRate(rs.getBigDecimal("exchange_rate"));
            offer.setCustomOrder(rs.getString("custom_order"));
            offer.setCustomOrderValue(rs.getBigDecimal("custom_order_value"));
            offer.setTotalNet(rs.getBigDecimal("total_net"));
            offer.setTotalGross(rs.getBigDecimal("total_gross"));
            OffsetDateTime createdAt = rs.getObject("created_at", OffsetDateTime.class);
            if (createdAt != null) {
                offer.setOfferDate(createdAt.toLocalDate());
            }
            return offer;
        }, id);

        if (rows.isEmpty()) {
            throw new NoSuchElementException("Nie znaleziono oferty o id: " + id);
        }

        Offer offer = rows.get(0);
        offer.setItems(loadItems(id));
        if (!offer.getItems().isEmpty()) {
            pricingService.calculateOffer(offer);
        }
        return offer;
    }

    // zapis nowej oferty po przeliczeniu cen
    @Transactional
    public Offer create(Offer offer) {
        pricingService.calculateOffer(offer);
        if (offer.getOfferNumber() == null || offer.getOfferNumber().isBlank()) {
            offer.setOfferNumber(nextOfferNumber());
        }
        if (offer.getStatus() == null || offer.getStatus().isBlank()) {
            offer.setStatus("SZKIC");
        }

        String sql = """
                INSERT INTO offers (offer_number, status, client_id, currency, vat_rate, exchange_rate,
                                    custom_order, custom_order_value, total_net, total_gross)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        Long offerId = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                offer.getOfferNumber(),
                offer.getStatus(),
                offer.getClientId(),
                offer.getCurrency(),
                offer.getVatRate(),
                offer.getExchangeRate(),
                offer.getCustomOrder(),
                offer.getCustomOrderValue(),
                offer.getTotalNet(),
                offer.getTotalGross()
        );

        saveItems(offerId, offer.getItems());
        return findById(offerId);
    }

    // aktualizacja istniejącej oferty wraz z pozycjami
    @Transactional
    public Offer update(Long id, Offer offer) {
        Offer existing = findById(id);
        pricingService.calculateOffer(offer);

        String offerNumber = (offer.getOfferNumber() != null && !offer.getOfferNumber().isBlank())
                ? offer.getOfferNumber()
                : existing.getOfferNumber();
        String status = (offer.getStatus() != null && !offer.getStatus().isBlank())
                ? offer.getStatus()
                : existing.getStatus();

        String sql = """
                UPDATE offers
                SET offer_number = ?, status = ?, client_id = ?, currency = ?, vat_rate = ?,
                    exchange_rate = ?, custom_order = ?, custom_order_value = ?,
                    total_net = ?, total_gross = ?, updated_at = NOW()
                WHERE id = ?
                """;
        jdbcTemplate.update(
                sql,
                offerNumber,
                status,
                offer.getClientId(),
                offer.getCurrency(),
                offer.getVatRate(),
                offer.getExchangeRate(),
                offer.getCustomOrder(),
                offer.getCustomOrderValue(),
                offer.getTotalNet(),
                offer.getTotalGross(),
                id
        );

        jdbcTemplate.update("DELETE FROM offer_items WHERE offer_id = ?", id);
        saveItems(id, offer.getItems());
        return findById(id);
    }

    // usunięcie oferty
    public void delete(Long id) {
        int deleted = jdbcTemplate.update("DELETE FROM offers WHERE id = ?", id);
        if (deleted == 0) {
            throw new NoSuchElementException("Nie znaleziono oferty o id: " + id);
        }
    }

    // duplikowanie oferty jako nowy szkic z nowym numerem
    @Transactional
    public Offer duplicate(Long id) {
        Offer source = findById(id);
        Offer copy = pricingService.duplicateOffer(source);
        copy.setOfferNumber(nextOfferNumber());
        return create(copy);
    }

    private void saveItems(Long offerId, List<OfferItem> items) {
        if (items == null) {
            return;
        }
        int index = 1;
        for (OfferItem item : items) {
            int pos = item.getPositionIndex() > 0 ? item.getPositionIndex() : index;
            String modelName = item.getModel() != null ? item.getModel().getName() : "";
            BigDecimal modelUnitPrice = item.getModel() != null
                    ? item.getModel().getPriceForProfile(item.getProfile())
                    : BigDecimal.ZERO;
            String priceType = (item.getModel() != null && item.getModel().getPriceType() != null)
                    ? item.getModel().getPriceType()
                    : "m2";
            String colourTypeName = item.getColourType() != null ? item.getColourType().getName() : "STANDARD";
            String coloursJson = jsonMapper.writeValueAsString(
                    item.getColours() != null ? item.getColours() : new BlindColours()
            );
            String motorName = item.getMotor() != null ? item.getMotor().getName() : null;

            String itemSql = """
                    INSERT INTO offer_items (
                        offer_id, position_index, model_name, unit_price, price_type,
                        box_height_mm, width_mm, height_with_box_mm, blind_height_mm, weight_kg,
                        count, profile, profile_locked, colour_type_name, colours, motor_name, item_total_net
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS jsonb), ?, ?)
                    RETURNING id
                    """;
            Long itemId = jdbcTemplate.queryForObject(
                    itemSql,
                    Long.class,
                    offerId,
                    pos,
                    modelName,
                    modelUnitPrice,
                    priceType,
                    item.getBoxHeightMm(),
                    item.getWidthMm(),
                    item.getHeightWithBoxMm(),
                    item.getBlindHeightMm(),
                    item.getWeightKg(),
                    item.getCount(),
                    item.getProfile().name(),
                    item.isProfileLocked(),
                    colourTypeName,
                    coloursJson,
                    motorName,
                    item.getItemTotalNet()
            );

            saveParts(itemId, item.getParts());
            saveAddons(itemId, "ADDON", item.getAddons());
            saveAddons(itemId, "AUTOMATION", item.getExtras());
            index++;
        }
    }

    private void saveParts(Long itemId, List<OfferItemPart> parts) {
        if (parts == null) {
            return;
        }
        int idx = 1;
        for (OfferItemPart part : parts) {
            int partIdx = part.getPartIndex() > 0 ? part.getPartIndex() : idx;
            String partMotor = part.getMotor() != null ? part.getMotor().getName() : null;
            String sql = """
                    INSERT INTO item_parts (
                        offer_item_id, part_index, width_mm, height_with_box_mm, blind_height_mm,
                        weight_kg, profile, motor_name, transfer_drive, part_price_net
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;
            jdbcTemplate.update(
                    sql,
                    itemId,
                    partIdx,
                    part.getWidthMm(),
                    part.getHeightWithBoxMm(),
                    part.getBlindHeightMm(),
                    part.getWeightKg(),
                    part.getProfile().name(),
                    partMotor,
                    part.isTransferDrive(),
                    part.getPartPriceNet()
            );
            idx++;
        }
    }

    private void saveAddons(Long itemId, String defaultKind, List<OfferItemAddon> addons) {
        if (addons == null) {
            return;
        }
        for (OfferItemAddon addon : addons) {
            String kind = (addon.getAddonKind() != null && !addon.getAddonKind().isBlank())
                    ? addon.getAddonKind()
                    : defaultKind;
            String sql = """
                    INSERT INTO item_addons (offer_item_id, addon_kind, name, unit_price, price_type, quantity)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """;
            jdbcTemplate.update(
                    sql,
                    itemId,
                    kind,
                    addon.getName(),
                    addon.getUnitPrice(),
                    addon.getPriceType(),
                    Math.max(1, addon.getQuantity())
            );
        }
    }

    private List<OfferItem> loadItems(Long offerId) {
        String sql = """
                SELECT id, position_index, model_name, unit_price, price_type, box_height_mm,
                       width_mm, height_with_box_mm, blind_height_mm, weight_kg, count,
                       profile, profile_locked, colour_type_name, colours::text AS colours_json,
                       motor_name, item_total_net
                FROM offer_items
                WHERE offer_id = ?
                ORDER BY position_index, id
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Long itemId = rs.getLong("id");
            OfferItem item = new OfferItem();
            item.setPositionIndex(rs.getInt("position_index"));

            String modelName = rs.getString("model_name");
            BigDecimal snapshotPrice = rs.getBigDecimal("unit_price");
            String snapshotType = rs.getString("price_type");
            int boxHeightMm = rs.getInt("box_height_mm");

            PriceListItem model = priceListService.findByCategoryAndName("modele", modelName)
                    .orElseGet(() -> {
                        PriceListItem fallback = new PriceListItem(modelName, snapshotPrice, snapshotPrice, snapshotType);
                        fallback.setBoxHeightMm(boxHeightMm);
                        return fallback;
                    });
            item.setModel(model);
            item.setBoxHeightMm(boxHeightMm);
            item.setWidthMm(rs.getInt("width_mm"));
            item.setHeightWithBoxMm(rs.getInt("height_with_box_mm"));
            item.setBlindHeightMm(rs.getInt("blind_height_mm"));
            item.setWeightKg(rs.getBigDecimal("weight_kg"));
            item.setCount(rs.getInt("count"));
            item.setProfile(BlindProfile.valueOf(rs.getString("profile")));
            item.setProfileLocked(rs.getBoolean("profile_locked"));
            item.setItemTotalNet(rs.getBigDecimal("item_total_net"));

            String colourTypeName = rs.getString("colour_type_name");
            if (colourTypeName != null && !colourTypeName.isBlank()) {
                priceListService.findByCategoryAndName("kolory_ceny", colourTypeName)
                        .ifPresent(item::setColourType);
            }

            String coloursJson = rs.getString("colours_json");
            if (coloursJson != null && !coloursJson.isBlank()) {
                item.setColours(jsonMapper.readValue(coloursJson, BlindColours.class));
            }

            String motorName = rs.getString("motor_name");
            if (motorName != null && !motorName.isBlank()) {
                priceListService.findByCategoryAndName("silniki", motorName)
                        .ifPresent(item::setMotor);
            }

            item.setParts(loadParts(itemId, boxHeightMm));
            loadAddons(itemId, item);
            return item;
        }, offerId);
    }

    private List<OfferItemPart> loadParts(Long itemId, int defaultBoxHeightMm) {
        String sql = """
                SELECT part_index, width_mm, height_with_box_mm, blind_height_mm, weight_kg,
                       profile, motor_name, transfer_drive, part_price_net
                FROM item_parts
                WHERE offer_item_id = ?
                ORDER BY part_index, id
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            OfferItemPart part = new OfferItemPart();
            part.setPartIndex(rs.getInt("part_index"));
            part.setWidthMm(rs.getInt("width_mm"));
            part.setHeightWithBoxMm(rs.getInt("height_with_box_mm"));
            part.setBoxHeightMm(defaultBoxHeightMm);
            part.setBlindHeightMm(rs.getInt("blind_height_mm"));
            part.setWeightKg(rs.getBigDecimal("weight_kg"));
            part.setProfile(BlindProfile.valueOf(rs.getString("profile")));
            part.setTransferDrive(rs.getBoolean("transfer_drive"));
            part.setPartPriceNet(rs.getBigDecimal("part_price_net"));

            String motorName = rs.getString("motor_name");
            if (motorName != null && !motorName.isBlank()) {
                priceListService.findByCategoryAndName("silniki", motorName)
                        .ifPresent(part::setMotor);
            }
            return part;
        }, itemId);
    }

    private void loadAddons(Long itemId, OfferItem item) {
        String sql = """
                SELECT addon_kind, name, unit_price, price_type, quantity
                FROM item_addons
                WHERE offer_item_id = ?
                ORDER BY id
                """;
        List<OfferItemAddon> addons = new ArrayList<>();
        List<OfferItemAddon> extras = new ArrayList<>();

        jdbcTemplate.query(sql, rs -> {
            OfferItemAddon addon = new OfferItemAddon(
                    rs.getString("addon_kind"),
                    rs.getString("name"),
                    rs.getBigDecimal("unit_price"),
                    rs.getString("price_type"),
                    rs.getInt("quantity")
            );
            if ("ADDON".equalsIgnoreCase(addon.getAddonKind())) {
                addons.add(addon);
            } else {
                extras.add(addon);
            }
        }, itemId);

        item.setAddons(addons);
        item.setExtras(extras);
    }

    private String nextOfferNumber() {
        String prefix = "WYC/" + LocalDate.now().format(NUMBER_MONTH_FORMAT) + "/";
        List<String> existing = jdbcTemplate.queryForList(
                "SELECT offer_number FROM offers WHERE offer_number LIKE ? ORDER BY id DESC LIMIT 1",
                String.class,
                prefix + "%"
        );
        int nextSeq = 1;
        if (!existing.isEmpty()) {
            String last = existing.get(0);
            String suffix = last.substring(prefix.length());
            try {
                nextSeq = Integer.parseInt(suffix) + 1;
            } catch (NumberFormatException ignored) {
                nextSeq = existing.size() + 1;
            }
        }
        return prefix + String.format("%03d", nextSeq);
    }
}
