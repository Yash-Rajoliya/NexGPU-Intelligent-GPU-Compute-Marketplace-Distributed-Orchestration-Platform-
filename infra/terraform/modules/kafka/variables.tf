variable "cluster_name" {
  description = "Name of the Kafka / MSK cluster."
  type        = string
}

variable "kafka_version" {
  description = "Apache Kafka version."
  type        = string
  default     = "3.7.x"
}

variable "broker_instance_type" {
  description = "Broker instance type."
  type        = string
  default     = "kafka.m5.large"
}

variable "number_of_broker_nodes" {
  description = "Total number of Kafka broker nodes."
  type        = number
  default     = 3
}

variable "ebs_volume_size_gb" {
  description = "EBS storage size per Kafka broker in GiB."
  type        = number
  default     = 200
}

variable "subnet_ids" {
  description = "Private subnet IDs for Kafka brokers."
  type        = list(string)
}

variable "security_group_ids" {
  description = "Security group IDs attached to Kafka brokers."
  type        = list(string)
  default     = []
}

variable "tags" {
  description = "Common tags applied to Kafka resources."
  type        = map(string)
  default     = {}
}