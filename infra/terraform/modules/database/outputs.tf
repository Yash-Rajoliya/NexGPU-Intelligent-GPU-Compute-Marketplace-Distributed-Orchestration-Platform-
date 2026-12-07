output "db_endpoint" {
  description = "Database connection host and port."
  value       = aws_db_instance.main.endpoint
}

output "db_address" {
  description = "Database hostname."
  value       = aws_db_instance.main.address
}

output "db_port" {
  description = "Database port."
  value       = aws_db_instance.main.port
}

output "db_name" {
  description = "Default database name."
  value       = aws_db_instance.main.db_name
}