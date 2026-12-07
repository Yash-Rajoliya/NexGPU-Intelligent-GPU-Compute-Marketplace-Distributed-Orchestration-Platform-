variable "name_prefix" {
  description = "Prefix applied to monitoring resources."
  type        = string
}

variable "log_retention_days" {
  description = "CloudWatch log group retention in days."
  type        = number
  default     = 14
}

variable "alarm_topic_arn" {
  description = "Optional SNS topic ARN for critical infrastructure alerts."
  type        = string
  default     = ""
}

variable "tags" {
  description = "Common tags applied to monitoring resources."
  type        = map(string)
  default     = {}
}