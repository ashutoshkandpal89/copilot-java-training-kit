package com.training.claims;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/claims")
public class ClaimsController {

    // Simple in-memory store keyed by claimId for demo purposes
    private final Map<String, ClaimResponse> store = new ConcurrentHashMap<>();

    @GetMapping
    public ResponseEntity<List<ClaimResponse>> getAllClaims(
            @RequestParam(name = "status", required = false) ClaimStatus status,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page,
            @RequestParam(name = "size", required = false, defaultValue = "20") int size) {
        List<ClaimResponse> all = new ArrayList<>(store.values());
        // naive filtering and paging for demo
        if (status != null) {
            all.removeIf(c -> c.getStatus() != status);
        }
        int from = Math.min(page * size, all.size());
        int to = Math.min(from + size, all.size());
        return ResponseEntity.ok(all.subList(from, to));
    }

    @PostMapping
    public ResponseEntity<ClaimResponse> createClaim(@Valid @RequestBody ClaimRequest request) {
        String id = UUID.randomUUID().toString();
        ClaimResponse resp = new ClaimResponse();
        resp.setClaimId(id);
        resp.setPolicyNumber(request.getPolicyNumber());
        resp.setClaimType(request.getClaimType());
        resp.setDescription(request.getDescription());
        resp.setIncidentDate(request.getIncidentDate());
        resp.setClaimAmount(request.getClaimAmount());
        resp.setStatus(ClaimStatus.SUBMITTED);
        resp.setSubmittedAt(OffsetDateTime.now());
        resp.setLastUpdatedAt(resp.getSubmittedAt());
        store.put(id, resp);
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }

    @GetMapping("/{claimId}")
    public ResponseEntity<ClaimResponse> getClaimById(@PathVariable String claimId) {
        ClaimResponse resp = store.get(claimId);
        if (resp == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{claimId}")
    public ResponseEntity<ClaimResponse> updateClaim(@PathVariable String claimId,
                                                     @Valid @RequestBody ClaimRequest request) {
        ClaimResponse existing = store.get(claimId);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        existing.setPolicyNumber(request.getPolicyNumber());
        existing.setClaimType(request.getClaimType());
        existing.setDescription(request.getDescription());
        existing.setIncidentDate(request.getIncidentDate());
        existing.setClaimAmount(request.getClaimAmount());
        existing.setLastUpdatedAt(OffsetDateTime.now());
        store.put(claimId, existing);
        return ResponseEntity.ok(existing);
    }

    @DeleteMapping("/{claimId}")
    public ResponseEntity<Void> cancelClaim(@PathVariable String claimId) {
        ClaimResponse existing = store.remove(claimId);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.noContent().build();
    }

    // Validation error handler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ErrorResponse handleValidationExceptions(MethodArgumentNotValidException ex) {
        List<String> errors = new ArrayList<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            errors.add(err.getField() + ": " + err.getDefaultMessage());
        }
        return new ErrorResponse(OffsetDateTime.now(), 400, "Validation Failed", errors);
    }
}
