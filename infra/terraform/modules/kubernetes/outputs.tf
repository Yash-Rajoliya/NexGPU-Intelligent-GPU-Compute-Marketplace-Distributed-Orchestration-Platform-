output "cluster_name" {
  description = "Name of the Kubernetes cluster."
  value       = aws_eks_cluster.main.name
}

output "cluster_endpoint" {
  description = "Kubernetes API server endpoint URL."
  value       = aws_eks_cluster.main.endpoint
}

output "cluster_ca_certificate" {
  description = "Base64-encoded cluster CA certificate."
  value       = aws_eks_cluster.main.certificate_authority[0].data
}

output "gpu_node_group_name" {
  description = "Name of the GPU worker node group."
  value       = aws_eks_node_group.gpu.node_group_name
}