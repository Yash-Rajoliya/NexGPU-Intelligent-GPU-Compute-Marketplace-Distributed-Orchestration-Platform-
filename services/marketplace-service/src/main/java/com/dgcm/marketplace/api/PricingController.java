package com.dgcm.marketplace.api;

import com.dgcm.marketplace.application.MarketService;
import com.dgcm.marketplace.domain.Price;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/market/prices")
public class PricingController {

    private final MarketService marketService;

    public PricingController(MarketService marketService) {
        this.marketService = marketService;
    }

    @GetMapping("/history")
    public ResponseEntity<List<Price>> history(
            @RequestParam("gpuModel") String gpuModel,
            @RequestParam(value = "regionCode", required = false) String regionCode,
            @RequestParam(value = "limit", defaultValue = "20") int limit
    ) {
        return ResponseEntity.ok(marketService.getPriceHistory(gpuModel, regionCode, limit));
    }

    @PostMapping("/recalculate")
    public ResponseEntity<Price> recalculate(
            @RequestParam("gpuModel") String gpuModel,
            @RequestParam(value = "regionCode", required = false) String regionCode,
            @RequestParam(value = "activeBidGpus", defaultValue = "0") int activeBidGpus
    ) {
        return ResponseEntity.ok(marketService.refreshPrice(gpuModel, regionCode, activeBidGpus));
    }
}