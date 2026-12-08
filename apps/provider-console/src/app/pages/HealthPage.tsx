import {
  ClusterHealth,
  type ClusterHealthSummary,
} from "../components/health/ClusterHealth";

const SAMPLE_CLUSTERS: ClusterHealthSummary[] = [
  {
    clusterId: "cluster-mumbai-01",
    clusterName: "Mumbai H100 Pod A",
    region: "ap-south-1",
    status: "HEALTHY",
    healthyNodes: 4,
    totalNodes: 4,
    healthyGpus: 32,
    totalGpus: 32,
    avgGpuTempC: 61.4,
    heartbeatLagMs: 18,
  },
  {
    clusterId: "cluster-mumbai-02",
    clusterName: "Mumbai L40S Inference Pool",
    region: "ap-south-1",
    status: "DEGRADED",
    healthyNodes: 2,
    totalNodes: 3,
    healthyGpus: 10,
    totalGpus: 12,
    avgGpuTempC: 72.8,
    heartbeatLagMs: 94,
  },
];

export function HealthPage() {
  return (
    <div className="space-y-6 p-4 sm:p-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
          Hardware & cluster health
        </h1>
        <p className="mt-1 text-sm text-slate-500">
          Live diagnostics for node heartbeats, GPU thermal thresholds, and ECC memory health.
        </p>
      </div>

      <ClusterHealth clusters={SAMPLE_CLUSTERS} />
    </div>
  );
}