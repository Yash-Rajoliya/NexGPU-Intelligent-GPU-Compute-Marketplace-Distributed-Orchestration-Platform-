output "vpc_id" {
  description = "ID of the provisioned VPC."
  value       = aws_vpc.main.id
}

output "vpc_cidr" {
  description = "CIDR block of the provisioned VPC."
  value       = aws_vpc.main.cidr_block
}

output "public_subnet_ids" {
  description = "IDs of the public subnets."
  value       = aws_subnet.public[*].id
}

output "private_subnet_ids" {
  description = "IDs of the private subnets."
  value       = aws_subnet.private[*].id
}

output "gpu_subnet_ids" {
  description = "IDs of the GPU compute subnets."
  value       = aws_subnet.gpu[*].id
}

output "control_plane_security_group_id" {
  description = "Security group ID for control plane components."
  value       = aws_security_group.control_plane.id
}