package org.udesa.software_tp2;

import org.springframework.stereotype.Service;
import org.udesa.software_tp2.model.Clock;
import org.udesa.software_tp2.model.GifCardFacade;
import org.udesa.software_tp2.persistence.GiftCardMovementRecord;
import org.udesa.software_tp2.persistence.GiftCardMovementRecordRepository;

import java.util.List;
import java.util.UUID;

@Service
public class GiftCardAppService {

    private final GifCardFacade facade;
    private final GiftCardMovementRecordRepository movements;
    private final Clock clock;

    public GiftCardAppService(GifCardFacade facade,
                              GiftCardMovementRecordRepository movements,
                              Clock clock) {
        this.facade = facade;
        this.movements = movements;
        this.clock = clock;
    }

    public UUID login(String user, String pass) {
        return facade.login(user, pass);
    }

    public void redeem(UUID token, String cardId) {
        // Lógica de negocio en el modelo
        facade.redeem(token, cardId);

        // Registrar movimiento en la BD
        movements.save(new GiftCardMovementRecord(
                cardId,
                "REDEEM",
                0,
                "Redeem",
                null,
                clock.now()
        ));
    }

    public int balance(UUID token, String cardId) {
        return facade.balance(token, cardId);
    }

    public List<GiftCardMovementRecord> details(UUID token, String cardId) {
        // forzamos validación de token/ownership
        facade.balance(token, cardId);
        return movements.findByCardId(cardId);
    }

    public void charge(String merchant, String cardId, int amount, String description) {
        // Lógica de negocio en el modelo
        facade.charge(merchant, cardId, amount, description);

        // Registrar movimiento en la BD
        movements.save(new GiftCardMovementRecord(
                cardId,
                "CHARGE",
                amount,
                description,
                merchant,
                clock.now()
        ));
    }
}
