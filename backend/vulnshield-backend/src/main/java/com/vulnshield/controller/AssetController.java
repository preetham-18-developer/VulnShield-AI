package com.vulnshield.controller;

import com.vulnshield.dto.request.AssetRequest;
import com.vulnshield.dto.response.AssetResponse;
import com.vulnshield.service.AssetService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/assets")
public class AssetController {
    private final AssetService assetService;
    public AssetController(AssetService assetService) { this.assetService = assetService; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public AssetResponse create(@RequestBody AssetRequest request) { return assetService.create(request); }
    @GetMapping public List<AssetResponse> getAll() { return assetService.getAll(); }
    @GetMapping("/{id}") public AssetResponse getById(@PathVariable Long id) { return assetService.getById(id); }
    @PutMapping("/{id}") public AssetResponse update(@PathVariable Long id, @RequestBody AssetRequest request) { return assetService.update(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { assetService.delete(id); }
}
