package com.dgcm.marketplace.api;

import com.dgcm.marketplace.api.model.AuctionResponse;
import com.dgcm.marketplace.domain.Auction;
import com.dgcm.marketplace.service.AuctionService;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/auctions")
@Validated
public class AuctionController {
    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    public record CreateAuctionRequest(
            @NotBlank String gpuModel,
            @NotBlank String region,
            @Min(1) int gpuCount,
            @DecimalMin("0.000001") BigDecimal startingPricePerGpuHour,
            @NotNull Instant startsAt,
            @NotNull Instant endsAt) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuctionResponse create(
            @RequestHeader("X-Provider-ID") UUID providerId,
            @RequestBody @jakarta.validation.Valid CreateAuctionRequest request) {
        Auction auction = auctionService.create(
                providerId,
                request.gpuModel(),
                request.region(),
                request.gpuCount(),
                request.startingPricePerGpuHour(),
                request.startsAt(),
                request.endsAt());
        return AuctionResponse.from(auction);
    }

    @GetMapping("/{auctionId}")
    public AuctionResponse get(@PathVariable UUID auctionId) {
        return AuctionResponse.from(auctionService.get(auctionId));
    }

    @PostMapping("/{auctionId}/close")
    public AuctionResponse close(@PathVariable UUID auctionId) {
        return AuctionResponse.from(auctionService.close(auctionId));
    }
}