package be.pxl.activity.repository;
import be.pxl.activity.domain.Appearance;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface AppearanceRepository extends JpaRepository<Appearance, Long> {
    @Override
    @EntityGraph(type = EntityGraph.EntityGraphType.FETCH, attributePaths =
            {"parkAttractions", "user"})
    List<Appearance> findAll();
    List<Appearance> findByUserId(Long userId);
}