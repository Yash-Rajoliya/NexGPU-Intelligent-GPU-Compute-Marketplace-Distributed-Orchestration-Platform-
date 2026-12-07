variable "cluster_name" {
  description = "Name of the Kubernetes cluster."
  type        = string
}

variable "kubernetes_version" {
  description = "Kubernetes control plane version."
  type        = string
  default     = "1.31"
}

variable "subnet_ids" {
  description = "Subnet IDs for Kubernetes worker nodes and control plane ENIs."
  type        = list(string)
}

variable "gpu_subnet_ids" {
  description = "Subnet IDs dedicated to GPU worker node pools."
  type        = list(string)
}

variable "cluster_role_arn" {
  description = "IAM role ARN assumed by the Kubernetes cluster."
  type        = string
}

variable "node_role_arn" {
  description = "IAM role ARN assumed by Kubernetes worker nodes."
  type        = string
}

variable "system_instance_types" {
  description = "Instance types for system and control plane add-on nodes."
  type        = list(string)
  default     = ["m6i.large", "m6i.xlarge"]
}

variable "gpu_instance_types" {
  description = "Instance types for GPU compute worker nodes."
  type        = list(string)
  default     = ["g5.xlarge", "g5.2xlarge"]
}

variable "gpu_desired_size" {
  description = "Desired number of GPU nodes."
  type        = number
  default     = 1
}

variable "gpu_min_size" {
  description = "Minimum number of GPU nodes."
  type        = number
  default     = 0
}

variable "gpu_max_size" {
  description = "Maximum number of GPU nodes."
  type        = number
  default     = 8
}

variable "tags" {
  description = "Common tags applied to Kubernetes resources."
  type        = map(string)
  default     = {}
}