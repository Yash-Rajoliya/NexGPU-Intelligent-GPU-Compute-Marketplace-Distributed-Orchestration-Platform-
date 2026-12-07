variable "name_prefix" {
  description = "Prefix applied to all network resources."
  type        = string
}

variable "vpc_cidr" {
  description = "CIDR block for the VPC."
  type        = string
  default     = "10.20.0.0/16"
}

variable "azs" {
  description = "Availability zones for public, private, and GPU subnets."
  type        = list(string)
  default     = ["ap-south-1a", "ap-south-1b", "ap-south-1c"]
}

variable "public_subnet_cidrs" {
  description = "CIDR blocks for public subnets."
  type        = list(string)
  default     = ["10.20.1.0/24", "10.20.2.0/24", "10.20.3.0/24"]
}

variable "private_subnet_cidrs" {
  description = "CIDR blocks for private application and data subnets."
  type        = list(string)
  default     = ["10.20.11.0/24", "10.20.12.0/24", "10.20.13.0/24"]
}

variable "gpu_subnet_cidrs" {
  description = "CIDR blocks for dedicated GPU compute node subnets."
  type        = list(string)
  default     = ["10.20.21.0/24", "10.20.22.0/24", "10.20.23.0/24"]
}

variable "enable_nat_gateway" {
  description = "Whether to provision NAT gateways for private and GPU subnets."
  type        = bool
  default     = true
}

variable "tags" {
  description = "Common tags applied to resources."
  type        = map(string)
  default     = {}
}