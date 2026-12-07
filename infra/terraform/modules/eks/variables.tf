variable "cluster_name" {
  type        = string
  description = "EKS cluster name."
}

variable "cluster_version" {
  type        = string
  description = "Kubernetes version supported by the selected AWS region."
}

variable "subnet_ids" {
  type        = list(string)
  description = "Private subnets for the cluster and node group."
}

variable "vpc_id" {
  type        = string
  description = "VPC containing the EKS cluster."
}

variable "node_instance_types" {
  type        = list(string)
  description = "EC2 instance types for general-purpose worker nodes."
}

variable "desired_size" {
  type        = number
  description = "Desired node count."
}

variable "min_size" {
  type        = number
  description = "Minimum node count."
}

variable "max_size" {
  type        = number
  description = "Maximum node count."
}

variable "capacity_type" {
  type        = string
  description = "ON_DEMAND or SPOT."
  default     = "ON_DEMAND"
  validation {
    condition     = contains(["ON_DEMAND", "SPOT"], var.capacity_type)
    error_message = "capacity_type must be ON_DEMAND or SPOT."
  }
}

variable "tags" {
  type        = map(string)
  description = "AWS resource tags."
  default     = {}
}