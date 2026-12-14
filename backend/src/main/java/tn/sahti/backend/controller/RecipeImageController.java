package tn.sahti.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import tn.sahti.backend.repository.RecipeRepository;
import tn.sahti.backend.service.FileStorageService;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeImageController {
    private final RecipeRepository recipes;
    private final FileStorageService files;

    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> image(@PathVariable Long id) {
        var recipe=recipes.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        String path=recipe.getPhotoPath();
        if(path==null||path.isBlank()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        MediaType type=path.endsWith(".png")?MediaType.IMAGE_PNG:path.endsWith(".webp")?MediaType.parseMediaType("image/webp"):MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).body(files.load(path));
    }
}
