package com.achieveSteam.backend.DTO.Steam.Schema;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public record SchemaResponse(SchemaGame game) {
}
