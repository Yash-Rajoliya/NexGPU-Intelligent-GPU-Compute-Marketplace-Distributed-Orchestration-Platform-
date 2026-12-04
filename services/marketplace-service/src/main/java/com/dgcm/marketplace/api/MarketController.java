package com.dgcm.marketplace.api;

import com.dgcm.marketplace.application.MarketService;
import com.dgcm.marketplace.domain.Market;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/market")
public class MarketController {

    private final MarketService marketService;

    public MarketController(MarketService marketService) {
        this.marketService = marketService;
    }

    @GetMapping("/markets")
    public ResponseEntity<List<Market>> listMarkets() {
        return ResponseEntity.ok(marketService.listMarkets());
    }

    @GetMapping("/markets/{marketId}")
    public ResponseEntity<Market> getMarket(@PathVariable UUID marketId) {
        return ResponseEntity.ok(marketService.getMarket(marketId));
    }
}