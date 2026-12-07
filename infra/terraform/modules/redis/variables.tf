variable "replication_group_id" {
  description = "Identifier for the Redis replication group."
  type        = string
}

variable "node_type" {
  description = "ElastiCache node type."
  type        = string
  default     = "cache.r6g.large"
}

variable "num_cache_clusters" {
  description = "Number of Redis cache nodes in the replication group."
  type        = number
  default     = 2
}

variable "subnet_ids" {
  description = "Private subnet IDs for the Redis subnet group."
  type        = list(string)
}

variable "security_group_ids" {
  description = "Security group IDs attached to the Redis cluster."
  type        = list(string)
  default     = []
}

variable "automatic_failover_enabled" {
  description = "Whether automatic failover across AZs is enabled."
  type        = bool
  default     = true
}

variable "tags" {
  description = "Common tags applied to Redis resources."
  type        = map(string)
  default     = {}
}