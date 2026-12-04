package com.dgcm.checkpoint.api;

import com.dgcm.checkpoint.migration.MigrationManager;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationRecord;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/migrations")
public class MigrationController {

    private final MigrationManager migrationManager;

    public MigrationController(MigrationManager migrationManager) {
        this.migrationManager = migrationManager;
    }

    @PostMapping
    public ResponseEntity<MigrationRecord> start(@RequestBody MigrationManager.StartMigrationRequest request) {
        MigrationRecord record = migrationManager.startMigration(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(record);
    }

    @GetMapping
    public ResponseEntity<Collection<MigrationRecord>> list() {
        return ResponseEntity.ok(migrationManager.listMigrations());
    }

    @GetMapping("/{migrationId}")
    public ResponseEntity<MigrationRecord> get(@PathVariable UUID migrationId) {
        return ResponseEntity.ok(migrationManager.getMigration(migrationId));
    }

    @PostMapping("/{migrationId}/retry")
    public ResponseEntity<MigrationRecord> retry(
            @PathVariable UUID migrationId,
            @RequestParam(value = "targetNodeId", required = false) UUID targetNodeId
    ) {
        return ResponseEntity.ok(migrationManager.retryMigration(migrationId, targetNodeId));
    }
}