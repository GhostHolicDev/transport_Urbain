package cm.enspd.transport.service;

import cm.enspd.transport.model.Chauffeur;
import cm.enspd.transport.repository.ChauffeurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChauffeurService {

    private final ChauffeurRepository chauffeurRepository;

    public List<Chauffeur> findAll() {
        return chauffeurRepository.findAll();
    }

    public Chauffeur findById(Long id) {
        return chauffeurRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Chauffeur introuvable : " + id));
    }

    public List<Chauffeur> findByStatut(Chauffeur.StatutChauffeur statut) {
        return chauffeurRepository.findByStatut(statut);
    }

    public List<Chauffeur> search(String query) {
        return chauffeurRepository.search(query);
    }

    @Transactional
    public Chauffeur create(Chauffeur chauffeur) {
        if (chauffeurRepository.existsByTelephone(chauffeur.getTelephone())) {
            throw new RuntimeException("Un chauffeur avec ce numéro de téléphone existe déjà.");
        }
        if (chauffeurRepository.existsByNumeroPermis(chauffeur.getNumeroPermis())) {
            throw new RuntimeException("Un chauffeur avec ce numéro de permis existe déjà.");
        }
        return chauffeurRepository.save(chauffeur);
    }

    @Transactional
    public Chauffeur update(Long id, Chauffeur updated) {
        Chauffeur existing = findById(id);
        existing.setNom(updated.getNom());
        existing.setPrenom(updated.getPrenom());
        existing.setTelephone(updated.getTelephone());
        existing.setEmail(updated.getEmail());
        existing.setNumeroPermis(updated.getNumeroPermis());
        existing.setDateEmbauche(updated.getDateEmbauche());
        existing.setStatut(updated.getStatut());
        return chauffeurRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Chauffeur chauffeur = findById(id);
        chauffeurRepository.delete(chauffeur);
    }

    public long countActifs() {
        return chauffeurRepository.findByStatut(Chauffeur.StatutChauffeur.ACTIF).size();
    }
}
