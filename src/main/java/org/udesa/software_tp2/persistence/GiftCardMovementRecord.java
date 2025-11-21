package org.udesa.software_tp2.persistence;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class GiftCardMovementRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cardId;
    private String type;          // "REDEEM" o "CHARGE"
    private int amount;
    private String description;
    private String merchant;
    private LocalDateTime timestamp;

    protected GiftCardMovementRecord() {
    }

    public GiftCardMovementRecord(String cardId,
                                  String type,
                                  int amount,
                                  String description,
                                  String merchant,
                                  LocalDateTime timestamp) {
        this.cardId = cardId;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.merchant = merchant;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public String getCardId() {
        return cardId;
    }

    public String getType() {
        return type;
    }

    public int getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getMerchant() {
        return merchant;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
