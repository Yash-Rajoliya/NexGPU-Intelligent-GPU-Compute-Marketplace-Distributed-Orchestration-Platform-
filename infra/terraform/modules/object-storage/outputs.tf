output "bucket_name" {
  description = "Name of the S3 checkpoint bucket."
  value       = aws_s3_bucket.checkpoints.id
}

output "bucket_arn" {
  description = "ARN of the S3 checkpoint bucket."
  value       = aws_s3_bucket.checkpoints.arn
}

output "bucket_region" {
  description = "Region of the S3 checkpoint bucket."
  value       = aws_s3_bucket.checkpoints.bucket_region
}