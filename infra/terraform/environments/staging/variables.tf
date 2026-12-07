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
  default = "10.20.0.0/16"
}

variable "availability_zones" {
  type    = list(string)
  default = ["ap-south-1a", "ap-south-1b"]
}

variable "public_subnet_cidrs" {
  type    = list(string)
  default = ["10.20.0.0/20", "10.20.16.0/20"]
}

variable "private_subnet_cidrs" {
  type    = list(string)
  default = ["10.20.32.0/20", "10.20.48.0/20"]
}

variable "cluster_version" {
  type    = string
  default = "1.33"
}

variable "node_instance_types" {
  type    = list(string)
  default = ["m7i.large"]
}

variable "node_desired_size" {
  type    = number
  default = 3
}

variable "node_min_size" {
  type    = number
  default = 2
}

variable "node_max_size" {
  type    = number
  default = 6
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
  default = "db.t4g.medium"
}

variable "database_allocated_storage" {
  type    = number
  default = 50
}

variable "database_max_allocated_storage" {
  type    = number
  default = 200
}

variable "redis_node_type" {
  type    = string
  default = "cache.t4g.medium"
}

variable "kafka_instance_type" {
  type    = string
  default = "kafka.m5.large"
}

variable "kafka_ebs_volume_size" {
  type    = number
  default = 200
}

variable "kafka_version" {
  type    = string
  default = "3.7.x"
}

variable "tags" {
  type    = map(string)
  default = {
    Project     = "dynamic-gpu-marketplace"
    Environment = "staging"
    ManagedBy   = "terraform"
  }
}