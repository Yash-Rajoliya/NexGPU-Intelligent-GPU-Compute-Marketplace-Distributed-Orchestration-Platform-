variable "project_name" {
  type    = string
  default = "dgcm"
}

variable "aws_region" {
  type    = string
  default = "ap-south-1"
}

variable "account_id" {
  type        = string
  description = "AWS account ID for globally unique S3 bucket names."
}

variable "vpc_cidr" {
  type    = string
  default = "10.30.0.0/16"
}

variable "availability_zones" {
  type    = list(string)
  default = ["ap-south-1a", "ap-south-1b", "ap-south-1c"]
}

variable "public_subnet_cidrs" {
  type    = list(string)
  default = ["10.30.0.0/20", "10.30.16.0/20", "10.30.32.0/20"]
}

variable "private_subnet_cidrs" {
  type    = list(string)
  default = ["10.30.48.0/20", "10.30.64.0/20", "10.30.80.0/20"]
}

variable "cluster_version" {
  type    = string
  default = "1.33"
}

variable "node_instance_types" {
  type    = list(string)
  default = ["m7i.xlarge"]
}

variable "node_desired_size" {
  type    = number
  default = 6
}

variable "node_min_size" {
  type    = number
  default = 3
}

variable "node_max_size" {
  type    = number
  default = 15
}

variable "database_name" {
  type    = string
  default = "dgcm"
}

variable "database_username" {
  type    = string
  default = "dgcm_admin"
}

variable "database_instance_class" {
  type    = string
  default = "db.r7g.large"
}

variable "database_allocated_storage" {
  type    = number
  default = 100
}

variable "database_max_allocated_storage" {
  type    = number
  default = 1000
}

variable "redis_node_type" {
  type    = string
  default = "cache.r7g.large"
}

variable "kafka_instance_type" {
  type    = string
  default = "kafka.m5.xlarge"
}

variable "kafka_ebs_volume_size" {
  type    = number
  default = 500
}

variable "kafka_version" {
  type    = string
  default = "3.7.x"
}

variable "tags" {
  type    = map(string)
  default = {
    Project     = "dynamic-gpu-marketplace"
    Environment = "prod"
    ManagedBy   = "terraform"
    Criticality = "high"
  }
}