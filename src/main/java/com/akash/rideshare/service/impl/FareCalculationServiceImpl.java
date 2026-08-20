package com.akash.rideshare.service.impl;

import com.akash.rideshare.common.config.FareProperties;
import com.akash.rideshare.entity.Ride;
import com.akash.rideshare.service.DistanceCalculationService;
import com.akash.rideshare.service.FareCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class FareCalculationServiceImpl implements FareCalculationService {

   private final FareProperties fareProperties;
   private final DistanceCalculationService distanceCalculationService;

    @Override
    public BigDecimal calculateFare(Ride ride) {

        double distance = distanceCalculationService.calculateDistance(
                ride.getPickupLocation(),
                ride.getDropLocation()
        );



        BigDecimal distanceFare = fareProperties.getPerKm()
                .multiply(BigDecimal.valueOf(distance));


        return fareProperties.getBase()
                .add(distanceFare);
    }

}
