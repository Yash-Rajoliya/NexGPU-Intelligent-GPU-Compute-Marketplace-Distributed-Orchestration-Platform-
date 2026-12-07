output "vpc_id" {
  description = "VPC identifier."
  value       = module.vpc.vpc_id
}

output "public_subnet_ids" {
  description = "Public subnet identifiers."
  value       = module.vpc.public_subnet_ids
}

output "private_subnet_ids" {
  description = "Private subnet identifiers."
  value       = module.vpc.private_subnet_ids
}

output "eks_cluster_name" {
  description = "EKS cluster name."
  value       = module.eks.cluster_name
}

output "eks_cluster_endpoint" {
  description = "EKS Kubernetes API endpoint."
  value       = module.eks.cluster_endpoint
}

output "database_endpoint" {
  description = "RDS endpoint."
  value       = module.rds.endpoint
  sensitive   = true
}

output "redis_endpoint" {
  description = "Redis primary endpoint."
  value       = module.redis.primary_endpoint
}

output "kafka_bootstrap_brokers" {
  description = "Kafka bootstrap brokers."
  value       = module.kafka.bootstrap_brokers
}

output "artifact_bucket_name" {
  description = "Artifact and checkpoint bucket."
  value       = module.object_storage.bucket_name
}