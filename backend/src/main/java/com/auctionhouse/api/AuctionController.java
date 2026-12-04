package com.auctionhouse.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class AuctionController {
    private final AtomicLong bidIds = new AtomicLong(1);
    private final Map<Long, Lot> lots = new ConcurrentHashMap<>();
    private final Map<Long, List<Bid>> bids = new ConcurrentHashMap<>();

    public AuctionController() {
        seed(new Lot(1, "The Emerald City", "A. R. Whitmore, 1924", "ART & PRINTS", new BigDecimal("12400"), 18, "02:14:32", "photo-1579783902614-a3fb3927b6a5", true));
        seed(new Lot(2, "Midnight in Paris", "Émile Laurent, 1936", "VINTAGE POSTERS", new BigDecimal("8750"), 12, "03:48:09", "photo-1577083552431-6e5fd01aa342", false));
        seed(new Lot(3, "The Collector’s Chair", "Soren & Co., c. 1968", "MID-CENTURY", new BigDecimal("6200"), 9, "05:22:16", "photo-1503602642458-232111445657", false));
        seed(new Lot(4, "Still Life, No. 8", "Camille Duval, 1952", "MODERN ART", new BigDecimal("19800"), 24, "01:06:41", "photo-1578301978693-85fa9c0320b9", true));
        seed(new Lot(5, "The Golden Hour", "M. Laurent, 1898", "FINE ART", new BigDecimal("14200"), 16, "06:30:04", "photo-1577083552431-6e5fd01aa342", false));
        seed(new Lot(6, "Arc Floor Lamp", "P. Henningsen, 1972", "DESIGN", new BigDecimal("3900"), 7, "08:12:22", "photo-1507473885765-e6ed057f782c", false));
        seed(new Lot(7, "Blue Study in Light", "N. Okafor, 1961", "MODERN ART", new BigDecimal("9600"), 14, "04:10:38", "photo-1579783902614-a3fb3927b6a5", false));
        seed(new Lot(8, "A Life in Letters", "First edition, 1928", "RARE BOOKS", new BigDecimal("2100"), 6, "09:42:51", "photo-1544947950-fa07a98d237f", false));
    }

    private void seed(Lot lot) { lots.put(lot.id(), lot); bids.put(lot.id(), new java.util.concurrent.CopyOnWriteArrayList<>()); }

    @GetMapping("/lots")
    public List<Lot> getLots(@RequestParam(required = false) String category,
                             @RequestParam(required = false) String search) {
        return lots.values().stream()
            .filter(l -> category == null || category.isBlank() || l.category().equalsIgnoreCase(category))
            .filter(l -> search == null || search.isBlank() || (l.title() + " " + l.artist() + " " + l.category()).toLowerCase().contains(search.toLowerCase()))
            .sorted(java.util.Comparator.comparingLong(Lot::id)).toList();
    }

    @GetMapping("/lots/{id}")
    public Lot getLot(@PathVariable long id) { return requireLot(id); }

    @PostMapping("/lots/{id}/bids")
    @ResponseStatus(HttpStatus.CREATED)
    public Bid placeBid(@PathVariable long id, @Valid @RequestBody CreateBid request) {
        Lot lot = requireLot(id);
        BigDecimal minimum = lot.currentBid().add(new BigDecimal("250"));
        if (request.amount().compareTo(minimum) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bid must be at least " + minimum);
        }
        Lot updated = new Lot(lot.id(), lot.title(), lot.artist(), lot.category(), request.amount(), lot.bidCount() + 1, lot.timeLeft(), lot.image(), lot.trending());
        lots.put(id, updated);
        Bid bid = new Bid(bidIds.getAndIncrement(), id, request.bidder(), request.amount(), Instant.now());
        bids.get(id).add(bid);
        return bid;
    }

    @GetMapping("/lots/{id}/bids")
    public List<Bid> getBids(@PathVariable long id) { requireLot(id); return List.copyOf(bids.get(id)); }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return Map.of("activeLots", lots.size(), "biddersOnline", 1429, "closingToday", 36);
    }

    private Lot requireLot(long id) {
        Lot lot = lots.get(id);
        if (lot == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lot not found");
        return lot;
    }

    public record Lot(long id, String title, String artist, String category, BigDecimal currentBid,
                      int bidCount, String timeLeft, String image, boolean trending) {}
    public record Bid(long id, long lotId, String bidder, BigDecimal amount, Instant createdAt) {}
    public record CreateBid(@NotNull @DecimalMin(value = "0.01") BigDecimal amount,
                            @NotNull String bidder) {}
}
