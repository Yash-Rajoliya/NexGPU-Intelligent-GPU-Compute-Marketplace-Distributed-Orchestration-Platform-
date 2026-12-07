output "vpc_id" {
  value       = module.vpc.vpc_id
  description = "Staging VPC ID."
}

output "public_subnet_ids" {
  value       = module.vpc.public_subnet_ids
  description = "Staging public subnet IDs."
}

output "private_subnet_ids" {
  value       = module.vpc.private_subnet_ids
  description = "Staging private subnet IDs."
}

output "eks_cluster_name" {
  value       = module.eks.cluster_name
  description = "Staging EKS cluster name."
}

output "eks_cluster_endpoint" {
  value       = module.eks.cluster_endpoint
  description = "Staging EKS API endpoint."
}

output "database_endpoint" {
  value       = module.rds.endpoint
  description = "Staging PostgreSQL endpoint."
  sensitive   = true
}

output "redis_endpoint" {
  value       = module.redis.primary_endpoint
  description = "Staging Redis endpoint."
}

output "kafka_bootstrap_brokers" {
  value       = module.kafka.bootstrap_brokers
  description = "Staging Kafka bootstrap brokers."
}

output "artifact_bucket_name" {
  value       = module.object_storage.bucket_name
  description = "Staging artifact bucket."
}