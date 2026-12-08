export type CheckpointStatus =
  | "REQUESTED"
  | "IN_PROGRESS"
  | "COMPLETED"
  | "FAILED"
  | "EXPIRED";

export type MigrationStatus =
  | "PENDING"
  | "IN_PROGRESS"
  | "COMPLETED"
  | "FAILED"
  | "CANCELLED";

export interface Checkpoint {
  id: string;
  workloadId: string;
  status: CheckpointStatus;
  sizeBytes?: number | null;
  checksum?: string | null;
  storageKey?: string | null;
  createdAt: string;
  completedAt?: string | null;
  failureReason?: string | null;
}

export interface CheckpointMigration {
  id: string;
  checkpointId: string;
  workloadId: string;
  sourceClusterId?: string | null;
  targetClusterId?: string | null;
  status: MigrationStatus;
  createdAt: string;
  completedAt?: string | null;
}