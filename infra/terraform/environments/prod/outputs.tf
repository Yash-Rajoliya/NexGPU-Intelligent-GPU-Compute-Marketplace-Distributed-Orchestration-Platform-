output "vpc_id" {
  value       = module.vpc.vpc_id
  description = "Production VPC ID."
}

output "public_subnet_ids" {
  value       = module.vpc.public_subnet_ids
  description = "Production public subnet IDs."
}

output "private_subnet_ids" {
  value       = module.vpc.private_subnet_ids
  description = "Production private subnet IDs."
}

output "eks_cluster_name" {
  value       = module.eks.cluster_name
  description = "Production EKS cluster name."
}

output "eks_cluster_endpoint" {
  value       = module.eks.cluster_endpoint
  description = "Production EKS API endpoint."
}

output "database_endpoint" {
  value       = module.rds.endpoint
  description = "Production PostgreSQL endpoint."
  sensitive   = true
}

output "redis_endpoint" {
  value       = module.redis.primary_endpoint
  description = "Production Redis endpoint."
}

output "kafka_bootstrap_brokers" {
  value       = module.kafka.bootstrap_brokers
  description = "Production Kafka bootstrap brokers."
}

output "artifact_bucket_name" {
  value       = module.object_storage.bucket_name
  description = "Production artifact bucket."
}