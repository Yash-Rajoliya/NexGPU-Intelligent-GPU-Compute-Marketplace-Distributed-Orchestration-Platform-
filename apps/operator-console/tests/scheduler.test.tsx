import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { QueueDepth } from "./QueueDepth";
import { PlacementTable } from "./PlacementTable";
import { SchedulerHealth } from "./SchedulerHealth";
import { SchedulerPage } from "../../pages/SchedulerPage";
import * as schedulerService from "../../services/scheduler";
import { operatorStore } from "../../store/operatorStore";

describe("Scheduler components", () => {
  afterEach(() => {
    cleanup();
  });

  it("renders QueueDepth totals and bucket metrics", () => {
    render(
      <QueueDepth
        buckets={[
          {
            priority: "HIGH",
            gpuModel: "H100-80GB",
            queuedCount: 3,
            oldestWaitSeconds: 45,
            requestedGpus: 12,
          },
          {
            priority: "SPOT",
            gpuModel: "A100-80GB",
            queuedCount: 2,
            oldestWaitSeconds: 18,
            requestedGpus: 4,
          },
        ]}
      />,
    );

    expect(screen.getByText("5 queued")).toBeTruthy();
    expect(screen.getByText("16 GPUs requested")).toBeTruthy();
    expect(screen.getByText("[HIGH] H100-80GB")).toBeTruthy();
  });

  it("renders PlacementTable rows and handles empty state", () => {
    const { rerender } = render(<PlacementTable placements={[]} />);
    expect(screen.getByText(/no placement records available/i)).toBeTruthy();

    rerender(
      <PlacementTable
        placements={[
          {
            id: "plc-1",
            workloadId: "job-77",
            workloadName: "llm-pretrain",
            clusterId: "cls-ap-1",
            nodeId: "gpu-node-04",
            region: "ap-south-1",
            gpuModel: "H100-80GB",
            gpuCount: 8,
            strategy: "BIN_PACK_PREEMPT",
            outcome: "PLACED",
            decisionTimeMs: 14,
            placedAt: "2026-12-10T01:00:00.000Z",
          },
        ]}
      />,
    );

    expect(screen.getByText("job-77")).toBeTruthy();
    expect(screen.getByText("8× H100-80GB")).toBeTruthy();
    expect(screen.getByText("14 ms")).toBeTruthy();
  });

  it("updates scheduler strategy and triggers an immediate cycle", async () => {
    const onUpdateStrategy = vi.fn().mockResolvedValue(undefined);
    const onTriggerCycle = vi.fn().mockResolvedValue(undefined);

    render(
      <SchedulerHealth
        health={{
          status: "HEALTHY",
          strategy: "STRICT_PACK",
          pollIntervalMs: 1000,
          preemptionEnabled: false,
          checkpointBeforePreempt: true,
          queueDepth: 2,
          pendingPreemptions: 0,
          schedulingLatencyP50Ms: 6,
          schedulingLatencyP99Ms: 22,
          placementsPerMinute: 30,
        }}
        onUpdateStrategy={onUpdateStrategy}
        onTriggerCycle={onTriggerCycle}
      />,
    );

    fireEvent.change(screen.getByLabelText(/placement strategy/i), {
      target: { value: "BIN_PACK_PREEMPT" },
    });
    fireEvent.click(screen.getByRole("checkbox", { name: /enable spot preemption/i }));
    fireEvent.click(screen.getByRole("button", { name: /apply policy/i }));

    await waitFor(() => {
      expect(onUpdateStrategy).toHaveBeenCalledWith("BIN_PACK_PREEMPT", true);
    });

    fireEvent.click(screen.getByRole("button", { name: /run cycle now/i }));

    await waitFor(() => {
      expect(onTriggerCycle).toHaveBeenCalledTimes(1);
    });
  });
});

describe("SchedulerPage", () => {
  beforeEach(() => {
    operatorStore.setPollIntervalMs(0);
  });

  afterEach(() => {
    cleanup();
    operatorStore.setPollIntervalMs(10000);
    vi.restoreAllMocks();
  });

  it("loads scheduler state, updates policy, and triggers scheduling cycle", async () => {
    vi.spyOn(schedulerService, "getSchedulerHealth").mockResolvedValue({
      status: "HEALTHY",
      strategy: "STRICT_PACK",
      pollIntervalMs: 1000,
      preemptionEnabled: false,
      checkpointBeforePreempt: true,
      queueDepth: 2,
      pendingPreemptions: 0,
      schedulingLatencyP50Ms: 7,
      schedulingLatencyP99Ms: 25,
      placementsPerMinute: 18,
    });
    vi.spyOn(schedulerService, "listQueueBuckets").mockResolvedValue([
      {
        priority: "HIGH",
        gpuModel: "H100-80GB",
        queuedCount: 2,
        oldestWaitSeconds: 12,
        requestedGpus: 8,
      },
    ]);
    vi.spyOn(schedulerService, "listRecentPlacements").mockResolvedValue([
      {
        id: "plc-90",
        workloadId: "job-90",
        clusterId: "cls-ap-1",
        nodeId: "gpu-node-02",
        region: "ap-south-1",
        gpuModel: "H100-80GB",
        gpuCount: 4,
        strategy: "STRICT_PACK",
        outcome: "PLACED",
        decisionTimeMs: 11,
        placedAt: "2026-12-10T01:15:00.000Z",
      },
    ]);
    const updateSpy = vi
      .spyOn(schedulerService, "updateSchedulerStrategy")
      .mockResolvedValue({
        status: "HEALTHY",
        strategy: "BIN_PACK_PREEMPT",
        pollIntervalMs: 1000,
        preemptionEnabled: true,
        checkpointBeforePreempt: true,
        queueDepth: 2,
        pendingPreemptions: 0,
        schedulingLatencyP50Ms: 7,
        schedulingLatencyP99Ms: 25,
        placementsPerMinute: 18,
      });
    const triggerSpy = vi
      .spyOn(schedulerService, "triggerSchedulerCycle")
      .mockResolvedValue({
        triggeredAt: "2026-12-10T01:20:00.000Z",
        evaluatedJobs: 2,
      });

    render(<SchedulerPage />);

    expect(await screen.findByText("[HIGH] H100-80GB")).toBeTruthy();
    expect(screen.getByText("job-90")).toBeTruthy();

    fireEvent.change(screen.getByLabelText(/placement strategy/i), {
      target: { value: "BIN_PACK_PREEMPT" },
    });
    fireEvent.click(screen.getByRole("button", { name: /apply policy/i }));

    await waitFor(() => {
      expect(updateSpy).toHaveBeenCalledWith(
        "BIN_PACK_PREEMPT",
        false,
        operatorStore.getState().accessToken,
      );
    });
    expect(
      await screen.findByText(/scheduler strategy set to bin_pack_preempt/i),
    ).toBeTruthy();

    fireEvent.click(screen.getByRole("button", { name: /run cycle now/i }));

    await waitFor(() => {
      expect(triggerSpy).toHaveBeenCalledTimes(1);
    });
    expect(
      await screen.findByText(/triggered scheduling cycle at 2026-12-10t01:20:00\.000z/i),
    ).toBeTruthy();
  });
});