package  com.codeWithProjects.ecom.services;

import com.codeWithProjects.ecom.entity.Collab;
import com.codeWithProjects.ecom.repository.CollabRepository;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class CollabService {

    private final CollabRepository collabRepository;

    public CollabService(CollabRepository collabRepository) {
        this.collabRepository = collabRepository;
    }

    public List<Collab> getAllCollabs() {
        return collabRepository.findAll();
    }

    public Collab saveCollab(Collab collab) {
        return collabRepository.save(collab);
    }

    public void deleteCollab(Long id) {
        collabRepository.deleteById(id);
    }
    public Collab getCollabById(Long id) {
        return collabRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Collab not found with id " + id));
    }
    public Collab addMediaToGallery(Long collabId, String mediaUrl) {
        Collab collab = collabRepository.findById(collabId)
                .orElseThrow(() -> new RuntimeException("Collab not found"));
        collab.getGallery().add(mediaUrl);
        return collabRepository.save(collab);
    }



    public Collab updateCollab(Long id, Collab collab) {
        Collab existing = getCollabById(id);
        existing.setNom(collab.getNom());
        existing.setLogo(collab.getLogo());
        existing.setDescription(collab.getDescription());
        existing.setGallery(collab.getGallery());
        return collabRepository.save(existing);
    }
}
