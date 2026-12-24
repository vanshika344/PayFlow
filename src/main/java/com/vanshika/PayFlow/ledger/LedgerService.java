package com.vanshika.PayFlow.ledger;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LedgerService {

    private final AccountRepository accounts;
    private final LedgerTransactionRepository transactions;
    private final LedgerEntryRepository entries;

    @Transactional // all rows are saved, or none
    public void post(String reference, String description,
                     Long debitAccountId, Long creditAccountId, long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (debitAccountId.equals(creditAccountId))
            throw new IllegalArgumentException("Accounts must be different");

        Long txId = transactions.save(new LedgerTransaction(reference, description)).getId();
        entries.save(new LedgerEntry(txId, debitAccountId, LedgerEntry.Direction.DEBIT, amount));
        entries.save(new LedgerEntry(txId, creditAccountId, LedgerEntry.Direction.CREDIT, amount));
    }

    public long balance(Long accountId) {
        Account account = accounts.findById(accountId).orElseThrow();
        long net = entries.debitMinusCredit(accountId, LedgerEntry.Direction.DEBIT);
        boolean debitNormal = account.getType() == Account.Type.ASSET
                || account.getType() == Account.Type.EXPENSE;
        return debitNormal ? net : -net;
    }
}