package org.example;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TransferService {

    public final JmsPublisher jmsPublisher;
    public final TransferRepository transferRepository;
    public final AuditLogRestService auditLogRestService;

    @Transactional
    public void processTransfer(TransferDetails transferDetails) {
        transferRepository.init(transferDetails);
        jmsPublisher.executeTransfer(transferDetails);
        auditLogRestService.logTransferExecutedEvent(transferDetails);
        transferRepository.markAsExecuted(transferDetails);
    }

    public record TransferDetails(
            long amount,
            String currency,
            String iban
    ) {
    }

    public interface JmsPublisher {
        void executeTransfer(TransferDetails transferDetails);
    }

    public interface AuditLogRestService {
        void logTransferExecutedEvent(TransferDetails transferDetails);
    }

    public interface TransferRepository {
        void init(TransferDetails transferDetails);

        void markAsExecuted(TransferDetails transferDetails);
    }
}

