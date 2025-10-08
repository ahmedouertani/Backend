package com.codeWithProjects.ecom.controller;

import com.codeWithProjects.ecom.entity.Collab;
import com.codeWithProjects.ecom.services.CollabService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/collabs")
@CrossOrigin(origins = "http://localhost:4200") 
public class CollabController {

    private final CollabService collabService;

    public CollabController(CollabService collabService) {
        this.collabService = collabService;
    }

    @GetMapping
    public List<Collab> getAll() {
        return collabService.getAllCollabs();
    }

    @GetMapping("/{id}")
    public Collab getById(@PathVariable Long id) {
        return collabService.getCollabById(id);
    }

    @PostMapping
    public Collab addCollab(@RequestBody Collab collab) {
        return collabService.saveCollab(collab);
    }

    @PutMapping("/{id}")
    public Collab update(@PathVariable Long id, @RequestBody Collab collab) {
        return collabService.updateCollab(id, collab);
    }
    @PostMapping("/{id}/gallery")
        public Collab addMedia(@PathVariable Long id, @RequestBody String mediaUrl) {
            return collabService.addMediaToGallery(id, mediaUrl);
        }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        collabService.deleteCollab(id);
    }
    
}
