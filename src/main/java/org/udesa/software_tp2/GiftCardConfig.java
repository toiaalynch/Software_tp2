package org.udesa.software_tp2;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.udesa.software_tp2.model.Clock;
import org.udesa.software_tp2.model.GifCardFacade;
import org.udesa.software_tp2.model.GiftCard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class GiftCardConfig {

    @Bean
    public Clock clock() {
        return new Clock();
    }

    @Bean
    public GifCardFacade gifCardFacade(Clock clock) {
        List<GiftCard> cards = new ArrayList<>(List.of(
                new GiftCard("GC1", 10),
                new GiftCard("GC2", 5)
        ));

        Map<String, String> users = new HashMap<>(Map.of(
                "Bob", "BobPass",
                "Kevin", "KevPass"
        ));

        List<String> merchants = new ArrayList<>(List.of("M1"));

        return new GifCardFacade(cards, users, merchants, clock);
    }
}
