locals {
  common_tags = merge(
    {
      ManagedBy = "terraform"
      Module    = "monitoring"
    },
    var.tags
  )
}

resource "aws_cloudwatch_log_group" "dgcm_runtime" {
  name              = "/dgcm/${var.name_prefix}/runtime"
  retention_in_days = var.log_retention_days

  tags = merge(local.common_tags, {
    Name = "${var.name_prefix}-runtime-logs"
  })
}

resource "aws_cloudwatch_log_group" "dgcm_scheduler" {
  name              = "/dgcm/${var.name_prefix}/scheduler"
  retention_in_days = var.log_retention_days

  tags = merge(local.common_tags, {
    Name = "${var.name_prefix}-scheduler-logs"
  })
}

resource "aws_cloudwatch_metric_alarm" "high_cpu_utilization" {
  alarm_name          = "${var.name_prefix}-high-cpu"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 3
  metric_name         = "CPUUtilization"
  namespace           = "AWS/EC2"
  period              = 60
  statistic           = "Average"
  threshold           = 85
  alarm_description   = "Triggers when average compute CPU utilization exceeds 85% across three evaluation periods."
  alarm_actions       = var.alarm_topic_arn != "" ? [var.alarm_topic_arn] : []

  tags = local.common_tags
}