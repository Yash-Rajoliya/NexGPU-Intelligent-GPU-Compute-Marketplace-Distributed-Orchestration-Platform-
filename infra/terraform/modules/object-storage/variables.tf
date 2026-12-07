variable "bucket_name" {
  description = "Globally unique name for the checkpoint and artifact bucket."
  type        = string
}

variable "versioning_enabled" {
  description = "Whether S3 versioning is enabled on the bucket."
  type        = bool
  default     = true
}

variable "checkpoint_expiration_days" {
  description = "Number of days before expired checkpoint objects transition or expire."
  type        = number
  default     = 30
}

variable "tags" {
  description = "Common tags applied to storage resources."
  type        = map(string)
  default     = {}
}