package org.udesa.software_tp2;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.udesa.software_tp2.persistence.GiftCardMovementRecord;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/giftcards")
public class GiftCardController {

    private final GiftCardAppService appService;

    public GiftCardController(GiftCardAppService appService) {
        this.appService = appService;
    }

    // POST /api/giftcards/login?user=aUser&pass=aPassword
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestParam String user,
            @RequestParam String pass) {

        UUID token = appService.login(user, pass);
        return ResponseEntity.ok(Map.of("token", token.toString()));
    }

    // POST /api/giftcards/{cardId}/redeem  (Authorization: Bearer <token>)
    @PostMapping("/{cardId}/redeem")
    public ResponseEntity<String> redeemCard(
            @RequestHeader("Authorization") String header,
            @PathVariable String cardId) {

        UUID token = extractToken(header);
        appService.redeem(token, cardId);
        return ResponseEntity.ok("OK");
    }

    // GET /api/giftcards/{cardId}/balance
    @GetMapping("/{cardId}/balance")
    public ResponseEntity<Map<String, Object>> balance(
            @RequestHeader("Authorization") String header,
            @PathVariable String cardId) {

        UUID token = extractToken(header);
        int balance = appService.balance(token, cardId);
        return ResponseEntity.ok(Map.of(
                "cardId", cardId,
                "balance", balance
        ));
    }

    // GET /api/giftcards/{cardId}/details
    @GetMapping("/{cardId}/details")
    public ResponseEntity<Map<String, Object>> details(
            @RequestHeader("Authorization") String header,
            @PathVariable String cardId) {

        UUID token = extractToken(header);
        List<GiftCardMovementRecord> movements = appService.details(token, cardId);
        return ResponseEntity.ok(Map.of(
                "cardId", cardId,
                "movements", movements
        ));
    }

    // POST /api/giftcards/{cardId}/charge?merchant=...&amount=...&description=...
    @PostMapping("/{cardId}/charge")
    public ResponseEntity<String> charge(
            @RequestParam String merchant,
            @RequestParam int amount,
            @RequestParam String description,
            @PathVariable String cardId) {

        appService.charge(merchant, cardId, amount, description);
        return ResponseEntity.ok("OK");
    }

    private UUID extractToken(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid Authorization header");
        }
        String raw = header.substring("Bearer ".length()).trim();
        return UUID.fromString(raw);
    }
}
