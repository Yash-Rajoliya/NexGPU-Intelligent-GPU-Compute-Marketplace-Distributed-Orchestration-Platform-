import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { ClusterHealth } from "./ClusterHealth";
import { CapacityChart } from "./CapacityChart";
import { MarketChart } from "./MarketChart";
import { SchedulerMetrics } from "./SchedulerMetrics";
import { DashboardPage } from "../../pages/DashboardPage";
import * as opsService from "../../services/operations";
import * as capacityService from "../../services/capacity";
import * as schedulerService from "../../services/scheduler";
import { operatorStore } from "../../store/operatorStore";

describe("Dashboard components", () => {
  afterEach(() => {
    cleanup();
  });

  it("renders ClusterHealth rows and triggers selection callback", () => {
    const onSelectCluster = vi.fn();

    render(
      <ClusterHealth
        clusters={[
          {
            id: "cls-ap-1",
            name: "Mumbai H100 Pod A",
            providerId: "prov-mumbai-01",
            region: "ap-south-1",
            status: "HEALTHY",
            totalNodes: 8,
            healthyNodes: 8,
            totalGpus: 64,
            availableGpus: 20,
            heartbeatLagMs: 14,
          },
        ]}
        selectedClusterId="cls-ap-1"
        onSelectCluster={onSelectCluster}
      />,
    );

    expect(screen.getByText("Mumbai H100 Pod A")).toBeTruthy();
    expect(screen.getByText("20 / 64")).toBeTruthy();
    expect(screen.getByText("14 ms")).toBeTruthy();

    fireEvent.click(screen.getByText("Mumbai H100 Pod A"));
    expect(onSelectCluster).toHaveBeenCalledTimes(1);
  });

  it("deduplicates CapacityChart and MarketChart points per region and GPU model", () => {
    render(
      <>
        <CapacityChart
          points={[
            {
              timestamp: "2026-12-10T00:00:00.000Z",
              region: "ap-south-1",
              gpuModel: "H100-80GB",
              totalGpus: 32,
              allocatedGpus: 16,
              availableGpus: 14,
              unhealthyGpus: 2,
            },
            {
              timestamp: "2026-12-10T00:05:00.000Z",
              region: "ap-south-1",
              gpuModel: "H100-80GB",
              totalGpus: 32,
              allocatedGpus: 24,
              availableGpus: 7,
              unhealthyGpus: 1,
            },
          ]}
        />
        <MarketChart
          points={[
            {
              timestamp: "2026-12-10T00:00:00.000Z",
              region: "ap-south-1",
              gpuModel: "H100-80GB",
              clearingPriceUsd: 3.75,
              activeListings: 5,
              openBids: 9,
              utilizationPct: 60,
            },
            {
              timestamp: "2026-12-10T00:05:00.000Z",
              region: "ap-south-1",
              gpuModel: "H100-80GB",
              clearingPriceUsd: 4.25,
              activeListings: 7,
              openBids: 12,
              utilizationPct: 78,
            },
          ]}
        />
      </>,
    );

    expect(screen.getByText(/24 allocated • 7 free • 1 faulted \/ 32 total/i)).toBeTruthy();
    expect(screen.getByText(/\$4\.25\/hr/i)).toBeTruthy();
  });

  it("renders SchedulerMetrics summary and empty fallback", () => {
    const { rerender } = render(<SchedulerMetrics health={null} />);
    expect(screen.getByText(/scheduler telemetry unavailable/i)).toBeTruthy();

    rerender(
      <SchedulerMetrics
        health={{
          status: "HEALTHY",
          strategy: "BIN_PACK_PREEMPT",
          pollIntervalMs: 1000,
          preemptionEnabled: true,
          checkpointBeforePreempt: true,
          queueDepth: 6,
          pendingPreemptions: 1,
          schedulingLatencyP50Ms: 8,
          schedulingLatencyP99Ms: 34,
          placementsPerMinute: 42,
        }}
      />,
    );

    expect(screen.getByText("BIN_PACK_PREEMPT")).toBeTruthy();
    expect(screen.getByText("42")).toBeTruthy();
    expect(screen.getByText("8 / 34 ms")).toBeTruthy();
  });
});

describe("DashboardPage", () => {
  beforeEach(() => {
    operatorStore.setSelectedRegion("ALL");
    operatorStore.setPollIntervalMs(0);
  });

  afterEach(() => {
    cleanup();
    operatorStore.setSelectedRegion("ALL");
    operatorStore.setPollIntervalMs(10000);
    vi.restoreAllMocks();
  });

  it("aggregates telemetry and refreshes on demand", async () => {
    vi.spyOn(opsService, "listRegions").mockResolvedValue([
      {
        region: "ap-south-1",
        status: "HEALTHY",
        totalClusters: 1,
        healthyClusters: 1,
        totalNodes: 2,
        onlineNodes: 2,
        totalGpus: 2,
        availableGpus: 1,
      },
    ]);
    vi.spyOn(opsService, "listOpsClusters").mockResolvedValue([
      {
        id: "cls-1",
        name: "Mumbai-01",
        providerId: "prov-1",
        region: "ap-south-1",
        status: "HEALTHY",
        totalNodes: 2,
        healthyNodes: 2,
        totalGpus: 2,
        availableGpus: 1,
        heartbeatLagMs: 10,
      },
    ]);
    vi.spyOn(opsService, "listOpsGpus").mockResolvedValue([
      {
        id: "gpu-0",
        index: 0,
        nodeId: "node-1",
        clusterId: "cls-1",
        region: "ap-south-1",
        model: "H100-80GB",
        memoryMiB: 81920,
        utilizationPct: 85,
        temperatureC: 66,
        eccErrors: 0,
        health: "HEALTHY",
        allocated: true,
        workloadId: "job-101",
      },
      {
        id: "gpu-1",
        index: 1,
        nodeId: "node-1",
        clusterId: "cls-1",
        region: "ap-south-1",
        model: "H100-80GB",
        memoryMiB: 81920,
        utilizationPct: 2,
        temperatureC: 41,
        eccErrors: 0,
        health: "HEALTHY",
        allocated: false,
      },
    ]);
    vi.spyOn(opsService, "listPlatformServices").mockResolvedValue([
      {
        name: "scheduler-service",
        namespace: "dgcm-system",
        tier: "compute-control",
        status: "HEALTHY",
        readyReplicas: 2,
        desiredReplicas: 2,
      },
    ]);
    vi.spyOn(opsService, "getMarketTelemetry").mockResolvedValue([]);
    vi.spyOn(capacityService, "getCapacitySeries").mockResolvedValue([]);
    vi.spyOn(schedulerService, "getSchedulerHealth").mockResolvedValue({
      status: "HEALTHY",
      strategy: "STRICT_PACK",
      pollIntervalMs: 1000,
      preemptionEnabled: false,
      checkpointBeforePreempt: true,
      queueDepth: 0,
      pendingPreemptions: 0,
      schedulingLatencyP50Ms: 5,
      schedulingLatencyP99Ms: 18,
      placementsPerMinute: 12,
    });
    vi.spyOn(schedulerService, "listQueueBuckets").mockResolvedValue([]);
    vi.spyOn(schedulerService, "listRecentPlacements").mockResolvedValue([]);

    render(<DashboardPage />);

    expect(await screen.findByText("Mumbai-01")).toBeTruthy();
    expect(screen.getByText("1 / 1")).toBeTruthy();

    fireEvent.click(screen.getByRole("button", { name: /refresh telemetry/i }));

    await waitFor(() => {
      expect(opsService.listOpsClusters).toHaveBeenCalledTimes(2);
    });
  });

  it("displays an error state when operations loading fails", async () => {
    vi.spyOn(opsService, "listRegions").mockRejectedValue(
      new Error("Control plane unreachable"),
    );
    vi.spyOn(opsService, "listOpsClusters").mockRejectedValue(
      new Error("Control plane unreachable"),
    );
    vi.spyOn(opsService, "listOpsGpus").mockRejectedValue(
      new Error("Control plane unreachable"),
    );
    vi.spyOn(opsService, "listPlatformServices").mockRejectedValue(
      new Error("Control plane unreachable"),
    );
    vi.spyOn(opsService, "getMarketTelemetry").mockRejectedValue(
      new Error("Control plane unreachable"),
    );
    vi.spyOn(capacityService, "getCapacitySeries").mockResolvedValue([]);
    vi.spyOn(schedulerService, "getSchedulerHealth").mockResolvedValue(null as never);
    vi.spyOn(schedulerService, "listQueueBuckets").mockResolvedValue([]);
    vi.spyOn(schedulerService, "listRecentPlacements").mockResolvedValue([]);

    render(<DashboardPage />);

    expect(await screen.findByText(/control plane unreachable/i)).toBeTruthy();
  });
});