output "cluster_arn" {
  description = "ARN of the managed Kafka cluster."
  value       = aws_msk_cluster.main.arn
}

output "bootstrap_brokers_tls" {
  description = "TLS bootstrap broker endpoints."
  value       = aws_msk_cluster.main.bootstrap_brokers_tls
}