locals {
  common_tags = merge(
    {
      ManagedBy = "terraform"
      Module    = "redis"
    },
    var.tags
  )
}

resource "aws_elasticache_subnet_group" "main" {
  name       = "${var.replication_group_id}-subnets"
  subnet_ids = var.subnet_ids

  tags = merge(local.common_tags, {
    Name = "${var.replication_group_id}-subnets"
  })
}

resource "aws_elasticache_replication_group" "main" {
  replication_group_id       = var.replication_group_id
  description                = "DGCM low-latency scheduling state and offer cache"
  engine                     = "redis"
  engine_version             = "7.1"
  node_type                  = var.node_type
  num_cache_clusters         = var.num_cache_clusters
  subnet_group_name          = aws_elasticache_subnet_group.main.name
  security_group_ids         = var.security_group_ids
  automatic_failover_enabled = var.automatic_failover_enabled
  at_rest_encryption_enabled = true
  transit_encryption_enabled = false

  tags = merge(local.common_tags, {
    Name = var.replication_group_id
  })
}