variable "identifier" {
  description = "Database instance identifier."
  type        = string
}

variable "db_name" {
  description = "Initial database name for ledger and marketplace metadata."
  type        = string
  default     = "dgcm_ledger"
}

variable "username" {
  description = "Master database username."
  type        = string
  default     = "dgcm_admin"
}

variable "password" {
  description = "Master database password."
  type        = string
  sensitive   = true
}

variable "instance_class" {
  description = "RDS instance class."
  type        = string
  default     = "db.r6g.large"
}

variable "allocated_storage_gb" {
  description = "Initial storage allocation in GiB."
  type        = number
  default     = 100
}

variable "subnet_ids" {
  description = "Private subnet IDs for the database subnet group."
  type        = list(string)
}

variable "security_group_ids" {
  description = "Security group IDs allowed to reach the database."
  type        = list(string)
  default     = []
}

variable "multi_az" {
  description = "Whether to enable Multi-AZ deployment."
  type        = bool
  default     = true
}

variable "tags" {
  description = "Common tags applied to database resources."
  type        = map(string)
  default     = {}
}