package com.mercadolibre.distributed_inventory.unit.domain.model;

import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class InventoryItemTest {

    @Test
    public void shouldBeConsistentWhenOnHandEqualsAvailablePlusReservedPlusCommitted() {
        InventoryItem item = InventoryItem.builder()
                .onHand(100)
                .available(70)
                .reserved(20)
                .committed(10)
                .build();

        Assertions.assertThat(item.isConsistent()).isTrue();
    }

    @Test
    public void shouldBeInconsistentWhenNumbersDontMatch() {
        InventoryItem item = InventoryItem.builder()
                .onHand(100)
                .available(80)
                .reserved(20)
                .committed(10)
                .build();

        Assertions.assertThat(item.isConsistent()).isFalse();
    }

    @Test
    public void shouldAllowReservationWhenSufficientStock() {
        InventoryItem item = InventoryItem.builder()
                .available(50)
                .build();

        Assertions.assertThat(item.canReserve(30)).isTrue();
        Assertions.assertThat(item.canReserve(50)).isTrue();
        Assertions.assertThat(item.canReserve(51)).isFalse();
    }

    @Test
    public void shouldReserveStockCorrectly() {
        InventoryItem item = InventoryItem.builder()
                .onHand(100)
                .available(100)
                .reserved(0)
                .committed(0)
                .version(1L)
                .build();

        item.reserveStock(30);

        Assertions.assertThat(item.getAvailable()).isEqualTo(70);
        Assertions.assertThat(item.getReserved()).isEqualTo(30);
        Assertions.assertThat(item.getVersion()).isEqualTo(2L);
        Assertions.assertThat(item.isConsistent()).isTrue();
    }

    @Test
    public void shouldThrowExceptionWhenInsufficientStockForReservation() {
        InventoryItem item = InventoryItem.builder()
                .available(20)
                .reserved(0)
                .build();

        Assertions.assertThatThrownBy(() -> item.reserveStock(30))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Insufficient available stock to reserve");
    }
}
