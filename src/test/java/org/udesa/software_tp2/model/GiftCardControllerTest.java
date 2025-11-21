package org.udesa.software_tp2;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.udesa.software_tp2.persistence.GiftCardMovementRecord;
import org.udesa.software_tp2.persistence.GiftCardMovementRecordRepository;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GiftCardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GiftCardAppService appService;

    @Autowired
    private GiftCardMovementRecordRepository movements;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void login_deberia_devolver_un_token() throws Exception {
        MvcResult result = mockMvc.perform(
                        post("/api/giftcards/login")
                                .param("user", "Bob")
                                .param("pass", "BobPass")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        JsonNode root = objectMapper.readTree(json);
        String token = root.get("token").asText();

        assertThat(token).isNotBlank();
    }

    @Test
    void flujo_completo_login_redeem_charge_details() throws Exception {
        // 1) login
        MvcResult loginResult = mockMvc.perform(
                        post("/api/giftcards/login")
                                .param("user", "Bob")
                                .param("pass", "BobPass")
                )
                .andExpect(status().isOk())
                .andReturn();

        String loginJson = loginResult.getResponse().getContentAsString();
        String token = objectMapper.readTree(loginJson).get("token").asText();

        String authHeader = "Bearer " + token;

        // 2) redeem GC1
        mockMvc.perform(
                        post("/api/giftcards/GC1/redeem")
                                .header("Authorization", authHeader)
                )
                .andExpect(status().isOk());

        // 3) charge sobre GC1
        mockMvc.perform(
                        post("/api/giftcards/GC1/charge")
                                .param("merchant", "M1")
                                .param("amount", "3")
                                .param("description", "prueba")
                )
                .andExpect(status().isOk());

        // 4) details de GC1
        mockMvc.perform(
                        get("/api/giftcards/GC1/details")
                                .header("Authorization", authHeader)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardId").value("GC1"))
                .andExpect(jsonPath("$.movements").isArray())
                .andExpect(jsonPath("$.movements.length()").value(2));
    }

    @Test
    void login_redeem_y_charge_registran_movimientos_en_la_bd() {
        // Usamos GC2 para no chocar con GC1 ya usada en otros tests
        String cardId = "GC2";

        // 1) login directo por el servicio
        UUID token = appService.login("Bob", "BobPass");
        assertThat(token).isNotNull();

        // 2) redeem GC2
        appService.redeem(token, cardId);

        // 3) charge sobre GC2
        appService.charge("M1", cardId, 3, "prueba");

        // 4) ver movimientos desde el repositorio
        List<GiftCardMovementRecord> stored = movements.findByCardId(cardId);

        assertThat(stored).hasSize(2);
        assertThat(stored.get(0).getType()).isEqualTo("REDEEM");
        assertThat(stored.get(1).getType()).isEqualTo("CHARGE");
        assertThat(stored.get(1).getAmount()).isEqualTo(3);
        assertThat(stored.get(1).getDescription()).isEqualTo("prueba");
        assertThat(stored.get(1).getMerchant()).isEqualTo("M1");
    }
}
