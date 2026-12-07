variable "name" {
  type        = string
  description = "Resource name prefix."
}

variable "environment" {
  type        = string
  description = "Deployment environment."
}

variable "aws_region" {
  type        = string
  description = "AWS region; the provider controls the actual region."
}

variable "vpc_cidr" {
  type        = string
  description = "VPC IPv4 CIDR."
}

variable "availability_zones" {
  type        = list(string)
  description = "Availability zones used by this VPC."
}

variable "public_subnet_cidrs" {
  type        = list(string)
  description = "Public subnet CIDRs."
  validation {
    condition     = length(var.public_subnet_cidrs) > 0
    error_message = "At least one public subnet is required."
  }
}

variable "private_subnet_cidrs" {
  type        = list(string)
  description = "Private subnet CIDRs."
  validation {
    condition     = length(var.private_subnet_cidrs) > 0
    error_message = "At least one private subnet is required."
  }
}

variable "enable_nat_gateway" {
  type        = bool
  description = "Whether private subnets get outbound internet through NAT."
  default     = true
}

variable "single_nat_gateway" {
  type        = bool
  description = "Use one NAT gateway to reduce cost; lower availability."
  default     = true
}

variable "tags" {
  type        = map(string)
  description = "Additional AWS tags."
  default     = {}
}