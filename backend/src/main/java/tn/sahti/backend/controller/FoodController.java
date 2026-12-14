package tn.sahti.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.sahti.backend.dto.FoodDto;
import tn.sahti.backend.repository.FoodRepository;
import tn.sahti.backend.service.FileStorageService;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
@RequiredArgsConstructor
public class FoodController {

    private final FoodRepository foodRepository;
    private final FileStorageService files;

    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> image(@PathVariable Long id) {
        var food = foodRepository.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        if (food.getPhotoPath() == null || food.getPhotoPath().isBlank()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        String name = food.getPhotoPath();
        MediaType type = name.endsWith(".png") ? MediaType.IMAGE_PNG : name.endsWith(".webp") ? MediaType.parseMediaType("image/webp") : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).body(files.load(name));
    }

    @GetMapping
    @PreAuthorize("hasRole('CLIENT')")
    public List<FoodDto> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category
    ) {
        String query = q == null || q.isBlank() ? null : q.trim();
        String selectedCategory = category == null || category.isBlank() ? null : category.trim();
        return foodRepository.search(query, selectedCategory)
                .stream()
                .map(FoodDto::from)
                .toList();
    }
}
