output "cluster_name" {
  value       = aws_eks_cluster.this.name
  description = "EKS cluster name."
}

output "cluster_endpoint" {
  value       = aws_eks_cluster.this.endpoint
  description = "Kubernetes API endpoint."
}

output "cluster_certificate_authority_data" {
  value       = aws_eks_cluster.this.certificate_authority[0].data
  description = "Base64-encoded cluster certificate authority."
  sensitive   = true
}

output "node_security_group_id" {
  value       = aws_security_group.nodes.id
  description = "Worker node security group ID."
}

output "node_group_name" {
  value       = aws_eks_node_group.this.node_group_name
  description = "Managed node group name."
}

output "node_role_arn" {
  value       = aws_iam_role.nodes.arn
  description = "Worker node IAM role ARN."
}