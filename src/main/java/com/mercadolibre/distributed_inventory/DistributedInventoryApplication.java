package com.mercadolibre.distributed_inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
public class DistributedInventoryApplication {

	public static void main(String[] args) {
		SpringApplication.run(DistributedInventoryApplication.class, args);
	}

}
