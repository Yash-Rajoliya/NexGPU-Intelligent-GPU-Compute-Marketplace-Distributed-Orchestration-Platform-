output "endpoint" {
  value       = aws_db_instance.this.address
  description = "PostgreSQL hostname."
}

output "port" {
  value       = aws_db_instance.this.port
  description = "PostgreSQL port."
}

output "database_name" {
  value       = aws_db_instance.this.db_name
  description = "Initial database name."
}

output "security_group_id" {
  value       = aws_security_group.this.id
  description = "RDS security group ID."
}

output "master_user_secret_arn" {
  value       = aws_db_instance.this.master_user_secret[0].secret_arn
  description = "Secrets Manager ARN for the RDS-managed master password."
  sensitive   = true
}