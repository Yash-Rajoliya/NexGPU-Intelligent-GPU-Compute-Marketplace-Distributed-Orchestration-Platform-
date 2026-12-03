package com.dgcm.workload.validation;

import com.dgcm.workload.domain.WorkloadSpec;
import com.dgcm.workload.exception.InvalidWorkloadException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class ImageValidator {

    private static final Pattern IMAGE_PATTERN = Pattern.compile(
            "^(?:[a-z0-9.-]+(?::[0-9]+)?/)?[a-z0-9._-]+(?:/[a-z0-9._-]+)*(?::[a-zA-Z0-9._-]+|@sha256:[a-f0-9]{64})$"
    );

    private static final List<String> BLOCKED_REGISTRIES = List.of(
            "localhost:5000/untrusted",
            "insecure-registry.local"
    );

    public void validate(WorkloadSpec spec) {
        if (spec == null || spec.containerImage() == null || spec.containerImage().isBlank()) {
            throw new InvalidWorkloadException("Container image is required");
        }

        String image = spec.containerImage().trim();
        if (image.contains("..") || image.contains(" ") || image.contains("\n") || image.contains("\r")) {
            throw new InvalidWorkloadException("Container image contains invalid or unsafe characters");
        }

        String lower = image.toLowerCase(Locale.ROOT);
        for (String blocked : BLOCKED_REGISTRIES) {
            if (lower.startsWith(blocked)) {
                throw new InvalidWorkloadException("Container image references blocked registry: " + blocked);
            }
        }

        if (!IMAGE_PATTERN.matcher(image).matches()) {
            throw new InvalidWorkloadException("Malformed container image reference: " + image);
        }

        if (lower.endsWith(":latest") && !spec.preemptible() && spec.gpuCount() >= 8) {
            throw new InvalidWorkloadException("Unpinned ':latest' tag is disallowed for multi-GPU non-preemptible workloads");
        }
    }
}