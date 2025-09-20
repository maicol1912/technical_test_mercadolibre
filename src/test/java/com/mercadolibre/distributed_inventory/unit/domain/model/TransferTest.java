package com.mercadolibre.distributed_inventory.unit.domain.model;

import com.mercadolibre.distributed_inventory.domain.model.Transfer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class TransferTest {
    @Test
    public void shouldAllowStartWhenPending() {
        Transfer transfer = Transfer.builder()
                .status(Transfer.Status.PENDING)
                .build();

        Assertions.assertThat(transfer.canStart()).isTrue();
    }

    @Test
    public void shouldStartTransferCorrectly() {
        Transfer transfer = Transfer.builder()
                .status(Transfer.Status.PENDING)
                .build();

        transfer.start("operator1");

        Assertions.assertThat(transfer.getStatus()).isEqualTo(Transfer.Status.IN_TRANSIT);
        Assertions.assertThat(transfer.getStartedAt()).isNotNull();
    }

    @Test
    public void shouldThrowExceptionWhenStartingNonPendingTransfer() {
        Transfer transfer = Transfer.builder()
                .status(Transfer.Status.COMPLETED)
                .build();

        Assertions.assertThatThrownBy(() -> transfer.start("operator1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Transfer cannot be started from status");
    }
}
