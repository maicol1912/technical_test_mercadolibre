package com.mercadolibre.distributed_inventory.unit.domain.model;

import com.mercadolibre.distributed_inventory.domain.model.StockAvailability;
import com.mercadolibre.distributed_inventory.domain.model.SyncStatus;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class StockAvailabilityTest {

    @Test
    public void shouldCheckIfStockIsAvailable() {
        StockAvailability availability = StockAvailability.builder()
                .productId(UUID.randomUUID())
                .storeId(UUID.randomUUID())
                .available(50)
                .reserved(20)
                .total(100)
                .syncStatus(SyncStatus.SYNCED)
                .lastUpdated(Instant.now())
                .build();

        Assertions.assertThat(availability.isAvailable(30)).isTrue();
        Assertions.assertThat(availability.isAvailable(50)).isTrue();
        Assertions.assertThat(availability.isAvailable(60)).isFalse();
        Assertions.assertThat(availability.isAvailable(0)).isFalse();
        Assertions.assertThat(availability.isAvailable(null)).isFalse();
    }

    @Test
    public void shouldCalculateAvailabilityRatio() {
        StockAvailability availability = StockAvailability.builder()
                .available(30)
                .total(100)
                .build();

        Assertions.assertThat(availability.getAvailabilityRatio()).isEqualTo(0.3);
    }

    @Test
    public void shouldReturnZeroRatioWhenTotalIsZero() {
        StockAvailability availability = StockAvailability.builder()
                .available(30)
                .total(0)
                .build();

        Assertions.assertThat(availability.getAvailabilityRatio()).isEqualTo(0.0);
    }

    @Test
    public void shouldDetectLowStock() {
        StockAvailability availability = StockAvailability.builder()
                .available(5)
                .build();

        Assertions.assertThat(availability.isLowStock(10)).isTrue();
        Assertions.assertThat(availability.isLowStock(3)).isFalse();
    }

    @Test
    public void shouldDetectOutOfStock() {
        StockAvailability outOfStock = StockAvailability.builder()
                .available(0)
                .build();

        StockAvailability inStock = StockAvailability.builder()
                .available(5)
                .build();

        Assertions.assertThat(outOfStock.isOutOfStock()).isTrue();
        Assertions.assertThat(inStock.isOutOfStock()).isFalse();
    }
}
