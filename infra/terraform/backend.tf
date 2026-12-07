terraform {
  backend "s3" {
    # Replace these values through a per-environment backend config file.
    # Example:
    # terraform init -backend-config=backend-dev.hcl
    bucket       = "REPLACE_WITH_TERRAFORM_STATE_BUCKET"
    key          = "dynamic-gpu-marketplace/terraform.tfstate"
    region       = "ap-south-1"
    encrypt      = true
    use_lockfile = true
  }
}