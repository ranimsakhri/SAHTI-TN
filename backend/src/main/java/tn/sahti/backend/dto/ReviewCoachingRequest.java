package tn.sahti.backend.dto;
import jakarta.validation.constraints.Pattern;
public record ReviewCoachingRequest(@Pattern(regexp="ACCEPTEE|REFUSEE") String status) {}
