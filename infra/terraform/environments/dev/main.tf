module "vpc" {
  source = "../../modules/vpc"

  name               = "${var.project_name}-dev"
  environment        = "dev"
  aws_region         = var.aws_region
  vpc_cidr           = var.vpc_cidr
  availability_zones = var.availability_zones
  public_subnet_cidrs  = var.public_subnet_cidrs
  private_subnet_cidrs = var.private_subnet_cidrs
  enable_nat_gateway = var.enable_nat_gateway
  single_nat_gateway = true

  tags = var.tags
}

module "eks" {
  source = "../../modules/eks"

  cluster_name       = "${var.project_name}-dev"
  cluster_version    = var.cluster_version
  subnet_ids         = module.vpc.private_subnet_ids
  vpc_id             = module.vpc.vpc_id
  node_instance_types = var.node_instance_types
  desired_size       = var.node_desired_size
  min_size           = var.node_min_size
  max_size           = var.node_max_size
  capacity_type      = "ON_DEMAND"

  tags = var.tags
}

module "rds" {
  source = "../../modules/rds"

  name                  = "${var.project_name}-dev"
  environment           = "dev"
  vpc_id                = module.vpc.vpc_id
  subnet_ids            = module.vpc.private_subnet_ids
  allowed_security_groups = [module.eks.node_security_group_id]
  database_name         = var.database_name
  master_username       = var.database_username
  instance_class        = var.database_instance_class
  allocated_storage     = var.database_allocated_storage
  max_allocated_storage = var.database_max_allocated_storage
  multi_az              = false
  deletion_protection   = false
  skip_final_snapshot   = true

  tags = var.tags
}

module "redis" {
  source = "../../modules/redis"

  name                    = "${var.project_name}-dev"
  vpc_id                  = module.vpc.vpc_id
  subnet_ids              = module.vpc.private_subnet_ids
  allowed_security_groups = [module.eks.node_security_group_id]
  node_type               = var.redis_node_type
  num_cache_clusters      = 1
  automatic_failover      = false
  multi_az_enabled        = false

  tags = var.tags
}

module "kafka" {
  source = "../../modules/kafka"

  name                    = "${var.project_name}-dev"
  vpc_id                  = module.vpc.vpc_id
  subnet_ids              = module.vpc.private_subnet_ids
  allowed_security_groups = [module.eks.node_security_group_id]
  instance_type           = var.kafka_instance_type
  broker_count            = 1
  ebs_volume_size         = var.kafka_ebs_volume_size
  kafka_version           = var.kafka_version

  tags = var.tags
}

module "object_storage" {
  source = "../../modules/object-storage"

  bucket_name       = "${var.project_name}-dev-${var.account_id}-artifacts"
  force_destroy     = true
  versioning_enabled = true
  lifecycle_days    = 30
  tags              = var.tags
}

output "vpc_id" {
  value = module.vpc.vpc_id
}

output "eks_cluster_name" {
  value = module.eks.cluster_name
}

output "database_endpoint" {
  value     = module.rds.endpoint
  sensitive = true
}

output "redis_endpoint" {
  value = module.redis.primary_endpoint
}

output "kafka_bootstrap_brokers" {
  value = module.kafka.bootstrap_brokers
}

output "artifact_bucket_name" {
  value = module.object_storage.bucket_name
}