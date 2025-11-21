package org.udesa.software_tp2.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GiftCardMovementRecordRepository
        extends JpaRepository<GiftCardMovementRecord, Long> {

    List<GiftCardMovementRecord> findByCardId(String cardId);
}
