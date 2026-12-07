output "runtime_log_group_name" {
  description = "CloudWatch log group name for DGCM runtime components."
  value       = aws_cloudwatch_log_group.dgcm_runtime.name
}

output "scheduler_log_group_name" {
  description = "CloudWatch log group name for DGCM scheduler components."
  value       = aws_cloudwatch_log_group.dgcm_scheduler.name
}

output "cpu_alarm_arn" {
  description = "ARN of the high CPU utilization alarm."
  value       = aws_cloudwatch_metric_alarm.high_cpu_utilization.arn
}