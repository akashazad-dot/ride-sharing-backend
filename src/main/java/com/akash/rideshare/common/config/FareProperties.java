package com.akash.rideshare.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@ConfigurationProperties(prefix = "ride.fare")
@Getter
@Setter
public class FareProperties {
    private BigDecimal base;
    private BigDecimal perKm;
}
