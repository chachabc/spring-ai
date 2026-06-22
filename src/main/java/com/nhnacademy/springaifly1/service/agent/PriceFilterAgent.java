package com.nhnacademy.springaifly1.service.agent;

import com.nhnacademy.springaifly1.dto.response.FlightInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PriceFilterAgent {

    public List<FlightInfoResponse> filterByPriceRange(
            List<FlightInfoResponse> flights, Integer minPrice, Integer maxPrice
    ) {
        if (flights == null || flights.isEmpty()) {
            return List.of();
        }

        return flights.stream()
                .filter(flightInfoResponse -> {
                    Integer price = flightInfoResponse.getEconomyCharge();
                    if (price == null) return false;
                    if (minPrice != null && price < minPrice) return false;
                    return maxPrice == null || price <= maxPrice;
                })
                .collect(Collectors.toList());
    }

    public FlightInfoResponse findCheapest(List<FlightInfoResponse> flightInfoResponses) {
        return flightInfoResponses.stream()
                .filter(f -> f.getEconomyCharge() != null && f.getEconomyCharge() > 0)
                .min(Comparator.comparingInt(FlightInfoResponse::getEconomyCharge))
                .orElse(null);
    }

    public double calculateAveragePrice(List<FlightInfoResponse> flightInfoResponses) {
        return flightInfoResponses.stream()
                .filter(f -> f.getEconomyCharge() != null && f.getEconomyCharge() > 0)
                .mapToInt(FlightInfoResponse::getEconomyCharge)
                .average()
                .orElse(0.0);
    }
}
