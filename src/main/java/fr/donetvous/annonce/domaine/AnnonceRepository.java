package fr.donetvous.annonce.domaine;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.Repository;

/** Pas de suppression : le retrait d'une annonce est logique (statut RETIREE). */
public interface AnnonceRepository extends Repository<Annonce, Long>, JpaSpecificationExecutor<Annonce> {

    Annonce save(Annonce annonce);

    Optional<Annonce> findById(Long id);

    List<Annonce> findByIdIn(Collection<Long> ids);

    List<Annonce> findByLotIdOrderByIdAsc(Long lotId);

    List<Annonce> findByLotIdInOrderByIdAsc(Collection<Long> lotIds);

    Page<Annonce> findByAuteurIdOrderByDatePublicationDesc(Long auteurId, Pageable pageable);

    Page<Annonce> findAllByOrderByDatePublicationDesc(Pageable pageable);

    Page<Annonce> findByVisibiliteOrderByDatePublicationDesc(Visibilite visibilite, Pageable pageable);

    long countByAuteurId(Long auteurId);

    List<Annonce> findByAuteurIdAndDisponibiliteAndVisibiliteAndLotIdIsNullOrderByDatePublicationDesc(
            Long auteurId, Disponibilite disponibilite, Visibilite visibilite);
}
