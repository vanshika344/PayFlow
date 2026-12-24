package com.vanshika.PayFlow.ledger;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

    @Query("""
        select coalesce(sum(case when e.direction = :debit then e.amount else -e.amount end), 0)
        from LedgerEntry e where e.accountId = :accountId
        """)
    long debitMinusCredit(@Param("accountId") Long accountId,
                          @Param("debit") LedgerEntry.Direction debit);
}