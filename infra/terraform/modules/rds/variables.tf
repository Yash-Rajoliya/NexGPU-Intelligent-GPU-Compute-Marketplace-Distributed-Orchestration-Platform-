variable "name" {
  type        = string
  description = "Unique database identifier."
}

variable "environment" {
  type        = string
  description = "Deployment environment."
}

variable "vpc_id" {
  type        = string
  description = "VPC ID."
}

variable "subnet_ids" {
  type        = list(string)
  description = "Private subnet IDs for RDS."
}

variable "allowed_security_groups" {
  type        = list(string)
  description = "Security groups allowed to connect to PostgreSQL."
}

variable "database_name" {
  type        = string
  description = "Initial database name."
}

variable "master_username" {
  type        = string
  description = "Master database username."
}

variable "engine_version" {
  type        = string
  description = "PostgreSQL engine version."
  default     = "16.4"
}

variable "instance_class" {
  type        = string
  description = "RDS instance class."
}

variable "allocated_storage" {
  type        = number
  description = "Initial storage in GiB."
}

variable "max_allocated_storage" {
  type        = number
  description = "Maximum autoscaled storage in GiB."
}

variable "multi_az" {
  type        = bool
  description = "Enable Multi-AZ database deployment."
  default     = true
}

variable "backup_retention_period" {
  type        = number
  description = "Automated backup retention in days."
  default     = 7
}

variable "deletion_protection" {
  type        = bool
  description = "Prevent accidental database deletion."
  default     = true
}

variable "skip_final_snapshot" {
  type        = bool
  description = "Skip final snapshot when destroying the database."
  default     = false
}

variable "tags" {
  type        = map(string)
  description = "AWS resource tags."
  default     = {}
}